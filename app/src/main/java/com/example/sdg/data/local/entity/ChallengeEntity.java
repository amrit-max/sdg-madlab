package com.example.sdg.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "challenges")
public class ChallengeEntity {

    @PrimaryKey
    @NonNull
    private String challengeId;
    private String title;
    private String description;
    private int targetCount;
    private int rewardXp;
    private String category;

    public ChallengeEntity(@NonNull String challengeId, String title, String description, int targetCount, int rewardXp, String category) {
        this.challengeId = challengeId;
        this.title = title;
        this.description = description;
        this.targetCount = targetCount;
        this.rewardXp = rewardXp;
        this.category = category;
    }

    @NonNull
    public String getChallengeId() { return challengeId; }
    public void setChallengeId(@NonNull String challengeId) { this.challengeId = challengeId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getTargetCount() { return targetCount; }
    public void setTargetCount(int targetCount) { this.targetCount = targetCount; }

    public int getRewardXp() { return rewardXp; }
    public void setRewardXp(int rewardXp) { this.rewardXp = rewardXp; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
