package com.example.sdg.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.sdg.data.local.entity.AiUsageEntity;
import com.example.sdg.data.local.entity.RecommendationEntity;
import com.example.sdg.data.local.entity.UserEntity;
import com.example.sdg.data.local.entity.WaterActivityEntity;
import com.example.sdg.domain.engine.GamificationEngine;
import com.example.sdg.domain.engine.RecommendationEngine;
import com.example.sdg.domain.model.GameEvent;
import com.example.sdg.utils.DayUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class EnginesTest {
    private final GamificationEngine g = new GamificationEngine();
    private static final long DAY = 86_400_000L;
    private final long noon = DayUtils.startOfToday() + DAY / 2;

    // ---------------- streaks
    @Test public void firstEverActivityStartsStreakAtOne() {
        assertEquals(1, g.nextStreak(0, 0, noon));
    }
    @Test public void sameDayDoesNotGrowStreak() {
        assertEquals(4, g.nextStreak(4, noon - 3_600_000, noon));
    }
    @Test public void consecutiveDayGrowsStreak() {
        assertEquals(5, g.nextStreak(4, noon - DAY, noon));
    }
    @Test public void missedDayResetsStreak() {
        assertEquals(1, g.nextStreak(9, noon - 2 * DAY, noon));
    }
    @Test public void displayedStreakIsZeroAfterMissedDay() {
        assertEquals(6, g.displayStreak(6, noon - DAY, noon));
        assertEquals(0, g.displayStreak(6, noon - 2 * DAY, noon));
        assertEquals(0, g.displayStreak(0, 0, noon));
    }

    // ---------------- XP & levels
    @Test public void waterXpIsCappedPerDay() {
        GameEvent e = GameEvent.water("Drinking", 0, 1);
        assertEquals(10, g.xpForEvent(e, 0));
        assertEquals(10, g.xpForEvent(e, 4));
        assertEquals(0, g.xpForEvent(e, 5));
    }
    @Test public void aiXpIsCappedPerDay() {
        assertEquals(10, g.xpForEvent(GameEvent.ai(), 2));
        assertEquals(0, g.xpForEvent(GameEvent.ai(), 3));
    }
    @Test public void levelsFollowThresholds() {
        assertEquals("Water Beginner", g.calculateLevel(0));
        assertEquals("Water Beginner", g.calculateLevel(200));
        assertEquals("Water Explorer", g.calculateLevel(201));
        assertEquals("Water Guardian", g.calculateLevel(501));
        assertEquals("Water Champion", g.calculateLevel(1001));
        assertEquals("Water Legend", g.calculateLevel(2001));
    }

    // ---------------- challenges
    @Test public void quickShowerOnlyCountsShortShowers() {
        assertEquals(1, g.challengeIncrement(GamificationEngine.CHAL_QUICK_SHOWER, GameEvent.water("Showering", 5, 5)));
        assertEquals(0, g.challengeIncrement(GamificationEngine.CHAL_QUICK_SHOWER, GameEvent.water("Showering", 9, 9)));
        assertEquals(0, g.challengeIncrement(GamificationEngine.CHAL_QUICK_SHOWER, GameEvent.water("Laundry", 0, 1)));
    }
    @Test public void hydrationCountsGlasses() {
        assertEquals(3, g.challengeIncrement(GamificationEngine.CHAL_HYDRATE, GameEvent.water("Drinking", 0, 3)));
        assertEquals(0, g.challengeIncrement(GamificationEngine.CHAL_HYDRATE, GameEvent.ai()));
    }

    // ---------------- badges
    @Test public void badgesUnlockOnTheirConditions() {
        GamificationEngine.Stats s = new GamificationEngine.Stats();
        assertFalse(g.isEarned(GamificationEngine.ACH_FIRST_DROP, s));
        s.waterLogs = 1;
        assertTrue(g.isEarned(GamificationEngine.ACH_FIRST_DROP, s));
        s.longestStreak = 6;
        assertFalse(g.isEarned(GamificationEngine.ACH_STREAK_7, s));
        s.longestStreak = 7;
        assertTrue(g.isEarned(GamificationEngine.ACH_STREAK_7, s));
        s.aiLogs = 3; s.tipsCompleted = 5; s.totalXp = 1001;
        assertTrue(g.isEarned(GamificationEngine.ACH_AI_CONSCIOUS, s));
        assertTrue(g.isEarned(GamificationEngine.ACH_SMART_SAVER, s));
        assertTrue(g.isEarned(GamificationEngine.ACH_GUARDIAN, s));
        assertTrue(g.isEarned(GamificationEngine.ACH_CHAMPION, s));
    }

    // ---------------- recommendations
    private static boolean has(List<RecommendationEntity> list, String key) {
        for (RecommendationEntity r : list) if (r.getRecommendationId().endsWith("_rec_" + key)) return true;
        return false;
    }
    private static RecommendationEntity get(List<RecommendationEntity> list, String key) {
        for (RecommendationEntity r : list) if (r.getRecommendationId().endsWith("_rec_" + key)) return r;
        throw new AssertionError(key);
    }

    @Test public void recommendationsFollowAnswers() {
        UserEntity u = new UserEntity("u", "a@b.c", "A");
        u.setHouseholdSize(2);
        u.setShowerDurationMinutes(10);
        u.setShowersDaily(1);
        u.setToiletFlushType("Dual flush");
        u.setDishwashingMethod("Dishwasher");
        u.setLaundryLoadsPerWeek(2);
        List<RecommendationEntity> recs = new RecommendationEngine().generate("u", u,
                Collections.emptyList(), Collections.emptyList());
        assertTrue(has(recs, "shower"));
        assertEquals((10 - 5) * 9.0 * 7, get(recs, "shower").getEstimatedSavingLitres(), 0.01);
        assertFalse(has(recs, "flush"));        // dual flush: rule doesn't apply
        assertTrue(has(recs, "dishwasher"));
        assertFalse(has(recs, "dishes_bowl"));
        assertFalse(has(recs, "laundry"));      // only 2 loads a week
        assertFalse(has(recs, "garden"));
        assertFalse(has(recs, "brushing"));
        assertTrue(has(recs, "leaks"));         // applies to everyone
    }

    @Test public void recommendationsReactToLogs() {
        UserEntity u = new UserEntity("u", "a@b.c", "A");
        u.setShowerDurationMinutes(5);
        List<WaterActivityEntity> logs = new ArrayList<>();
        for (int i = 0; i < 4; i++) logs.add(new WaterActivityEntity("s" + i, "u", "Showering", 45, noon, "ESTIMATED"));
        for (int i = 0; i < 5; i++) logs.add(new WaterActivityEntity("l" + i, "u", "Laundry", 50, noon, "MEASURED"));
        List<AiUsageEntity> ai = new ArrayList<>();
        ai.add(new AiUsageEntity("a", "u", "Midjourney", "Image generation", 4, 10000, noon));
        List<RecommendationEntity> recs = new RecommendationEngine().generate("u", u, logs, ai);
        assertFalse(has(recs, "shower"));        // 5-minute showers already
        assertFalse(has(recs, "shower_lather")); // showers are 180 of 430 L, under half
        assertTrue(has(recs, "laundry"));         // 5 logged loads > 3
        assertEquals(2 * 50.0, get(recs, "laundry").getEstimatedSavingLitres(), 0.01);
        assertTrue(has(recs, "ai_images"));
    }

    @Test public void dayHelpers() {
        assertEquals(0, DayUtils.daysBetween(noon, noon + 3_600_000));
        assertEquals(1, DayUtils.daysBetween(noon - DAY, noon));
        assertEquals(DayUtils.dayKey(noon), DayUtils.dayKey(DayUtils.startOfToday()));
        assertEquals(7, DayUtils.safeInt(" 7 ", 1));
        assertEquals(1, DayUtils.safeInt("abc", 1));
    }
}
