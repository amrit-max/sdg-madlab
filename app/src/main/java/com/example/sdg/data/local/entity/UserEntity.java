package com.example.sdg.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class UserEntity {

    @PrimaryKey
    @NonNull
    private String userId;
    private String email;
    private String name;
    private String country;
    private String city;
    private int householdSize;
    private String residentialType;

    // Bathroom
    private int showersDaily;
    private int showerDurationMinutes;
    private boolean bathPreference;
    private boolean tapUsageBrushing;
    private String toiletFlushType;

    // Kitchen
    private int mealsPrepared;
    private String dishwashingMethod;
    private boolean dishwasherUsage;

    // Laundry
    private boolean washingMachineAvailable;
    private int laundryLoadsPerWeek;

    // Other
    private boolean gardening;
    private boolean vehicleWashing;

    // AI Usage
    private String aiPlatforms;
    private int promptsPerDay;
    private boolean imageGenUsage;

    private long updatedAt;
    private boolean syncedWithFirestore;

    public UserEntity(@NonNull String userId, String email, String name) {
        this.userId = userId;
        this.email = email;
        this.name = name;
        this.updatedAt = System.currentTimeMillis();
        this.syncedWithFirestore = false;
    }

    @NonNull
    public String getUserId() { return userId; }
    public void setUserId(@NonNull String userId) { this.userId = userId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public int getHouseholdSize() { return householdSize; }
    public void setHouseholdSize(int householdSize) { this.householdSize = householdSize; }

    public String getResidentialType() { return residentialType; }
    public void setResidentialType(String residentialType) { this.residentialType = residentialType; }

    public int getShowersDaily() { return showersDaily; }
    public void setShowersDaily(int showersDaily) { this.showersDaily = showersDaily; }

    public int getShowerDurationMinutes() { return showerDurationMinutes; }
    public void setShowerDurationMinutes(int showerDurationMinutes) { this.showerDurationMinutes = showerDurationMinutes; }

    public boolean isBathPreference() { return bathPreference; }
    public void setBathPreference(boolean bathPreference) { this.bathPreference = bathPreference; }

    public boolean isTapUsageBrushing() { return tapUsageBrushing; }
    public void setTapUsageBrushing(boolean tapUsageBrushing) { this.tapUsageBrushing = tapUsageBrushing; }

    public String getToiletFlushType() { return toiletFlushType; }
    public void setToiletFlushType(String toiletFlushType) { this.toiletFlushType = toiletFlushType; }

    public int getMealsPrepared() { return mealsPrepared; }
    public void setMealsPrepared(int mealsPrepared) { this.mealsPrepared = mealsPrepared; }

    public String getDishwashingMethod() { return dishwashingMethod; }
    public void setDishwashingMethod(String dishwashingMethod) { this.dishwashingMethod = dishwashingMethod; }

    public boolean isDishwasherUsage() { return dishwasherUsage; }
    public void setDishwasherUsage(boolean dishwasherUsage) { this.dishwasherUsage = dishwasherUsage; }

    public boolean isWashingMachineAvailable() { return washingMachineAvailable; }
    public void setWashingMachineAvailable(boolean washingMachineAvailable) { this.washingMachineAvailable = washingMachineAvailable; }

    public int getLaundryLoadsPerWeek() { return laundryLoadsPerWeek; }
    public void setLaundryLoadsPerWeek(int laundryLoadsPerWeek) { this.laundryLoadsPerWeek = laundryLoadsPerWeek; }

    public boolean isGardening() { return gardening; }
    public void setGardening(boolean gardening) { this.gardening = gardening; }

    public boolean isVehicleWashing() { return vehicleWashing; }
    public void setVehicleWashing(boolean vehicleWashing) { this.vehicleWashing = vehicleWashing; }

    public String getAiPlatforms() { return aiPlatforms; }
    public void setAiPlatforms(String aiPlatforms) { this.aiPlatforms = aiPlatforms; }

    public int getPromptsPerDay() { return promptsPerDay; }
    public void setPromptsPerDay(int promptsPerDay) { this.promptsPerDay = promptsPerDay; }

    public boolean isImageGenUsage() { return imageGenUsage; }
    public void setImageGenUsage(boolean imageGenUsage) { this.imageGenUsage = imageGenUsage; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    public boolean isSyncedWithFirestore() { return syncedWithFirestore; }
    public void setSyncedWithFirestore(boolean syncedWithFirestore) { this.syncedWithFirestore = syncedWithFirestore; }
}
