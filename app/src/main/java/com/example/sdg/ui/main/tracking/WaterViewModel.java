package com.example.sdg.ui.main.tracking;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.sdg.data.local.entity.WaterActivityEntity;
import com.example.sdg.data.repository.GamificationRepository;
import com.example.sdg.data.repository.WaterRepository;
import com.example.sdg.domain.engine.WaterCalculationService;
import com.example.sdg.domain.model.GameEvent;
import com.example.sdg.utils.DayUtils;
import com.example.sdg.utils.UiFeedback;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WaterViewModel extends AndroidViewModel {
    private final WaterRepository repository;
    private final GamificationRepository gamification;
    private final WaterCalculationService calculationService;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final MutableLiveData<List<WaterActivityEntity>> activitiesLiveData = new MutableLiveData<>();
    private final MutableLiveData<Double> totalDailyConsumption = new MutableLiveData<>(0.0);

    public WaterViewModel(@NonNull Application application) {
        super(application);
        repository = new WaterRepository(application);
        gamification = new GamificationRepository(application);
        calculationService = new WaterCalculationService();
    }

    public LiveData<List<WaterActivityEntity>> getActivitiesLiveData() {
        return activitiesLiveData;
    }

    /** Litres logged today (since local midnight). */
    public LiveData<Double> getTotalDailyConsumption() {
        return totalDailyConsumption;
    }

    public WaterCalculationService getCalculationService() {
        return calculationService;
    }

    public void loadActivities(String userId) {
        executor.execute(() -> {
            activitiesLiveData.postValue(repository.getActivitiesForUser(userId));
            long start = DayUtils.startOfToday();
            double sum = 0.0;
            for (WaterActivityEntity e : repository.getActivitiesBetween(userId, start, DayUtils.addDays(start, 1))) {
                sum += e.getAmountLitres();
            }
            totalDailyConsumption.postValue(sum);
        });
    }

    /** Save a log, then let the gamification engine react (XP, streak, challenges, badges). */
    public void addActivity(WaterActivityEntity activity, GameEvent event, String userId) {
        repository.insertActivity(activity, () -> {
            loadActivities(userId);
            gamification.record(userId, event, result ->
                    UiFeedback.show(getApplication(), "Logged " + formatLitres(activity.getAmountLitres()), result));
        });
    }

    public void deleteActivity(WaterActivityEntity activity, String userId) {
        repository.deleteActivity(activity, () -> loadActivities(userId));
    }

    public static String formatLitres(double litres) {
        return litres < 1 ? String.format(java.util.Locale.getDefault(), "%.0f ml", litres * 1000)
                : String.format(java.util.Locale.getDefault(), "%.0f L", litres);
    }
}
