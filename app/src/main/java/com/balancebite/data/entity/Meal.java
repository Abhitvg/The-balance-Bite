package com.balancebite.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.List;

@Entity(tableName = "meals")
public class Meal {
    @PrimaryKey
    @NonNull
    public String id = "";

    public String name;
    public String description;
    public int calories;
    public int protein; // in grams
    public int carbs; // in grams
    public int fat; // in grams
    public String category; // Breakfast, Lunch, Dinner, Snack
    
    // Updated lists
    public List<String> tags; // e.g. ["Vegan", "High-Protein"]
    public List<String> allergens; // e.g. ["Peanuts", "Dairy"]
    public List<String> ingredients; // e.g. ["Chicken", "Rice", "Broccoli"]

    public String imageUrl;

    public Meal() {}
}
