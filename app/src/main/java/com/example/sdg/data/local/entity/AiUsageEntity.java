package com.example.sdg.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "ai_usages")
public class AiUsageEntity {

    @PrimaryKey
    @NonNull
    private String usageId;
    private String userId;
    private String platform;
    private String modelName;
    private String taskType;
    private int promptCount;
    private int estimatedInputTokens;
    private int estimatedOutputTokens;
    private double estimatedWaterMl;
    private long timestamp;
    private String confidenceLevel;

    public AiUsageEntity(@NonNull String usageId, String userId, String platform, String taskType, int promptCount, double estimatedWaterMl, long timestamp) {
        this.usageId = usageId;
        this.userId = userId;
        this.platform = platform;
        this.taskType = taskType;
        this.promptCount = promptCount;
        this.estimatedWaterMl = estimatedWaterMl;
        this.timestamp = timestamp;
        this.confidenceLevel = "Medium";
    }

    @NonNull
    public String getUsageId() { return usageId; }
    public void setUsageId(@NonNull String usageId) { this.usageId = usageId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }

    public String getTaskType() { return taskType; }
    public void setTaskType(String taskType) { this.taskType = taskType; }

    public int getPromptCount() { return promptCount; }
    public void setPromptCount(int promptCount) { this.promptCount = promptCount; }

    public int getEstimatedInputTokens() { return estimatedInputTokens; }
    public void setEstimatedInputTokens(int estimatedInputTokens) { this.estimatedInputTokens = estimatedInputTokens; }

    public int getEstimatedOutputTokens() { return estimatedOutputTokens; }
    public void setEstimatedOutputTokens(int estimatedOutputTokens) { this.estimatedOutputTokens = estimatedOutputTokens; }

    public double getEstimatedWaterMl() { return estimatedWaterMl; }
    public void setEstimatedWaterMl(double estimatedWaterMl) { this.estimatedWaterMl = estimatedWaterMl; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getConfidenceLevel() { return confidenceLevel; }
    public void setConfidenceLevel(String confidenceLevel) { this.confidenceLevel = confidenceLevel; }
}
