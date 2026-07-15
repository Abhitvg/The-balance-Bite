package com.balancebite.data.repository;

import android.app.Application;
import android.util.Log;
import androidx.lifecycle.LiveData;
import com.balancebite.data.AppDatabase;
import com.balancebite.data.dao.MealDao;
import com.balancebite.data.entity.Meal;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MealRepository {
    private MealDao mealDao;
    private FirebaseFirestore db;
    private ExecutorService executorService;
    private static final String TAG = "MealRepository";

    public MealRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        mealDao = database.mealDao();
        db = FirebaseFirestore.getInstance();
        executorService = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<Meal>> getAllMeals() {
        return mealDao.getAllMeals();
    }

    public void syncMeals() {
        db.collection("meals").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Meal> meals = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Meal meal = doc.toObject(Meal.class);
                        if (meal != null) {
                            meal.id = doc.getId();
                            meals.add(meal);
                        }
                    }
                    executorService.execute(() -> mealDao.insertAll(meals));
                })
                .addOnFailureListener(e -> Log.e(TAG, "Error syncing meals", e));
    }
}
