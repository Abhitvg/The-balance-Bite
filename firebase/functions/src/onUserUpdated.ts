import * as functions from "firebase-functions";
import * as admin from "firebase-admin";

export const onUserUpdated = functions.firestore
  .document("users/{userId}")
  .onUpdate(async (change, context) => {
    const newData = change.after.data();
    const previousData = change.before.data();

    const metricsChanged =
      newData.age !== previousData.age ||
      newData.weightKg !== previousData.weightKg ||
      newData.heightCm !== previousData.heightCm ||
      newData.activityLevel !== previousData.activityLevel ||
      newData.fitnessGoal !== previousData.fitnessGoal ||
      newData.sex !== previousData.sex;

    if (!metricsChanged) return null;

    let bmr = (10 * newData.weightKg) + (6.25 * newData.heightCm) - (5 * newData.age);
    if (newData.sex === 'Female') {
      bmr -= 161;
    } else {
      bmr += 5;
    }

    let activityMultiplier = 1.2;
    if (newData.activityLevel === "Light") activityMultiplier = 1.375;
    else if (newData.activityLevel === "Moderate") activityMultiplier = 1.55;
    else if (newData.activityLevel === "Active") activityMultiplier = 1.725;

    let tdee = bmr * activityMultiplier;

    if (newData.fitnessGoal === "Weight Loss") {
      tdee -= 500;
    } else if (newData.fitnessGoal === "Muscle Gain") {
      tdee += 300;
    }

    const dailyCalorieTarget = Math.round(tdee);

    await change.after.ref.update({
      dailyCalorieTarget: dailyCalorieTarget,
      targetUpdatedAt: admin.firestore.FieldValue.serverTimestamp()
    });

    return null;
  });
