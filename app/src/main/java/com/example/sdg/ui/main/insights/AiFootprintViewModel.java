package com.example.sdg.ui.main.insights;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.sdg.data.local.entity.AiUsageEntity;
import com.example.sdg.data.repository.AiUsageRepository;
import com.example.sdg.domain.engine.AiFootprintCalculator;
import java.util.List;
import java.util.concurrent.Executors;

public class AiFootprintViewModel extends AndroidViewModel {
    private final AiUsageRepository repository;
    private final AiFootprintCalculator calculator;
    private final MutableLiveData<List<AiUsageEntity>> aiUsagesLiveData = new MutableLiveData<>();
    private final MutableLiveData<Double> totalAiWaterLitres = new MutableLiveData<>(0.0);

    public AiFootprintViewModel(@NonNull Application application) {
        super(application);
        repository = new AiUsageRepository(application);
        calculator = new AiFootprintCalculator();
    }

    public LiveData<List<AiUsageEntity>> getAiUsagesLiveData() {
        return aiUsagesLiveData;
    }

    public LiveData<Double> getTotalAiWaterLitres() {
        return totalAiWaterLitres;
    }

    public AiFootprintCalculator getCalculator() {
        return calculator;
    }

    public void loadAiUsages(String userId) {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<AiUsageEntity> list = repository.getAiUsagesForUser(userId);
            aiUsagesLiveData.postValue(list);

            double sumMl = 0.0;
            for (AiUsageEntity entity : list) {
                sumMl += entity.getEstimatedWaterMl();
            }
            totalAiWaterLitres.postValue(sumMl / 1000.0);
        });
    }

    public void addAiUsage(AiUsageEntity usage, String userId) {
        repository.insertAiUsage(usage, () -> loadAiUsages(userId));
    }

    public void deleteAiUsage(AiUsageEntity usage, String userId) {
        repository.deleteAiUsage(usage, () -> loadAiUsages(userId));
    }
}
