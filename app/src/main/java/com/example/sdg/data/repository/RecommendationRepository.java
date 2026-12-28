package com.example.sdg.data.repository;

import android.content.Context;
import com.example.sdg.data.local.AquaWiseDatabase;
import com.example.sdg.data.local.dao.RecommendationDao;
import com.example.sdg.data.local.entity.RecommendationEntity;
import com.example.sdg.domain.engine.RecommendationEngine;
import com.example.sdg.utils.DayUtils;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class RecommendationRepository {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    private final AquaWiseDatabase db;
    private final RecommendationDao dao;
    private final RecommendationEngine engine = new RecommendationEngine();

    public static class Result {
        public List<RecommendationEntity> active;
        public double savedLitresPerWeek;
        public int completedCount;
    }

    public RecommendationRepository(Context context) {
        db = AquaWiseDatabase.getInstance(context);
        dao = db.recommendationDao();
    }

    /**
     * Re-run the engine against the latest profile and logs, store new tips, refresh the
     * numbers on open tips, and drop open tips whose rule no longer applies.
     */
    public void refresh(String userId, Consumer<Result> callback) {
        EXECUTOR.execute(() -> callback.accept(refreshSync(userId)));
    }

    public Result refreshSync(String userId) {
        long from = DayUtils.addDays(System.currentTimeMillis(), -6);
        long to = DayUtils.addDays(System.currentTimeMillis(), 1);
        List<RecommendationEntity> candidates = engine.generate(userId,
                db.userDao().getUserById(userId),
                db.waterActivityDao().getActivitiesBetween(userId, from, to),
                db.aiUsageDao().getAiUsagesBetween(userId, from, to));

        Set<String> ids = new HashSet<>();
        for (RecommendationEntity c : candidates) {
            ids.add(c.getRecommendationId());
            RecommendationEntity existing = dao.getById(c.getRecommendationId());
            if (existing == null) {
                dao.insertRecommendation(c);
            } else if (!existing.isCompleted() && !existing.isDismissed()) {
                existing.setTitle(c.getTitle());
                existing.setDescription(c.getDescription());
                existing.setProblemIdentified(c.getProblemIdentified());
                existing.setEstimatedSavingLitres(c.getEstimatedSavingLitres());
                existing.setPriority(c.getPriority());
                dao.updateRecommendation(existing);
            }
        }
        for (RecommendationEntity open : dao.getActiveRecommendations(userId)) {
            if (!ids.contains(open.getRecommendationId())) dao.deleteRecommendation(open);
        }

        Result r = new Result();
        r.active = dao.getActiveRecommendations(userId);
        r.savedLitresPerWeek = dao.sumCompletedSavings(userId);
        r.completedCount = dao.countCompleted(userId);
        return r;
    }

    public void markCompleted(RecommendationEntity rec, Runnable onComplete) {
        EXECUTOR.execute(() -> {
            rec.setCompleted(true);
            rec.setTimestamp(System.currentTimeMillis());
            dao.updateRecommendation(rec);
            if (onComplete != null) onComplete.run();
        });
    }

    public void markDismissed(RecommendationEntity rec, Runnable onComplete) {
        EXECUTOR.execute(() -> {
            rec.setDismissed(true);
            dao.updateRecommendation(rec);
            if (onComplete != null) onComplete.run();
        });
    }

}
