package com.example.sdg.ui.main.recommendations;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.sdg.data.local.entity.RecommendationEntity;
import com.example.sdg.data.repository.RecommendationRepository;
import com.example.sdg.domain.engine.RecommendationEngine;
import java.util.List;
import java.util.concurrent.Executors;

public class RecommendationViewModel extends AndroidViewModel {
    private final RecommendationRepository repository;
    private final RecommendationEngine engine;
    private final MutableLiveData<List<RecommendationEntity>> recommendationsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Double> totalEstimatedSavings = new MutableLiveData<>(0.0);

    public RecommendationViewModel(@NonNull Application application) {
        super(application);
        repository = new RecommendationRepository(application);
        engine = new RecommendationEngine();
    }

    public LiveData<List<RecommendationEntity>> getRecommendationsLiveData() {
        return recommendationsLiveData;
    }

    public LiveData<Double> getTotalEstimatedSavings() {
        return totalEstimatedSavings;
    }

    public void loadRecommendations(String userId) {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<RecommendationEntity> list = repository.getActiveRecommendations(userId);
            if (list.isEmpty()) {
                List<RecommendationEntity> initial = engine.generateInitialRecommendations(userId);
                for (RecommendationEntity rec : initial) {
                    repository.insertRecommendation(rec, null);
                }
                list = repository.getActiveRecommendations(userId);
            }
            recommendationsLiveData.postValue(list);

            double savings = 0.0;
            for (RecommendationEntity rec : list) {
                if (rec.isCompleted()) {
                    savings += rec.getEstimatedSavingLitres();
                }
            }
            totalEstimatedSavings.postValue(savings);
        });
    }

    public void completeRecommendation(RecommendationEntity recommendation, String userId) {
        recommendation.setCompleted(true);
        repository.updateRecommendation(recommendation, () -> loadRecommendations(userId));
    }

    public void dismissRecommendation(RecommendationEntity recommendation, String userId) {
        recommendation.setDismissed(true);
        repository.updateRecommendation(recommendation, () -> loadRecommendations(userId));
    }
}
