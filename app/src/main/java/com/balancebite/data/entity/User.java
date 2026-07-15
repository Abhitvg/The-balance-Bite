package com.balancebite.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.List;

@Entity(tableName = "users")
public class User {
    @PrimaryKey
    @NonNull
    public String id = "";

    public String name;
    public int age;
    public double weight; // in kg
    public double height; // in cm
    public String activityLevel; // Sedentary, Light, Moderate, Active
    
    // Updated lists
    public List<String> dietaryPreferences; // e.g. ["Vegan", "Keto"]
    public List<String> allergens; // e.g. ["Peanuts", "Dairy"]
    
    public String fitnessGoal; // Weight Loss, Muscle Gain, Maintenance
    public String sex; // Male, Female
    public int dailyCalorieTarget;
    public String stripeCustomerId; // Future use
    public boolean onboardingComplete;

    public User() {}
}
