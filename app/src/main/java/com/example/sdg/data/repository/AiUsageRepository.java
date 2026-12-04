package com.example.sdg.data.repository;

import android.content.Context;
import com.example.sdg.data.local.AquaWiseDatabase;
import com.example.sdg.data.local.dao.AiUsageDao;
import com.example.sdg.data.local.entity.AiUsageEntity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AiUsageRepository {
    private final AiUsageDao dao;
    private final ExecutorService executor;

    public AiUsageRepository(Context context) {
        AquaWiseDatabase db = AquaWiseDatabase.getInstance(context);
        dao = db.aiUsageDao();
        executor = Executors.newSingleThreadExecutor();
    }

    private FirebaseFirestore getFirestore() {
        try {
            return FirebaseFirestore.getInstance();
        } catch (Exception e) {
            return null;
        }
    }

    public void insertAiUsage(AiUsageEntity usage, Runnable onComplete) {
        executor.execute(() -> {
            dao.insertAiUsage(usage);
            FirebaseFirestore firestore = getFirestore();
            if (firestore != null) {
                Map<String, Object> data = new HashMap<>();
                data.put("usageId", usage.getUsageId());
                data.put("userId", usage.getUserId());
                data.put("platform", usage.getPlatform());
                data.put("modelName", usage.getModelName());
                data.put("taskType", usage.getTaskType());
                data.put("promptCount", usage.getPromptCount());
                data.put("estimatedWaterMl", usage.getEstimatedWaterMl());
                data.put("timestamp", usage.getTimestamp());
                data.put("confidenceLevel", usage.getConfidenceLevel());

                firestore.collection("users").document(usage.getUserId())
                        .collection("aiUsages").document(usage.getUsageId())
                        .set(data);
            }

            if (onComplete != null) onComplete.run();
        });
    }

    public void deleteAiUsage(AiUsageEntity usage, Runnable onComplete) {
        executor.execute(() -> {
            dao.deleteAiUsage(usage);
            FirebaseFirestore firestore = getFirestore();
            if (firestore != null) {
                firestore.collection("users").document(usage.getUserId())
                        .collection("aiUsages").document(usage.getUsageId())
                        .delete();
            }
            if (onComplete != null) onComplete.run();
        });
    }

    public List<AiUsageEntity> getAiUsagesForUser(String userId) {
        return dao.getAiUsagesForUser(userId);
    }
}
