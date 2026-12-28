package com.example.sdg.data.repository;

import android.content.Context;
import androidx.annotation.Nullable;
import com.example.sdg.data.local.AquaWiseDatabase;
import com.example.sdg.data.local.dao.GamificationDao;
import com.example.sdg.data.local.entity.AchievementEntity;
import com.example.sdg.data.local.entity.ChallengeEntity;
import com.example.sdg.data.local.entity.UserAchievementEntity;
import com.example.sdg.data.local.entity.UserChallengeEntity;
import com.example.sdg.data.local.entity.UserGamificationEntity;
import com.example.sdg.data.local.entity.XpTransactionEntity;
import com.example.sdg.domain.engine.GamificationEngine;
import com.example.sdg.domain.model.BadgeStatus;
import com.example.sdg.domain.model.ChallengeProgress;
import com.example.sdg.domain.model.GameEvent;
import com.example.sdg.domain.model.GameResult;
import com.example.sdg.utils.DayUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Applies {@link GamificationEngine} rules to stored data: XP (with daily caps and an XP
 * history), streaks, daily challenges and badge unlocking.
 */
public class GamificationRepository {
    /** One shared thread so two screens can never update XP/streak at the same time. */
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    private final AquaWiseDatabase db;
    private final GamificationDao dao;
    private final GamificationEngine engine;

    /** Everything the Challenges / Home screens need, read in one go. */
    public static class Snapshot {
        public UserGamificationEntity stats;   // currentStreak already adjusted for missed days
        public List<ChallengeProgress> challenges = new ArrayList<>();
        public List<BadgeStatus> badges = new ArrayList<>();
        public int unlockedCount;
    }

    public GamificationRepository(Context context) {
        db = AquaWiseDatabase.getInstance(context);
        dao = db.gamificationDao();
        engine = new GamificationEngine();
    }

    public GamificationEngine getEngine() { return engine; }

    // ------------------------------------------------------------------ reads

    public void loadSnapshot(String userId, Consumer<Snapshot> callback) {
        EXECUTOR.execute(() -> callback.accept(loadSnapshotSync(userId)));
    }

    public Snapshot loadSnapshotSync(String userId) {
        ensureSeeded();
        Snapshot s = new Snapshot();
        UserGamificationEntity ug = getOrCreate(userId);
        int shown = engine.displayStreak(ug.getCurrentStreak(), ug.getLastActiveDate(), System.currentTimeMillis());
        if (shown != ug.getCurrentStreak()) {
            ug.setCurrentStreak(shown);   // a day was missed: the streak is broken
            dao.updateUserGamification(ug);
        }
        s.stats = ug;

        String today = DayUtils.dayKey(System.currentTimeMillis());
        for (ChallengeEntity c : dao.getAllChallenges()) {
            UserChallengeEntity uc = dao.getUserChallenge(progressId(userId, c.getChallengeId(), today));
            int progress = uc == null ? 0 : Math.min(uc.getProgressCount(), c.getTargetCount());
            s.challenges.add(new ChallengeProgress(c, progress, uc != null && uc.isCompleted()));
        }

        Map<String, UserAchievementEntity> unlocked = unlockedMap(userId);
        for (AchievementEntity a : dao.getAllAchievements()) {
            UserAchievementEntity ua = unlocked.get(a.getAchievementId());
            s.badges.add(new BadgeStatus(a, ua != null, ua != null ? ua.getUnlockedAt() : 0));
            if (ua != null) s.unlockedCount++;
        }
        return s;
    }

    // ------------------------------------------------------------------ writes

    /** Apply an event and report what changed on the calling thread's callback (background). */
    public void record(String userId, GameEvent event, @Nullable Consumer<GameResult> callback) {
        EXECUTOR.execute(() -> {
            GameResult r = recordSync(userId, event);
            if (callback != null) callback.accept(r);
        });
    }

