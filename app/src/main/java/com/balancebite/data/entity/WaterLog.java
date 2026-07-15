package com.balancebite.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "water_logs")
public class WaterLog {
    @PrimaryKey
    @NonNull
    public String date = ""; // format: yyyy-MM-dd

    public int glasses;
    public int goal; // default 8

    public WaterLog() {
        this.goal = 8;
    }
}
