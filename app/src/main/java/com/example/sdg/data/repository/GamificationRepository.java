package com.example.sdg.data.repository;

import android.content.Context;
import com.example.sdg.data.local.AquaWiseDatabase;
import com.example.sdg.data.local.dao.GamificationDao;
import com.example.sdg.data.local.entity.AchievementEntity;
import com.example.sdg.data.local.entity.ChallengeEntity;
import com.example.sdg.data.local.entity.UserGamificationEntity;
import com.example.sdg.domain.engine.GamificationEngine;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GamificationRepository {
    private final GamificationDao dao;
    private final GamificationEngine engine;
    private final ExecutorService executor;

    public GamificationRepository(Context context) {
        AquaWiseDatabase db = AquaWiseDatabase.getInstance(context);
        dao = db.gamificationDao();
        engine = new GamificationEngine();
        executor = Executors.newSingleThreadExecutor();
    }

    private FirebaseFirestore getFirestore() {
        try {
            return FirebaseFirestore.getInstance();
        } catch (Exception e) {
            return null;
        }
    }

    public UserGamificationEntity getUserGamification(String userId) {
        UserGamificationEntity ug = dao.getUserGamification(userId);
        if (ug == null) {
            ug = new UserGamificationEntity(userId);
            dao.insertUserGamification(ug);
        }
        return ug;
    }

    public List<AchievementEntity> getAllAchievements() {
        List<AchievementEntity> list = dao.getAllAchievements();
        if (list.isEmpty()) {
            for (AchievementEntity ach : engine.getInitialAchievements()) {
                dao.insertAchievement(ach);
            }
            list = dao.getAllAchievements();
        }
        return list;
    }

    public List<ChallengeEntity> getAllChallenges() {
        List<ChallengeEntity> list = dao.getAllChallenges();
        if (list.isEmpty()) {
            for (ChallengeEntity chal : engine.getInitialChallenges()) {
                dao.insertChallenge(chal);
            }
            list = dao.getAllChallenges();
        }
        return list;
    }

    public void addXp(String userId, int xpToAdd, Runnable onComplete) {
        executor.execute(() -> {
            UserGamificationEntity ug = getUserGamification(userId);
            int newXp = ug.getTotalXp() + xpToAdd;
            ug.setTotalXp(newXp);
            ug.setCurrentLevel(engine.calculateLevel(newXp));
            dao.updateUserGamification(ug);

            FirebaseFirestore firestore = getFirestore();
            if (firestore != null) {
                firestore.collection("users").document(userId)
                        .collection("gamification").document("stats")
                        .set(ug);
            }

            if (onComplete != null) onComplete.run();
        });
    }
}
