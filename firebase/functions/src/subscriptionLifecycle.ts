import * as functions from "firebase-functions";
import * as admin from "firebase-admin";

export const subscriptionLifecycle = functions.firestore
  .document("subscriptions/{subscriptionId}")
  .onUpdate(async (change, context) => {
    const newData = change.after.data();
    const previousData = change.before.data();

    if (newData.status === 'paused' && previousData.status !== 'paused') {
      await change.after.ref.update({
         pausedAt: admin.firestore.FieldValue.serverTimestamp()
      });
    }

    if (newData.status === 'cancelled' && previousData.status !== 'cancelled') {
      const orders = await admin.firestore().collection("orders")
          .where("subscriptionId", "==", context.params.subscriptionId)
          .where("status", "==", "scheduled")
          .get();
      
      const batch = admin.firestore().batch();
      orders.docs.forEach(doc => {
          batch.update(doc.ref, { status: "cancelled", cancelReason: "Subscription cancelled" });
      });
      await batch.commit();
    }
    
    return null;
  });
