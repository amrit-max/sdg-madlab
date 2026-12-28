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
import com.example.sdg.data.local.entity.XpTransactionEntity;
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

    @Query("SELECT * FROM user_challenges WHERE id = :id")
    UserChallengeEntity getUserChallenge(String id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertXpTransaction(XpTransactionEntity transaction);

    /** How many times an action was already rewarded with XP since a point in time. */
    @Query("SELECT COUNT(*) FROM xp_transactions WHERE userId = :userId AND source = :source AND timestamp >= :since AND xpAmount > 0")
    int countRewardedSince(String userId, String source, long since);

    @Query("SELECT * FROM xp_transactions WHERE userId = :userId ORDER BY timestamp DESC LIMIT :limit")
    List<XpTransactionEntity> getRecentXp(String userId, int limit);

    @Query("SELECT * FROM user_challenges WHERE userId = :userId")
    List<UserChallengeEntity> getUserChallenges(String userId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUserChallenge(UserChallengeEntity userChallenge);
}
