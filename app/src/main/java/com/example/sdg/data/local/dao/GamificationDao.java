package com.example.sdg.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import com.example.sdg.data.local.entity.AchievementEntity;
import com.example.sdg.data.local.entity.ChallengeEntity;
import com.example.sdg.data.local.entity.UserAchievementEntity;
import com.example.sdg.data.local.entity.UserChallengeEntity;
import com.example.sdg.data.local.entity.UserGamificationEntity;
import java.util.List;

@Dao
public interface GamificationDao {

    @Query("SELECT * FROM user_gamification WHERE userId = :userId")
    UserGamificationEntity getUserGamification(String userId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUserGamification(UserGamificationEntity userGamification);

    @Update
    void updateUserGamification(UserGamificationEntity userGamification);

    @Query("SELECT * FROM achievements")
    List<AchievementEntity> getAllAchievements();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAchievement(AchievementEntity achievement);

    @Query("SELECT * FROM user_achievements WHERE userId = :userId")
    List<UserAchievementEntity> getUserAchievements(String userId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUserAchievement(UserAchievementEntity userAchievement);

    @Query("SELECT * FROM challenges")
    List<ChallengeEntity> getAllChallenges();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertChallenge(ChallengeEntity challenge);

    @Query("SELECT * FROM user_challenges WHERE userId = :userId")
    List<UserChallengeEntity> getUserChallenges(String userId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUserChallenge(UserChallengeEntity userChallenge);
}
