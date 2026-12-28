package com.example.sdg.domain.engine;

import com.example.sdg.data.local.entity.AchievementEntity;
import com.example.sdg.data.local.entity.ChallengeEntity;
import com.example.sdg.domain.model.GameEvent;
import com.example.sdg.utils.DayUtils;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure gamification rules (no Android or database code), so they are easy to read and test.
 *
 * XP rules
 *   - Log water ............ +10 XP, at most 5 rewarded logs per day
 *   - Log AI use ........... +10 XP, at most 3 rewarded logs per day
 *   - Complete a tip ....... +25 XP (each tip can only be completed once)
 *   - Finish a daily challenge: the challenge's own reward, once per day
 *
 * Streak: a day counts when the user logs anything. Logging on consecutive days grows the
 * streak; missing a whole day resets it to 1 on the next log (and shows 0 until then).
 */
public class GamificationEngine {

    public static final int XP_WATER_LOG = 10;
    public static final int WATER_LOG_XP_PER_DAY = 5;
    public static final int XP_AI_LOG = 10;
    public static final int AI_LOG_XP_PER_DAY = 3;
    public static final int XP_TIP_COMPLETED = 25;

    public static final String SOURCE_WATER = "water_log";
    public static final String SOURCE_AI = "ai_log";
    public static final String SOURCE_TIP = "tip_completed";
    public static final String SOURCE_CHALLENGE = "challenge:";

    // Badge ids
    public static final String ACH_FIRST_DROP = "ach_1";
    public static final String ACH_STREAK_7 = "ach_2";
    public static final String ACH_SMART_SAVER = "ach_3";
    public static final String ACH_GUARDIAN = "ach_4";
    public static final String ACH_AI_CONSCIOUS = "ach_5";
    public static final String ACH_CHAMPION = "ach_6";

    // Challenge ids
    public static final String CHAL_QUICK_SHOWER = "chal_quick_shower";
    public static final String CHAL_HYDRATE = "chal_hydrate";
    public static final String CHAL_TIP = "chal_tip";
    public static final String CHAL_AI = "chal_ai";

    public static final int QUICK_SHOWER_MAX_MINUTES = 5;

    // ---------------------------------------------------------------- levels

    public String calculateLevel(int totalXp) {
        if (totalXp >= 2001) return "Water Legend";
        if (totalXp >= 1001) return "Water Champion";
        if (totalXp >= 501) return "Water Guardian";
        if (totalXp >= 201) return "Water Explorer";
        return "Water Beginner";
    }

    public int getXpRequiredForNextLevel(int totalXp) {
        if (totalXp >= 2001) return 3000;
        if (totalXp >= 1001) return 2001;
        if (totalXp >= 501) return 1001;
        if (totalXp >= 201) return 501;
        return 201;
    }

    // ---------------------------------------------------------------- XP

    /** XP an event is worth, given how many times that action was already rewarded today. */
    public int xpForEvent(GameEvent event, int rewardedTodaySoFar) {
        switch (event.type) {
            case WATER_LOGGED:
                return rewardedTodaySoFar < WATER_LOG_XP_PER_DAY ? XP_WATER_LOG : 0;
            case AI_LOGGED:
                return rewardedTodaySoFar < AI_LOG_XP_PER_DAY ? XP_AI_LOG : 0;
            case TIP_COMPLETED:
                return XP_TIP_COMPLETED;
            default:
                return 0;
        }
    }

    public String xpSource(GameEvent event) {
        switch (event.type) {
            case WATER_LOGGED: return SOURCE_WATER;
            case AI_LOGGED: return SOURCE_AI;
            default: return SOURCE_TIP;
        }
    }

    // ---------------------------------------------------------------- streaks

    /** Streak after the user is active at {@code now}. lastActive == 0 means never active. */
    public int nextStreak(int currentStreak, long lastActive, long now) {
        if (lastActive <= 0) return 1;
        int gap = DayUtils.daysBetween(lastActive, now);
        if (gap <= 0) return Math.max(1, currentStreak); // already counted today
        if (gap == 1) return currentStreak + 1;           // consecutive day
        return 1;                                         // missed a day: start again
    }

