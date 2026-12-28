package com.example.sdg.data.local;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.example.sdg.data.local.dao.AiUsageDao;
import com.example.sdg.data.local.dao.GamificationDao;
import com.example.sdg.data.local.dao.RecommendationDao;
import com.example.sdg.data.local.dao.UserDao;
import com.example.sdg.data.local.dao.WaterActivityDao;
import com.example.sdg.data.local.entity.AchievementEntity;
import com.example.sdg.data.local.entity.AiUsageEntity;
import com.example.sdg.data.local.entity.ChallengeEntity;
import com.example.sdg.data.local.entity.RecommendationEntity;
import com.example.sdg.data.local.entity.UserAchievementEntity;
import com.example.sdg.data.local.entity.UserChallengeEntity;
import com.example.sdg.data.local.entity.UserGamificationEntity;
import com.example.sdg.data.local.entity.UserEntity;
import com.example.sdg.data.local.entity.WaterActivityEntity;
import com.example.sdg.data.local.entity.XpTransactionEntity;

@Database(entities = {
        UserEntity.class,
        WaterActivityEntity.class,
        AiUsageEntity.class,
        RecommendationEntity.class,
        UserGamificationEntity.class,
        AchievementEntity.class,
        UserAchievementEntity.class,
        ChallengeEntity.class,
        UserChallengeEntity.class,
        XpTransactionEntity.class
}, version = 6, exportSchema = false)
public abstract class AquaWiseDatabase extends RoomDatabase {

    private static volatile AquaWiseDatabase INSTANCE;

    public abstract UserDao userDao();
    public abstract WaterActivityDao waterActivityDao();
    public abstract AiUsageDao aiUsageDao();
    public abstract RecommendationDao recommendationDao();
    public abstract GamificationDao gamificationDao();

    public static AquaWiseDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AquaWiseDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AquaWiseDatabase.class,
                            "aquawise.db"
                    ).fallbackToDestructiveMigration().build();
                }
            }
        }
        return INSTANCE;
    }
}
