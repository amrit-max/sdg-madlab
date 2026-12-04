package com.example.sdg.data.repository;

import android.content.Context;
import com.example.sdg.data.local.AquaWiseDatabase;
import com.example.sdg.data.local.dao.WaterActivityDao;
import com.example.sdg.data.local.entity.WaterActivityEntity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WaterRepository {
    private final WaterActivityDao dao;
    private final ExecutorService executor;

    public WaterRepository(Context context) {
        AquaWiseDatabase db = AquaWiseDatabase.getInstance(context);
        dao = db.waterActivityDao();
        executor = Executors.newSingleThreadExecutor();
    }

    private FirebaseFirestore getFirestore() {
        try {
            return FirebaseFirestore.getInstance();
        } catch (Exception e) {
            return null;
        }
    }

    public void insertActivity(WaterActivityEntity activity, Runnable onComplete) {
        executor.execute(() -> {
            dao.insertActivity(activity);
            FirebaseFirestore firestore = getFirestore();
            if (firestore != null) {
                Map<String, Object> data = new HashMap<>();
                data.put("activityId", activity.getActivityId());
                data.put("userId", activity.getUserId());
                data.put("category", activity.getCategory());
                data.put("amountLitres", activity.getAmountLitres());
                data.put("timestamp", activity.getTimestamp());
                data.put("sourceType", activity.getSourceType());
                data.put("notes", activity.getNotes());

                firestore.collection("users").document(activity.getUserId())
                        .collection("waterLogs").document(activity.getActivityId())
                        .set(data);
            }

            if (onComplete != null) onComplete.run();
        });
    }

    public void deleteActivity(WaterActivityEntity activity, Runnable onComplete) {
        executor.execute(() -> {
            dao.deleteActivity(activity);
            FirebaseFirestore firestore = getFirestore();
            if (firestore != null) {
                firestore.collection("users").document(activity.getUserId())
                        .collection("waterLogs").document(activity.getActivityId())
                        .delete();
            }
            if (onComplete != null) onComplete.run();
        });
    }

    public List<WaterActivityEntity> getActivitiesForUser(String userId) {
        return dao.getActivitiesForUser(userId);
    }
}
