package com.example.sdg.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.example.sdg.data.local.entity.RecommendationEntity;
import java.util.List;

@Dao
public interface RecommendationDao {

    @Query("SELECT * FROM recommendations WHERE userId = :userId AND isDismissed = 0 ORDER BY timestamp DESC")
    List<RecommendationEntity> getActiveRecommendations(String userId);

    @Query("SELECT * FROM recommendations WHERE userId = :userId AND isCompleted = 1 ORDER BY timestamp DESC")
    List<RecommendationEntity> getCompletedRecommendations(String userId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertRecommendation(RecommendationEntity recommendation);

    @Update
    void updateRecommendation(RecommendationEntity recommendation);

    @Delete
    void deleteRecommendation(RecommendationEntity recommendation);
}
