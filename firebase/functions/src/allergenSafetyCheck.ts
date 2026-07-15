import * as functions from "firebase-functions";
import * as admin from "firebase-admin";

function normalizeAllergens(allergens: string[]): string[] {
    return allergens.map(a => a.trim().toLowerCase());
}

async function validateMealsAgainstUserAllergens(userId: string, mealIds: string[]): Promise<{hasConflict: boolean, conflictingMealId?: string}> {
    if (mealIds.length === 0) return { hasConflict: false };
    
    const userDoc = await admin.firestore().collection("users").doc(userId).get();
    const user = userDoc.data();
    if (!user || !user.allergens || user.allergens.length === 0) return { hasConflict: false };

    const normalizedUserAllergens = normalizeAllergens(user.allergens);

    const mealsSnapshot = await admin.firestore().collection("meals")
      .where(admin.firestore.FieldPath.documentId(), "in", mealIds.slice(0, 10))
      .get();

    for (const doc of mealsSnapshot.docs) {
      const meal = doc.data();
      const mealAllergens = normalizeAllergens(meal.allergens || []);
      const hasConflict = normalizedUserAllergens.some((a: string) => mealAllergens.includes(a));
      if (hasConflict) {
        return { hasConflict: true, conflictingMealId: doc.id };
      }
    }
    return { hasConflict: false };
}

// CALLABLE FUNCTIONS (Synchronous validation before write)

export const assignMealPlan = functions.https.onCall(async (data, context) => {
    if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Must be logged in.");
    const userId = context.auth.uid;
    const { mealIds, subscriptionId } = data;

    if (!mealIds || !Array.isArray(mealIds)) {
        throw new functions.https.HttpsError("invalid-argument", "mealIds array is required.");
    }

    const { hasConflict, conflictingMealId } = await validateMealsAgainstUserAllergens(userId, mealIds);
    if (hasConflict) {
        throw new functions.https.HttpsError("failed-precondition", `Allergen conflict detected in meal ${conflictingMealId}. Assignment rejected.`);
    }

    const subRef = admin.firestore().collection("subscriptions").doc(subscriptionId);
    await subRef.update({ currentMealIds: mealIds });
    return { success: true };
});

export const createOrder = functions.https.onCall(async (data, context) => {
    if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Must be logged in.");
    const userId = context.auth.uid;
    const { mealIds, deliveryDate, subscriptionId } = data;

    const { hasConflict, conflictingMealId } = await validateMealsAgainstUserAllergens(userId, mealIds);
    if (hasConflict) {
        throw new functions.https.HttpsError("failed-precondition", `Allergen conflict detected in meal ${conflictingMealId}. Order rejected.`);
    }

    const orderRef = admin.firestore().collection("orders").doc();
    await orderRef.set({
        userId,
        subscriptionId,
        mealIds,
        deliveryDate,
        status: "scheduled",
        safetyViolation: false
    });
    return { success: true, orderId: orderRef.id };
});

// BACKGROUND TRIGGERS (Defense in depth & Admin updates)

export const checkOrderSafety = functions.firestore
  .document("orders/{orderId}")
  .onWrite(async (change, context) => {
    if (!change.after.exists) return null;
    const order = change.after.data()!;
    const previous = change.before.data();
    
    // Guard against write loop
    if (previous && JSON.stringify(previous.mealIds) === JSON.stringify(order.mealIds)) {
        return null;
    }

    const { hasConflict, conflictingMealId } = await validateMealsAgainstUserAllergens(order.userId, order.mealIds || []);
    
    if (hasConflict) {
      console.error(`Safety Violation: Order ${context.params.orderId} contains meal ${conflictingMealId} with allergen conflict.`);
      await change.after.ref.update({
        status: "cancelled",
        cancelReason: "Allergen conflict detected",
        safetyViolation: true
      });
    }
    return null;
  });

export const checkSubscriptionSafety = functions.firestore
  .document("subscriptions/{subscriptionId}")
  .onWrite(async (change, context) => {
    if (!change.after.exists) return null;
    const sub = change.after.data()!;
    const previous = change.before.data();

    // Guard against write loop
    if (previous && JSON.stringify(previous.currentMealIds) === JSON.stringify(sub.currentMealIds)) {
        return null;
    }

    const { hasConflict, conflictingMealId } = await validateMealsAgainstUserAllergens(sub.userId, sub.currentMealIds || []);
    
    if (hasConflict) {
      console.error(`Safety Violation: Subscription ${context.params.subscriptionId} contains meal ${conflictingMealId} with allergen conflict.`);
      await change.after.ref.update({
        status: "paused",
        safetyViolation: true,
        pauseReason: "Allergen conflict in current meal plan"
      });

      // Send FCM notification
      try {
          const userDoc = await admin.firestore().collection("users").doc(sub.userId).get();
          const fcmToken = userDoc.data()?.fcmToken;
          if (fcmToken) {
              await admin.messaging().send({
                  token: fcmToken,
                  notification: {
                      title: "Subscription Paused - Safety Alert",
                      body: "Your subscription was paused due to an allergen conflict in your meal plan."
                  }
              });
          }
      } catch (e) {
          console.error("Failed to send FCM notification", e);
      }
    }
    return null;
  });

export const checkMealAllergenUpdate = functions.firestore
  .document("meals/{mealId}")
  .onUpdate(async (change, context) => {
    const previous = change.before.data();
    const current = change.after.data();
    
    const oldAllergens = normalizeAllergens(previous.allergens || []);
    const newAllergens = normalizeAllergens(current.allergens || []);
    
    const addedAllergens = newAllergens.filter((a: string) => !oldAllergens.includes(a));
    if (addedAllergens.length === 0) return null;

    const affectedSubs = await admin.firestore().collection("subscriptions")
        .where("currentMealIds", "array-contains", context.params.mealId)
        .where("status", "==", "active")
        .get();

    const batch = admin.firestore().batch();
    
    for (const subDoc of affectedSubs.docs) {
        const sub = subDoc.data();
        const userDoc = await admin.firestore().collection("users").doc(sub.userId).get();
        const user = userDoc.data();
        
        if (user && user.allergens) {
            const normalizedUserAllergens = normalizeAllergens(user.allergens);
            const hasConflict = normalizedUserAllergens.some((a: string) => newAllergens.includes(a));
            if (hasConflict) {
                 batch.update(subDoc.ref, {
                    status: "paused",
                    safetyViolation: true,
                    pauseReason: `Meal ${context.params.mealId} had its allergen list updated.`
                 });
            }
        }
    }
    
    await batch.commit();
    return null;
  });
