import * as functions from "firebase-functions";
import * as admin from "firebase-admin";
import { GoogleGenerativeAI } from "@google/generative-ai";

export const generateAIPlan = functions.https.onCall(async (data, context) => {
    if (!context.auth) throw new functions.https.HttpsError("unauthenticated", "Must be logged in.");
    const userId = context.auth.uid;
    
    // Get user preferences
    const userDoc = await admin.firestore().collection("users").doc(userId).get();
    const user = userDoc.data();
    if (!user) throw new functions.https.HttpsError("not-found", "User not found.");
    
    const calorieTarget = user.dailyCalorieTarget || 2000;
    const allergens = user.allergens || [];
    const normalizedAllergens = allergens.map((a: string) => a.trim().toLowerCase());

    // Get all available meals
    const mealsSnapshot = await admin.firestore().collection("meals").get();
    const allMeals = mealsSnapshot.docs.map(doc => ({ id: doc.id, ...doc.data() }));

    // Filter out meals containing allergens
    const safeMeals = allMeals.filter(meal => {
        const mealAllergens = (meal.allergens || []).map((a: string) => a.trim().toLowerCase());
        return !normalizedAllergens.some((a: string) => mealAllergens.includes(a));
    });

    if (safeMeals.length === 0) {
        throw new functions.https.HttpsError("failed-precondition", "No safe meals available for your allergen profile.");
    }

    // Initialize Gemini API (in production, use Firebase Secret Manager or functions.config)
    const apiKey = process.env.GEMINI_API_KEY || "DUMMY_KEY"; 
    
    // Fallback logic if API key isn't provided (for demo purposes)
    if (apiKey === "DUMMY_KEY") {
        console.warn("No GEMINI_API_KEY set. Falling back to basic selection.");
        // Just pick top 3 safe meals
        const mealIds = safeMeals.slice(0, 3).map(m => m.id);
        return { mealIds };
    }

    try {
        const genAI = new GoogleGenerativeAI(apiKey);
        const model = genAI.getGenerativeModel({ model: "gemini-1.5-flash" });

        const prompt = `
        You are an AI nutritionist. Select a 3-meal plan from the following safe options to hit a daily target of ${calorieTarget} calories as closely as possible.
        Available Meals:
        ${JSON.stringify(safeMeals.map(m => ({ id: m.id, name: m.name, calories: m.calories })))}
        
        Return ONLY a JSON array of 3 meal IDs. Do not include any markdown formatting or explanation. Example: ["id1", "id2", "id3"]
        `;

        const result = await model.generateContent(prompt);
        const responseText = result.response.text().trim();
        
        let mealIds: string[] = [];
        try {
            mealIds = JSON.parse(responseText.replace(/```json/g, '').replace(/```/g, '').trim());
        } catch (e) {
            console.error("Failed to parse Gemini response:", responseText);
            throw new Error("Invalid format returned by AI.");
        }

        return { mealIds };
    } catch (e) {
        console.error("AI Generation Error", e);
        throw new functions.https.HttpsError("internal", "Failed to generate AI plan.");
    }
});
