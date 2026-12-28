package com.example.sdg.ui.onboarding;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import com.example.sdg.data.local.entity.UserEntity;
import com.example.sdg.data.repository.UserRepository;

public class OnboardingViewModel extends AndroidViewModel {
    private final UserRepository userRepository;
    private final UserEntity currentUser;

    public OnboardingViewModel(@NonNull Application application) {
        super(application);
        userRepository = new UserRepository(application);
        currentUser = new UserEntity(com.example.sdg.utils.Session.USER_ID,
                "", "");
    }

    public UserEntity getCurrentUser() {
        return currentUser;
    }

    public void saveOnboardingData(Runnable onSuccess, Runnable onError) {
        userRepository.saveUserOnboarding(currentUser, onSuccess, onError);
    }
}
