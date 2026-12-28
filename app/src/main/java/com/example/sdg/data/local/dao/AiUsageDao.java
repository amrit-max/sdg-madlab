package com.example.sdg.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.example.sdg.data.local.entity.AiUsageEntity;
import java.util.List;

@Dao
public interface AiUsageDao {

    @Query("SELECT * FROM ai_usages WHERE userId = :userId ORDER BY timestamp DESC")
    List<AiUsageEntity> getAiUsagesForUser(String userId);

    @Query("SELECT SUM(estimatedWaterMl) FROM ai_usages WHERE userId = :userId")
    Double getTotalAiWaterMlForUser(String userId);

    @Query("SELECT * FROM ai_usages WHERE userId = :userId AND timestamp >= :startTime AND timestamp < :endTime ORDER BY timestamp DESC")
    List<AiUsageEntity> getAiUsagesBetween(String userId, long startTime, long endTime);

    @Query("SELECT COUNT(*) FROM ai_usages WHERE userId = :userId")
    int countForUser(String userId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAiUsage(AiUsageEntity usage);

    @Delete
    void deleteAiUsage(AiUsageEntity usage);
}
