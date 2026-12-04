package com.example.sdg.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_achievements")
public class UserAchievementEntity {

    @PrimaryKey
    @NonNull
    private String id;
    private String userId;
    private String achievementId;
    private boolean isUnlocked;
    private long unlockedAt;

    public UserAchievementEntity(@NonNull String id, String userId, String achievementId, boolean isUnlocked, long unlockedAt) {
        this.id = id;
        this.userId = userId;
        this.achievementId = achievementId;
        this.isUnlocked = isUnlocked;
        this.unlockedAt = unlockedAt;
    }

    @NonNull
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getAchievementId() { return achievementId; }
    public void setAchievementId(String achievementId) { this.achievementId = achievementId; }

    public boolean isUnlocked() { return isUnlocked; }
    public void setUnlocked(boolean unlocked) { isUnlocked = unlocked; }

    public long getUnlockedAt() { return unlockedAt; }
    public void setUnlockedAt(long unlockedAt) { this.unlockedAt = unlockedAt; }
}
