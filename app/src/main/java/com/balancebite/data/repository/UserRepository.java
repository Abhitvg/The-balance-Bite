package com.balancebite.data.repository;

import android.app.Application;
import android.util.Log;
import androidx.lifecycle.LiveData;
import com.balancebite.data.AppDatabase;
import com.balancebite.data.dao.UserDao;
import com.balancebite.data.entity.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserRepository {
    private UserDao userDao;
    private com.balancebite.data.dao.AddressDao addressDao;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private ExecutorService executorService;
    private static final String TAG = "UserRepository";

    public UserRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        userDao = database.userDao();
        addressDao = database.addressDao();
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        executorService = Executors.newSingleThreadExecutor();
        
        if (auth.getCurrentUser() != null) {
            startSync();
        }
    }

    public LiveData<User> getUser() {
        return userDao.getUser();
    }

    public void startSync() {
        if (auth.getCurrentUser() == null) return;
        String uid = auth.getCurrentUser().getUid();
        db.collection("users").document(uid).addSnapshotListener((snapshot, error) -> {
            if (error != null) {
                Log.w(TAG, "Listen failed.", error);
                return;
            }
            if (snapshot != null && snapshot.exists()) {
                User user = snapshot.toObject(User.class);
                if (user != null) {
                    user.id = snapshot.getId();
                    executorService.execute(() -> {
                        userDao.insert(user);
                    });
                }
            }
        });
    }

    public void saveUser(User user) {
        String uid = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : user.id;
        if (uid == null || uid.isEmpty()) return;
        
        user.id = uid;
        executorService.execute(() -> userDao.insert(user));

        db.collection("users").document(uid).set(user)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "User updated in Firestore"))
                .addOnFailureListener(e -> Log.e(TAG, "Error updating Firestore", e));
    }

    public void updateUserAndAddress(User user, com.balancebite.data.entity.Address address, Runnable onComplete) {
        String uid = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : user.id;
        if (uid == null || uid.isEmpty()) return;

        user.id = uid;
        address.userId = uid;

        executorService.execute(() -> {
            userDao.insert(user);
            addressDao.insert(address);
        });

        com.google.firebase.firestore.WriteBatch batch = db.batch();
        batch.set(db.collection("users").document(uid), user);
        batch.set(db.collection("addresses").document(address.id), address);

        batch.commit()
             .addOnSuccessListener(aVoid -> {
                 Log.d(TAG, "User and Address updated in Firestore via batch");
                 if (onComplete != null) onComplete.run();
             })
             .addOnFailureListener(e -> Log.e(TAG, "Error updating User/Address batch", e));
    }
}
