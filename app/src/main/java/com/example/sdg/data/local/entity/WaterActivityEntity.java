package com.example.sdg.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "water_activities")
public class WaterActivityEntity {

    @PrimaryKey
    @NonNull
    private String activityId;
    private String userId;
    private String category; // Showering, Bathing, Brushing, Toilet, Dishwashing, Cooking, Drinking, Laundry, Gardening, VehicleWashing, Other
    private double amountLitres;
    private long timestamp;
    private String sourceType; // "MEASURED", "USER_REPORTED", "ESTIMATED"
    private String notes;

    public WaterActivityEntity(@NonNull String activityId, String userId, String category, double amountLitres, long timestamp, String sourceType) {
        this.activityId = activityId;
        this.userId = userId;
        this.category = category;
        this.amountLitres = amountLitres;
        this.timestamp = timestamp;
        this.sourceType = sourceType;
    }

    @NonNull
    public String getActivityId() { return activityId; }
    public void setActivityId(@NonNull String activityId) { this.activityId = activityId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getAmountLitres() { return amountLitres; }
    public void setAmountLitres(double amountLitres) { this.amountLitres = amountLitres; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
