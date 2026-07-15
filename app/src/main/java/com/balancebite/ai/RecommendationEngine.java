package com.balancebite.ai;

import com.balancebite.data.entity.Meal;
import com.balancebite.data.entity.User;
import java.util.ArrayList;
import java.util.List;

public class RecommendationEngine {

    /**
     * Calculates the daily calorie target using a simplified metabolic equation.
     */
    public static int calculateCalorieTarget(User user) {
        // Generalized BMR calculation
        double bmr = (10 * user.weight) + (6.25 * user.height) - (5 * user.age);
        
        double activityMultiplier = 1.2; // Sedentary
        if ("Light".equalsIgnoreCase(user.activityLevel)) activityMultiplier = 1.375;
        else if ("Moderate".equalsIgnoreCase(user.activityLevel)) activityMultiplier = 1.55;
        else if ("Active".equalsIgnoreCase(user.activityLevel)) activityMultiplier = 1.725;
        
        double tdee = bmr * activityMultiplier;
        
        // Adjust based on fitness goal
        if ("Weight Loss".equalsIgnoreCase(user.fitnessGoal)) {
            tdee -= 500; // Caloric deficit
        } else if ("Muscle Gain".equalsIgnoreCase(user.fitnessGoal)) {
            tdee += 300; // Caloric surplus
        }
        
        return (int) tdee;
    }

    /**
     * Suggests meals based on dietary preferences and calorie target.
     */
    public static List<Meal> suggestMealPlan(User user, List<Meal> allMeals) {
        List<Meal> suggestedPlan = new ArrayList<>();
        int targetCalories = calculateCalorieTarget(user);
        
        // Basic rule-based filtering
        List<Meal> suitableMeals = new ArrayList<>();
        for (Meal meal : allMeals) {
            if (user.dietaryPreferences == null || user.dietaryPreferences.isEmpty() || (user.dietaryPreferences.size() == 1 && "None".equalsIgnoreCase(user.dietaryPreferences.get(0)))) {
                suitableMeals.add(meal);
            } else if (meal.tags != null) {
                boolean match = false;
                for (String pref : user.dietaryPreferences) {
                    for (String tag : meal.tags) {
                        if (tag.toLowerCase().contains(pref.toLowerCase())) {
                            match = true;
                            break;
                        }
                    }
                }
                if (match) suitableMeals.add(meal);
            }
        }
        
        // Simplistic selection: pick the first one of each category
        Meal breakfast = findMealByCategory(suitableMeals, "Breakfast");
        Meal lunch = findMealByCategory(suitableMeals, "Lunch");
        Meal dinner = findMealByCategory(suitableMeals, "Dinner");
        Meal snack = findMealByCategory(suitableMeals, "Snack");
        
        if (breakfast != null) suggestedPlan.add(breakfast);
        if (lunch != null) suggestedPlan.add(lunch);
        if (dinner != null) suggestedPlan.add(dinner);
        if (snack != null) suggestedPlan.add(snack);
        
        return suggestedPlan;
    }
    
    private static Meal findMealByCategory(List<Meal> meals, String category) {
        for (Meal meal : meals) {
            if (category.equalsIgnoreCase(meal.category)) {
                return meal;
            }
        }
        return null;
    }
}
