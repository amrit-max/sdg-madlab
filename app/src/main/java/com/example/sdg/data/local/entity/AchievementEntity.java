package com.example.sdg.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "achievements")
public class AchievementEntity {

    @PrimaryKey
    @NonNull
    private String achievementId;
    private String badgeName;
    private String description;
    private String iconName;
    private String unlockCondition;

    public AchievementEntity(@NonNull String achievementId, String badgeName, String description, String iconName, String unlockCondition) {
        this.achievementId = achievementId;
        this.badgeName = badgeName;
        this.description = description;
        this.iconName = iconName;
        this.unlockCondition = unlockCondition;
    }

    @NonNull
    public String getAchievementId() { return achievementId; }
    public void setAchievementId(@NonNull String achievementId) { this.achievementId = achievementId; }

    public String getBadgeName() { return badgeName; }
    public void setBadgeName(String badgeName) { this.badgeName = badgeName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIconName() { return iconName; }
    public void setIconName(String iconName) { this.iconName = iconName; }

    public String getUnlockCondition() { return unlockCondition; }
    public void setUnlockCondition(String unlockCondition) { this.unlockCondition = unlockCondition; }
}
