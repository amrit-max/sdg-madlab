package com.example.sdg.data.repository;

import android.content.Context;
import com.example.sdg.data.local.AquaWiseDatabase;
import com.example.sdg.data.local.dao.WaterActivityDao;
import com.example.sdg.data.local.entity.WaterActivityEntity;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Water logs, stored in the on-phone Room database. */
public class WaterRepository {
    private final WaterActivityDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public WaterRepository(Context context) {
        dao = AquaWiseDatabase.getInstance(context).waterActivityDao();
    }

    public void insertActivity(WaterActivityEntity activity, Runnable onComplete) {
        executor.execute(() -> {
            dao.insertActivity(activity);
            if (onComplete != null) onComplete.run();
        });
    }

    public void deleteActivity(WaterActivityEntity activity, Runnable onComplete) {
        executor.execute(() -> {
            dao.deleteActivity(activity);
            if (onComplete != null) onComplete.run();
        });
    }

    public List<WaterActivityEntity> getActivitiesForUser(String userId) {
        return dao.getActivitiesForUser(userId);
    }

    public List<WaterActivityEntity> getActivitiesBetween(String userId, long from, long to) {
        return dao.getActivitiesBetween(userId, from, to);
    }
}
