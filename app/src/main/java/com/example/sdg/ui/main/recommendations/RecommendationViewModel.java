package com.example.sdg.ui.main.recommendations;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.sdg.data.local.entity.RecommendationEntity;
import com.example.sdg.data.repository.GamificationRepository;
import com.example.sdg.data.repository.RecommendationRepository;
import com.example.sdg.domain.model.GameEvent;
import com.example.sdg.utils.UiFeedback;
import java.util.List;

public class RecommendationViewModel extends AndroidViewModel {
    private final RecommendationRepository repository;
    private final GamificationRepository gamification;
    private final MutableLiveData<List<RecommendationEntity>> recommendationsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Double> totalEstimatedSavings = new MutableLiveData<>(0.0);
    private final MutableLiveData<Integer> completedCount = new MutableLiveData<>(0);

    public RecommendationViewModel(@NonNull Application application) {
        super(application);
        repository = new RecommendationRepository(application);
        gamification = new GamificationRepository(application);
    }

    public LiveData<List<RecommendationEntity>> getRecommendationsLiveData() {
        return recommendationsLiveData;
    }

    /** Litres per week saved by the tips the user has completed. */
    public LiveData<Double> getTotalEstimatedSavings() {
        return totalEstimatedSavings;
    }

    public LiveData<Integer> getCompletedCount() {
        return completedCount;
    }

    public void loadRecommendations(String userId) {
        repository.refresh(userId, r -> {
            recommendationsLiveData.postValue(r.active);
            totalEstimatedSavings.postValue(r.savedLitresPerWeek);
            completedCount.postValue(r.completedCount);
        });
    }

    public void completeRecommendation(RecommendationEntity recommendation, String userId) {
        repository.markCompleted(recommendation, () -> {
            loadRecommendations(userId);
            gamification.record(userId, GameEvent.tipCompleted(), result ->
                    UiFeedback.show(getApplication(), "Nice — tip completed", result));
        });
    }

    public void dismissRecommendation(RecommendationEntity recommendation, String userId) {
        repository.markDismissed(recommendation, () -> loadRecommendations(userId));
    }
}
