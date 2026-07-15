package com.balancebite.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.balancebite.data.entity.WaterLog;

@Dao
public interface WaterLogDao {
    @Query("SELECT * FROM water_logs WHERE date = :date LIMIT 1")
    LiveData<WaterLog> getByDate(String date);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdate(WaterLog waterLog);

    @Query("UPDATE water_logs SET glasses = :glasses WHERE date = :date")
    void updateGlasses(String date, int glasses);
}
