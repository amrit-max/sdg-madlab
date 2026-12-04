package com.example.sdg.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.example.sdg.data.local.entity.WaterActivityEntity;
import java.util.List;

@Dao
public interface WaterActivityDao {

    @Query("SELECT * FROM water_activities WHERE userId = :userId ORDER BY timestamp DESC")
    List<WaterActivityEntity> getActivitiesForUser(String userId);

    @Query("SELECT SUM(amountLitres) FROM water_activities WHERE userId = :userId AND timestamp >= :startTime AND timestamp <= :endTime")
    Double getTotalConsumptionBetween(String userId, long startTime, long endTime);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertActivity(WaterActivityEntity activity);

    @Update
    void updateActivity(WaterActivityEntity activity);

    @Delete
    void deleteActivity(WaterActivityEntity activity);
}
