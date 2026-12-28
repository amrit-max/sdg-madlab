package com.example.sdg.domain.model;

import com.example.sdg.data.local.entity.AchievementEntity;

/** A badge and whether this user has earned it. */
public class BadgeStatus {
    public final AchievementEntity achievement;
    public final boolean unlocked;
    public final long unlockedAt;

    public BadgeStatus(AchievementEntity achievement, boolean unlocked, long unlockedAt) {
        this.achievement = achievement;
        this.unlocked = unlocked;
        this.unlockedAt = unlockedAt;
    }
}
