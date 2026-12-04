package com.example.sdg.data.repository;

import android.content.Context;
import com.example.sdg.data.local.AquaWiseDatabase;
import com.example.sdg.data.local.dao.RecommendationDao;
import com.example.sdg.data.local.entity.RecommendationEntity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RecommendationRepository {
    private final RecommendationDao dao;
    private final ExecutorService executor;

    public RecommendationRepository(Context context) {
        AquaWiseDatabase db = AquaWiseDatabase.getInstance(context);
        dao = db.recommendationDao();
        executor = Executors.newSingleThreadExecutor();
    }

    private FirebaseFirestore getFirestore() {
        try {
            return FirebaseFirestore.getInstance();
        } catch (Exception e) {
            return null;
        }
    }

    public void insertRecommendation(RecommendationEntity rec, Runnable onComplete) {
        executor.execute(() -> {
            dao.insertRecommendation(rec);
            FirebaseFirestore firestore = getFirestore();
            if (firestore != null) {
                Map<String, Object> data = new HashMap<>();
                data.put("recommendationId", rec.getRecommendationId());
                data.put("userId", rec.getUserId());
                data.put("title", rec.getTitle());
                data.put("description", rec.getDescription());
                data.put("category", rec.getCategory());
                data.put("estimatedSavingLitres", rec.getEstimatedSavingLitres());
                data.put("isCompleted", rec.isCompleted());
                data.put("isDismissed", rec.isDismissed());

                firestore.collection("users").document(rec.getUserId())
                        .collection("recommendations").document(rec.getRecommendationId())
                        .set(data);
            }

            if (onComplete != null) onComplete.run();
        });
    }

    public void updateRecommendation(RecommendationEntity rec, Runnable onComplete) {
        executor.execute(() -> {
            dao.updateRecommendation(rec);
            FirebaseFirestore firestore = getFirestore();
            if (firestore != null) {
                firestore.collection("users").document(rec.getUserId())
                        .collection("recommendations").document(rec.getRecommendationId())
                        .update("isCompleted", rec.isCompleted(), "isDismissed", rec.isDismissed());
            }

            if (onComplete != null) onComplete.run();
        });
    }

    public List<RecommendationEntity> getActiveRecommendations(String userId) {
        return dao.getActiveRecommendations(userId);
    }
}
