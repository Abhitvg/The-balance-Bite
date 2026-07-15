package com.balancebite.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.balancebite.data.entity.Meal;
import java.util.List;

import androidx.room.OnConflictStrategy;

@Dao
public interface MealDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Meal> meals);

    @Query("SELECT * FROM meals")
    LiveData<List<Meal>> getAllMeals();

    @Query("SELECT * FROM meals WHERE category = :category")
    List<Meal> getMealsByCategorySync(String category);
    
    @Query("SELECT * FROM meals")
    List<Meal> getAllMealsSync();

    @Query("SELECT * FROM meals WHERE id = :mealId LIMIT 1")
    Meal getMealByIdSync(String mealId);
}
