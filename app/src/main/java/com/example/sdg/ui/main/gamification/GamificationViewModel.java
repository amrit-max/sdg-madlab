package com.example.sdg.ui.main.gamification;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.sdg.data.local.entity.AchievementEntity;
import com.example.sdg.data.local.entity.ChallengeEntity;
import com.example.sdg.data.local.entity.UserGamificationEntity;
import com.example.sdg.data.repository.GamificationRepository;
import java.util.List;
import java.util.concurrent.Executors;

public class GamificationViewModel extends AndroidViewModel {
    private final GamificationRepository repository;
    private final MutableLiveData<UserGamificationEntity> gamificationLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<AchievementEntity>> achievementsLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<ChallengeEntity>> challengesLiveData = new MutableLiveData<>();

    public GamificationViewModel(@NonNull Application application) {
        super(application);
        repository = new GamificationRepository(application);
    }

    public LiveData<UserGamificationEntity> getGamificationLiveData() {
        return gamificationLiveData;
    }

    public LiveData<List<AchievementEntity>> getAchievementsLiveData() {
        return achievementsLiveData;
    }

    public LiveData<List<ChallengeEntity>> getChallengesLiveData() {
        return challengesLiveData;
    }

    public void loadGamificationData(String userId) {
        Executors.newSingleThreadExecutor().execute(() -> {
            UserGamificationEntity ug = repository.getUserGamification(userId);
            List<AchievementEntity> achievements = repository.getAllAchievements();
            List<ChallengeEntity> challenges = repository.getAllChallenges();

            gamificationLiveData.postValue(ug);
            achievementsLiveData.postValue(achievements);
            challengesLiveData.postValue(challenges);
        });
    }

    public void rewardXp(String userId, int xp, Runnable onComplete) {
        repository.addXp(userId, xp, () -> loadGamificationData(userId));
        if (onComplete != null) onComplete.run();
    }
}
