package com.balancebite.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.List;

@Entity(tableName = "subscriptions")
public class Subscription {
    @PrimaryKey
    @NonNull
    public String id = "";

    public String userId;
    public String status; // active, paused, cancelled
    public String nextBillingDate;
    public String stripeSubscriptionId;
    public List<String> currentMealIds; // The upcoming plan
    public int dailyCalorieTarget;
    public String paymentStatus; // paid, unpaid
    public boolean safetyViolation;
    public String pauseReason;
    
    public Subscription() {}
}
