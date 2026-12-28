package com.example.sdg.ui.main.gamification;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.sdg.data.repository.GamificationRepository;

public class GamificationViewModel extends AndroidViewModel {
    private final GamificationRepository repository;
    private final MutableLiveData<GamificationRepository.Snapshot> snapshot = new MutableLiveData<>();

    public GamificationViewModel(@NonNull Application application) {
        super(application);
        repository = new GamificationRepository(application);
    }

    /** XP, level, streaks, today's challenges and badges. */
    public LiveData<GamificationRepository.Snapshot> getSnapshot() {
        return snapshot;
    }

    public int xpForNextLevel(int totalXp) {
        return repository.getEngine().getXpRequiredForNextLevel(totalXp);
    }

    public void load(String userId) {
        repository.loadSnapshot(userId, snapshot::postValue);
    }
}
