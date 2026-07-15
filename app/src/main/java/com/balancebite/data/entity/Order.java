package com.balancebite.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.List;

@Entity(tableName = "orders")
public class Order {
    @PrimaryKey
    @NonNull
    public String id = "";

    public String userId;
    public String subscriptionId;
    public List<String> mealIds;
    public String status; // scheduled, delivered, cancelled
    public String cancelReason;
    public boolean safetyViolation;
    public String deliveryDate;

    public Order() {}
}