    /** Streak to display right now: drops to 0 once a full day has been missed. */
    public int displayStreak(int currentStreak, long lastActive, long now) {
        if (lastActive <= 0) return 0;
        return DayUtils.daysBetween(lastActive, now) <= 1 ? currentStreak : 0;
    }

    // ---------------------------------------------------------------- badges

    /** Lifetime numbers that badges are judged on. */
    public static class Stats {
        public int waterLogs;
        public int aiLogs;
        public int tipsCompleted;
        public int longestStreak;
        public int totalXp;
    }

    public List<AchievementEntity> getInitialAchievements() {
        List<AchievementEntity> list = new ArrayList<>();
        list.add(new AchievementEntity(ACH_FIRST_DROP, "First Drop", "Logged your first water activity", "ic_drop", "Log 1 water activity"));
        list.add(new AchievementEntity(ACH_STREAK_7, "Seven-Day Streak", "Logged something 7 days in a row", "ic_fire", "Log 7 days in a row"));
        list.add(new AchievementEntity(ACH_SMART_SAVER, "Smart Saver", "Completed 5 conservation tips", "ic_shield", "Complete 5 tips"));
        list.add(new AchievementEntity(ACH_GUARDIAN, "Water Guardian", "Reached Water Guardian level", "ic_guardian", "Reach 501 XP"));
        list.add(new AchievementEntity(ACH_AI_CONSCIOUS, "AI Conscious", "Tracked your AI water footprint", "ic_ai", "Log AI use 3 times"));
        list.add(new AchievementEntity(ACH_CHAMPION, "Conservation Champion", "Reached Water Champion level", "ic_champion", "Reach 1001 XP"));
        return list;
    }

    public boolean isEarned(String achievementId, Stats s) {
        switch (achievementId) {
            case ACH_FIRST_DROP: return s.waterLogs >= 1;
            case ACH_STREAK_7: return s.longestStreak >= 7;
            case ACH_SMART_SAVER: return s.tipsCompleted >= 5;
            case ACH_GUARDIAN: return s.totalXp >= 501;
            case ACH_AI_CONSCIOUS: return s.aiLogs >= 3;
            case ACH_CHAMPION: return s.totalXp >= 1001;
            default: return false;
        }
    }

    // ---------------------------------------------------------------- daily challenges

    /** Challenges reset every day; progress is stored per user per day. */
    public List<ChallengeEntity> getInitialChallenges() {
        List<ChallengeEntity> list = new ArrayList<>();
        list.add(new ChallengeEntity(CHAL_QUICK_SHOWER, "Quick shower", "Log a shower of 5 minutes or less", 1, 50, "Bathroom"));
        list.add(new ChallengeEntity(CHAL_HYDRATE, "Stay hydrated", "Log 8 glasses of water", 8, 30, "Drinking"));
        list.add(new ChallengeEntity(CHAL_TIP, "Put a tip into practice", "Complete one conservation tip", 1, 40, "General"));
        list.add(new ChallengeEntity(CHAL_AI, "Know your AI footprint", "Log your AI use for today", 1, 20, "AI"));
        return list;
    }

    /** How much an event moves a challenge forward (0 = not relevant). */
    public int challengeIncrement(String challengeId, GameEvent e) {
        switch (challengeId) {
            case CHAL_QUICK_SHOWER:
                return e.type == GameEvent.Type.WATER_LOGGED && "Showering".equals(e.category)
                        && e.durationMinutes > 0 && e.durationMinutes <= QUICK_SHOWER_MAX_MINUTES ? 1 : 0;
            case CHAL_HYDRATE:
                return e.type == GameEvent.Type.WATER_LOGGED && "Drinking".equals(e.category) ? e.quantity : 0;
            case CHAL_TIP:
                return e.type == GameEvent.Type.TIP_COMPLETED ? 1 : 0;
            case CHAL_AI:
                return e.type == GameEvent.Type.AI_LOGGED ? 1 : 0;
            default:
                return 0;
        }
    }
}
