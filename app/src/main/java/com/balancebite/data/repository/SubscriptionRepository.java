package com.balancebite.data.repository;

import android.app.Application;
import android.util.Log;
import androidx.lifecycle.LiveData;
import com.balancebite.data.AppDatabase;
import com.balancebite.data.dao.SubscriptionDao;
import com.balancebite.data.entity.Subscription;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.functions.FirebaseFunctions;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SubscriptionRepository {
    private SubscriptionDao subscriptionDao;
    private FirebaseFirestore db;
    private FirebaseFunctions functions;
    private FirebaseAuth auth;
    private ExecutorService executorService;
    private static final String TAG = "SubscriptionRepo";

    public SubscriptionRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        subscriptionDao = database.subscriptionDao();
        db = FirebaseFirestore.getInstance();
        functions = FirebaseFunctions.getInstance();
        auth = FirebaseAuth.getInstance();
        executorService = Executors.newSingleThreadExecutor();
        
        if (auth.getCurrentUser() != null) {
            startSync();
        }
    }

    public LiveData<Subscription> getSubscription() {
        if (auth.getCurrentUser() == null) return null;
        return subscriptionDao.getSubscriptionForUser(auth.getCurrentUser().getUid());
    }

    public void startSync() {
        if (auth.getCurrentUser() == null) return;
        String uid = auth.getCurrentUser().getUid();
        
        db.collection("subscriptions")
            .whereEqualTo("userId", uid)
            .limit(1)
            .addSnapshotListener((snapshot, error) -> {
                if (error != null) {
                    Log.w(TAG, "Listen failed.", error);
                    return;
                }
                if (snapshot != null && !snapshot.isEmpty()) {
                    Subscription sub = snapshot.getDocuments().get(0).toObject(Subscription.class);
                    if (sub != null) {
                        sub.id = snapshot.getDocuments().get(0).getId();
                        executorService.execute(() -> subscriptionDao.insert(sub));
                    }
                }
            });
    }

    public void insertSubscription(Subscription subscription) {
        String uid = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : subscription.userId;
        if (uid == null || uid.isEmpty()) return;
        
        subscription.userId = uid;
        executorService.execute(() -> subscriptionDao.insert(subscription));

        db.collection("subscriptions").document(subscription.id).set(subscription)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Subscription inserted in Firestore"))
                .addOnFailureListener(e -> Log.e(TAG, "Error inserting Subscription in Firestore", e));
    }

    public void assignMealPlan(String subscriptionId, List<String> mealIds, OnPlanAssignedCallback callback) {
        Map<String, Object> data = new HashMap<>();
        data.put("subscriptionId", subscriptionId);
        data.put("mealIds", mealIds);

        functions.getHttpsCallable("assignMealPlan")
                .call(data)
                .addOnSuccessListener(result -> {
                    if (callback != null) callback.onSuccess();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to assign meal plan due to safety conflict", e);
                    if (callback != null) callback.onFailure(e.getMessage());
                });
    }

    public interface OnPlanAssignedCallback {
        void onSuccess();
        void onFailure(String error);
    }
}
