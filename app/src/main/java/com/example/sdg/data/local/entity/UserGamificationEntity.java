package com.example.sdg.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_gamification")
public class UserGamificationEntity {

    @PrimaryKey
    @NonNull
    private String userId;
    private int totalXp;
    private String currentLevel;
    private int currentStreak;
    private int longestStreak;
    private long lastActiveDate;

    public UserGamificationEntity(@NonNull String userId) {
        this.userId = userId;
        this.totalXp = 150; // Starting XP
        this.currentLevel = "Water Beginner";
        this.currentStreak = 7;
        this.longestStreak = 12;
        this.lastActiveDate = System.currentTimeMillis();
    }

    @NonNull
    public String getUserId() { return userId; }
    public void setUserId(@NonNull String userId) { this.userId = userId; }

    public int getTotalXp() { return totalXp; }
    public void setTotalXp(int totalXp) { this.totalXp = totalXp; }

    public String getCurrentLevel() { return currentLevel; }
    public void setCurrentLevel(String currentLevel) { this.currentLevel = currentLevel; }

    public int getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(int currentStreak) { this.currentStreak = currentStreak; }

    public int getLongestStreak() { return longestStreak; }
    public void setLongestStreak(int longestStreak) { this.longestStreak = longestStreak; }

    public long getLastActiveDate() { return lastActiveDate; }
    public void setLastActiveDate(long lastActiveDate) { this.lastActiveDate = lastActiveDate; }
}
