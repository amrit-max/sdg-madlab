package com.example.sdg.domain.engine;

public class AiFootprintCalculator {

    public static final double WATER_ML_PER_TEXT_PROMPT = 15.0;
    public static final double WATER_ML_PER_CODING_PROMPT = 18.0;
    public static final double WATER_ML_PER_IMAGE_GEN = 2500.0;
    public static final double WATER_ML_PER_VIDEO_GEN = 4000.0;
    public static final double WATER_ML_PER_VOICE_GEN = 500.0;
    public static final double WATER_ML_PER_OTHER = 10.0;

    public double calculateWaterFootprintMl(String taskType, int promptCount) {
        double mlPerPrompt;
        if (taskType == null) taskType = "Text generation";
        switch (taskType) {
            case "Coding assistance":
                mlPerPrompt = WATER_ML_PER_CODING_PROMPT;
                break;
            case "Image generation":
                mlPerPrompt = WATER_ML_PER_IMAGE_GEN;
                break;
            case "Video generation":
                mlPerPrompt = WATER_ML_PER_VIDEO_GEN;
                break;
            case "Voice generation":
                mlPerPrompt = WATER_ML_PER_VOICE_GEN;
                break;
            case "Text generation":
            default:
                mlPerPrompt = WATER_ML_PER_TEXT_PROMPT;
                break;
        }
        return mlPerPrompt * promptCount;
    }
}
