package com.balancebite.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.balancebite.data.entity.ProgressLog;
import java.util.List;

@Dao
public interface ProgressLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ProgressLog progressLog);

    @Update
    void update(ProgressLog progressLog);

    @Query("SELECT * FROM progress_logs WHERE userId = :userId ORDER BY date DESC")
    LiveData<List<ProgressLog>> getProgressLogsForUser(String userId);
}
