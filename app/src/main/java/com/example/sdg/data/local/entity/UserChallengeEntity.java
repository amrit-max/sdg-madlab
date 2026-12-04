package com.example.sdg.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_challenges")
public class UserChallengeEntity {

    @PrimaryKey
    @NonNull
    private String id;
    private String userId;
    private String challengeId;
    private int progressCount;
    private boolean isCompleted;

    public UserChallengeEntity(@NonNull String id, String userId, String challengeId, int progressCount, boolean isCompleted) {
        this.id = id;
        this.userId = userId;
        this.challengeId = challengeId;
        this.progressCount = progressCount;
        this.isCompleted = isCompleted;
    }

    @NonNull
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getChallengeId() { return challengeId; }
    public void setChallengeId(String challengeId) { this.challengeId = challengeId; }

    public int getProgressCount() { return progressCount; }
    public void setProgressCount(int progressCount) { this.progressCount = progressCount; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }
}
