package com.example.sdg.ui.main.insights;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.sdg.data.local.entity.AiUsageEntity;
import com.example.sdg.data.repository.AiUsageRepository;
import com.example.sdg.data.repository.GamificationRepository;
import com.example.sdg.domain.engine.AiFootprintCalculator;
import com.example.sdg.domain.model.GameEvent;
import com.example.sdg.utils.DayUtils;
import com.example.sdg.utils.UiFeedback;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AiFootprintViewModel extends AndroidViewModel {
    private final AiUsageRepository repository;
    private final GamificationRepository gamification;
    private final AiFootprintCalculator calculator;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final MutableLiveData<List<AiUsageEntity>> aiUsagesLiveData = new MutableLiveData<>();
    private final MutableLiveData<Double> totalAiWaterLitres = new MutableLiveData<>(0.0);

    public AiFootprintViewModel(@NonNull Application application) {
        super(application);
        repository = new AiUsageRepository(application);
        gamification = new GamificationRepository(application);
        calculator = new AiFootprintCalculator();
    }

    public LiveData<List<AiUsageEntity>> getAiUsagesLiveData() {
        return aiUsagesLiveData;
    }

    /** Litres of AI cooling water logged today. */
    public LiveData<Double> getTotalAiWaterLitres() {
        return totalAiWaterLitres;
    }

    public AiFootprintCalculator getCalculator() {
        return calculator;
    }

    public void loadAiUsages(String userId) {
        executor.execute(() -> {
            aiUsagesLiveData.postValue(repository.getAiUsagesForUser(userId));
            long start = DayUtils.startOfToday();
            double sumMl = 0.0;
            for (AiUsageEntity e : repository.getAiUsagesBetween(userId, start, DayUtils.addDays(start, 1))) {
                sumMl += e.getEstimatedWaterMl();
            }
            totalAiWaterLitres.postValue(sumMl / 1000.0);
        });
    }

    public void addAiUsage(AiUsageEntity usage, String userId) {
        repository.insertAiUsage(usage, () -> {
            loadAiUsages(userId);
            String added = String.format(Locale.getDefault(), "Added %.2f L", usage.getEstimatedWaterMl() / 1000.0);
            gamification.record(userId, GameEvent.ai(), result -> UiFeedback.show(getApplication(), added, result));
        });
    }

    public void deleteAiUsage(AiUsageEntity usage, String userId) {
        repository.deleteAiUsage(usage, () -> loadAiUsages(userId));
    }
}
