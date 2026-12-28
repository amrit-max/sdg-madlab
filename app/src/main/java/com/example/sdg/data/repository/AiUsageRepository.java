package com.example.sdg.data.repository;

import android.content.Context;
import com.example.sdg.data.local.AquaWiseDatabase;
import com.example.sdg.data.local.dao.AiUsageDao;
import com.example.sdg.data.local.entity.AiUsageEntity;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** AI usage logs, stored in the on-phone Room database. */
public class AiUsageRepository {
    private final AiUsageDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public AiUsageRepository(Context context) {
        dao = AquaWiseDatabase.getInstance(context).aiUsageDao();
    }

    public void insertAiUsage(AiUsageEntity usage, Runnable onComplete) {
        executor.execute(() -> {
            dao.insertAiUsage(usage);
            if (onComplete != null) onComplete.run();
        });
    }

    public void deleteAiUsage(AiUsageEntity usage, Runnable onComplete) {
        executor.execute(() -> {
            dao.deleteAiUsage(usage);
            if (onComplete != null) onComplete.run();
        });
    }

    public List<AiUsageEntity> getAiUsagesForUser(String userId) {
        return dao.getAiUsagesForUser(userId);
    }

    public List<AiUsageEntity> getAiUsagesBetween(String userId, long from, long to) {
        return dao.getAiUsagesBetween(userId, from, to);
    }
}
