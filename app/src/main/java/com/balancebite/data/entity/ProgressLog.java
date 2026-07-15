package com.balancebite.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "progress_logs")
public class ProgressLog {
    @PrimaryKey
    @NonNull
    public String id = "";

    public String userId;
    public String date; // YYYY-MM-DD
    public double weightKg;
    public String note;
    public String photoUrl;

    public ProgressLog() {}
}