    private GameResult recordSync(String userId, GameEvent event) {
        ensureSeeded();
        long now = System.currentTimeMillis();
        GameResult result = new GameResult();
        UserGamificationEntity ug = getOrCreate(userId);
        String levelBefore = engine.calculateLevel(ug.getTotalXp());

        // 1. Streak: any logged action counts the day as active.
        int streak = engine.nextStreak(ug.getCurrentStreak(), ug.getLastActiveDate(), now);
        ug.setCurrentStreak(streak);
        ug.setLongestStreak(Math.max(ug.getLongestStreak(), streak));
        ug.setLastActiveDate(now);

        // 2. XP for the action itself, limited per day.
        String source = engine.xpSource(event);
        int rewardedToday = dao.countRewardedSince(userId, source, DayUtils.startOfToday());
        int xp = engine.xpForEvent(event, rewardedToday);
        if (xp > 0) {
            addXp(ug, userId, xp, source, now);
            result.xpGained += xp;
        } else {
            result.xpCapReached = true;
        }

        // 3. Daily challenges.
        String today = DayUtils.dayKey(now);
        for (ChallengeEntity c : dao.getAllChallenges()) {
            int inc = engine.challengeIncrement(c.getChallengeId(), event);
            if (inc <= 0) continue;
            String id = progressId(userId, c.getChallengeId(), today);
            UserChallengeEntity uc = dao.getUserChallenge(id);
            if (uc == null) uc = new UserChallengeEntity(id, userId, c.getChallengeId(), 0, false);
            if (uc.isCompleted()) continue;
            uc.setProgressCount(uc.getProgressCount() + inc);
            if (uc.getProgressCount() >= c.getTargetCount()) {
                uc.setCompleted(true);
                addXp(ug, userId, c.getRewardXp(), GamificationEngine.SOURCE_CHALLENGE + c.getChallengeId(), now);
                result.xpGained += c.getRewardXp();
                result.completedChallenges.add(c.getTitle() + " (+" + c.getRewardXp() + " XP)");
            }
            dao.insertUserChallenge(uc);
        }

        // 4. Level.
        ug.setCurrentLevel(engine.calculateLevel(ug.getTotalXp()));
        if (!ug.getCurrentLevel().equals(levelBefore)) result.newLevel = ug.getCurrentLevel();
        dao.updateUserGamification(ug);

        // 5. Badges.
        result.unlockedBadges.addAll(checkBadges(userId, ug, now));

        return result;
    }

    private void addXp(UserGamificationEntity ug, String userId, int xp, String source, long now) {
        ug.setTotalXp(ug.getTotalXp() + xp);
        dao.insertXpTransaction(new XpTransactionEntity(UUID.randomUUID().toString(), userId, xp, source, now));
    }

    private List<String> checkBadges(String userId, UserGamificationEntity ug, long now) {
        GamificationEngine.Stats stats = new GamificationEngine.Stats();
        stats.waterLogs = db.waterActivityDao().countForUser(userId);
        stats.aiLogs = db.aiUsageDao().countForUser(userId);
        stats.tipsCompleted = db.recommendationDao().countCompleted(userId);
        stats.longestStreak = ug.getLongestStreak();
        stats.totalXp = ug.getTotalXp();

        List<String> newlyUnlocked = new ArrayList<>();
        Map<String, UserAchievementEntity> unlocked = unlockedMap(userId);
        for (AchievementEntity a : dao.getAllAchievements()) {
            if (unlocked.containsKey(a.getAchievementId())) continue;
            if (engine.isEarned(a.getAchievementId(), stats)) {
                dao.insertUserAchievement(new UserAchievementEntity(
                        userId + "_" + a.getAchievementId(), userId, a.getAchievementId(), true, now));
                newlyUnlocked.add(a.getBadgeName());
            }
        }
        return newlyUnlocked;
    }

    // ------------------------------------------------------------------ helpers

    private UserGamificationEntity getOrCreate(String userId) {
        UserGamificationEntity ug = dao.getUserGamification(userId);
        if (ug == null) {
            ug = new UserGamificationEntity(userId);
            dao.insertUserGamification(ug);
        }
        return ug;
    }

    /** Keep the stored badge / challenge definitions in step with the engine. */
    private void ensureSeeded() {
        if (dao.getAllAchievements().size() != engine.getInitialAchievements().size()) {
            for (AchievementEntity a : engine.getInitialAchievements()) dao.insertAchievement(a);
        }
        if (dao.getAllChallenges().size() != engine.getInitialChallenges().size()) {
            for (ChallengeEntity c : engine.getInitialChallenges()) dao.insertChallenge(c);
        }
    }

    private Map<String, UserAchievementEntity> unlockedMap(String userId) {
        Map<String, UserAchievementEntity> map = new HashMap<>();
        for (UserAchievementEntity ua : dao.getUserAchievements(userId)) {
            if (ua.isUnlocked()) map.put(ua.getAchievementId(), ua);
        }
        return map;
    }

    private static String progressId(String userId, String challengeId, String dayKey) {
        return userId + "_" + challengeId + "_" + dayKey;
    }

}
