package com.example.sdg.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "recommendations")
public class RecommendationEntity {

    @PrimaryKey
    @NonNull
    private String recommendationId;
    private String userId;
    private String title;
    private String description;
    private String problemIdentified;
    private String suggestedAction;
    private double estimatedSavingLitres;
    private String difficultyLevel;
    private String timeRequired;
    private String category;
    private String priority;
    private boolean isCompleted;
    private boolean isDismissed;
    private long timestamp;

    public RecommendationEntity(@NonNull String recommendationId, String userId, String title, String description, String category, double estimatedSavingLitres, String difficultyLevel, String priority) {
        this.recommendationId = recommendationId;
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.estimatedSavingLitres = estimatedSavingLitres;
        this.difficultyLevel = difficultyLevel;
        this.priority = priority;
        this.problemIdentified = "High water consumption in " + category;
        this.suggestedAction = "Adopt water-efficient habits";
        this.timeRequired = "5 mins";
        this.isCompleted = false;
        this.isDismissed = false;
        this.timestamp = System.currentTimeMillis();
    }

    @NonNull
    public String getRecommendationId() { return recommendationId; }
    public void setRecommendationId(@NonNull String recommendationId) { this.recommendationId = recommendationId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getProblemIdentified() { return problemIdentified; }
    public void setProblemIdentified(String problemIdentified) { this.problemIdentified = problemIdentified; }

    public String getSuggestedAction() { return suggestedAction; }
    public void setSuggestedAction(String suggestedAction) { this.suggestedAction = suggestedAction; }

    public double getEstimatedSavingLitres() { return estimatedSavingLitres; }
    public void setEstimatedSavingLitres(double estimatedSavingLitres) { this.estimatedSavingLitres = estimatedSavingLitres; }

    public String getDifficultyLevel() { return difficultyLevel; }
    public void setDifficultyLevel(String difficultyLevel) { this.difficultyLevel = difficultyLevel; }

    public String getTimeRequired() { return timeRequired; }
    public void setTimeRequired(String timeRequired) { this.timeRequired = timeRequired; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }

    public boolean isDismissed() { return isDismissed; }
    public void setDismissed(boolean dismissed) { isDismissed = dismissed; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
