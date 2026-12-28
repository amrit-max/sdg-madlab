package com.example.sdg.data.repository;

import android.content.Context;
import com.example.sdg.data.local.AquaWiseDatabase;
import com.example.sdg.data.local.entity.UserEntity;
import java.util.concurrent.Executors;

/** The onboarding profile, stored on the phone. */
public class UserRepository {
    private final AquaWiseDatabase database;

    public UserRepository(Context context) {
        database = AquaWiseDatabase.getInstance(context);
    }

    public void saveUserOnboarding(UserEntity user, Runnable onSuccess, Runnable onError) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                user.setUpdatedAt(System.currentTimeMillis());
                database.userDao().insertUser(user);
                if (onSuccess != null) onSuccess.run();
            } catch (Exception e) {
                if (onError != null) onError.run();
            }
        });
    }
}
