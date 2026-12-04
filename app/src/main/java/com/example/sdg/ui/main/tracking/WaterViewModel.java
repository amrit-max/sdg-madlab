package com.example.sdg.ui.main.tracking;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.sdg.data.local.entity.WaterActivityEntity;
import com.example.sdg.data.repository.WaterRepository;
import com.example.sdg.domain.engine.WaterCalculationService;
import java.util.List;
import java.util.concurrent.Executors;

public class WaterViewModel extends AndroidViewModel {
    private final WaterRepository repository;
    private final WaterCalculationService calculationService;
    private final MutableLiveData<List<WaterActivityEntity>> activitiesLiveData = new MutableLiveData<>();
    private final MutableLiveData<Double> totalDailyConsumption = new MutableLiveData<>(0.0);

    public WaterViewModel(@NonNull Application application) {
        super(application);
        repository = new WaterRepository(application);
        calculationService = new WaterCalculationService();
    }

    public LiveData<List<WaterActivityEntity>> getActivitiesLiveData() {
        return activitiesLiveData;
    }

    public LiveData<Double> getTotalDailyConsumption() {
        return totalDailyConsumption;
    }

    public WaterCalculationService getCalculationService() {
        return calculationService;
    }

    public void loadActivities(String userId) {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<WaterActivityEntity> list = repository.getActivitiesForUser(userId);
            activitiesLiveData.postValue(list);

            double sum = 0.0;
            for (WaterActivityEntity entity : list) {
                sum += entity.getAmountLitres();
            }
            totalDailyConsumption.postValue(sum);
        });
    }

    public void addActivity(WaterActivityEntity activity, String userId) {
        repository.insertActivity(activity, () -> loadActivities(userId));
    }

    public void deleteActivity(WaterActivityEntity activity, String userId) {
        repository.deleteActivity(activity, () -> loadActivities(userId));
    }
}
