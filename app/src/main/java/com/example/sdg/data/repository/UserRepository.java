package com.example.sdg.data.repository;

import android.content.Context;
import com.example.sdg.data.local.AquaWiseDatabase;
import com.example.sdg.data.local.entity.UserEntity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;

public class UserRepository {
    private final AquaWiseDatabase database;

    public UserRepository(Context context) {
        database = AquaWiseDatabase.getInstance(context);
    }

    private FirebaseFirestore getFirestore() {
        try {
            return FirebaseFirestore.getInstance();
        } catch (Exception e) {
            return null;
        }
    }

    public void saveUserOnboarding(UserEntity user, Runnable onSuccess, Runnable onError) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                user.setSyncedWithFirestore(false);
                database.userDao().insertUser(user);

                FirebaseFirestore firestore = getFirestore();
                if (firestore == null) {
                    if (onSuccess != null) onSuccess.run();
                    return;
                }

                Map<String, Object> userData = new HashMap<>();
                userData.put("userId", user.getUserId());
                userData.put("email", user.getEmail());
                userData.put("name", user.getName());
                userData.put("country", user.getCountry());
                userData.put("city", user.getCity());
                userData.put("householdSize", user.getHouseholdSize());
                userData.put("residentialType", user.getResidentialType());
                userData.put("showersDaily", user.getShowersDaily());
                userData.put("showerDurationMinutes", user.getShowerDurationMinutes());
                userData.put("bathPreference", user.isBathPreference());
                userData.put("tapUsageBrushing", user.isTapUsageBrushing());
                userData.put("toiletFlushType", user.getToiletFlushType());
                userData.put("mealsPrepared", user.getMealsPrepared());
                userData.put("dishwashingMethod", user.getDishwashingMethod());
                userData.put("dishwasherUsage", user.isDishwasherUsage());
                userData.put("washingMachineAvailable", user.isWashingMachineAvailable());
                userData.put("laundryLoadsPerWeek", user.getLaundryLoadsPerWeek());
                userData.put("gardening", user.isGardening());
                userData.put("vehicleWashing", user.isVehicleWashing());
                userData.put("aiPlatforms", user.getAiPlatforms());
                userData.put("promptsPerDay", user.getPromptsPerDay());
                userData.put("imageGenUsage", user.isImageGenUsage());
                userData.put("updatedAt", user.getUpdatedAt());

                firestore.collection("users").document(user.getUserId())
                        .set(userData)
                        .addOnSuccessListener(aVoid -> {
                            user.setSyncedWithFirestore(true);
                            Executors.newSingleThreadExecutor().execute(() -> database.userDao().updateUser(user));
                            if (onSuccess != null) onSuccess.run();
                        })
                        .addOnFailureListener(e -> {
                            if (onSuccess != null) onSuccess.run();
                        });
            } catch (Exception e) {
                if (onError != null) onError.run();
            }
        });
    }
}
