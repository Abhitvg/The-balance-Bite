package com.balancebite.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.balancebite.data.entity.Subscription;

import androidx.room.OnConflictStrategy;

@Dao
public interface SubscriptionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Subscription subscription);

    @Update
    void update(Subscription subscription);

    @Query("SELECT * FROM subscriptions WHERE userId = :userId LIMIT 1")
    LiveData<Subscription> getSubscriptionForUser(String userId);
    
    @Query("SELECT * FROM subscriptions WHERE userId = :userId LIMIT 1")
    Subscription getSubscriptionForUserSync(String userId);
}
