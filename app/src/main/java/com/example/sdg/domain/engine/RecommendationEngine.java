package com.example.sdg.domain.engine;

import androidx.annotation.Nullable;
import com.example.sdg.data.local.entity.AiUsageEntity;
import com.example.sdg.data.local.entity.RecommendationEntity;
import com.example.sdg.data.local.entity.UserEntity;
import com.example.sdg.data.local.entity.WaterActivityEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Rule-based recommendation engine. Each rule looks at the onboarding answers and/or the last
 * 7 days of logs, and only fires when it applies to this user. Savings are estimated in
 * litres per week from the same constants the calculators use.
 *
 * Recommendation ids are stable ("<user>_rec_shower" ...) so a tip the user completed or
 * dismissed is never suggested again.
 */
public class RecommendationEngine {

    private static final double TAP_LITRES_PER_MIN = 6.0;
    private static final double BRUSH_MINUTES = 2.0;
    private static final double CISTERN_BOTTLE_LITRES = 1.0;
    private static final int FLUSHES_PER_PERSON_PER_DAY = 5;
    private static final double HAND_WASH_SAVING_PER_DAY = 20.0;
    private static final double HOSE_VS_BUCKET_PER_WASH = 120.0;
    private static final double GARDEN_EVAPORATION_SAVING_WEEK = 60.0;
    private static final double DRIP_LITRES_PER_DAY = 15.0;
    private static final int FULL_LOADS_PER_WEEK = 3;
    private static final double PROMPT_BATCHING_REDUCTION = 0.3;
    private static final int IMAGES_SKIPPED_PER_WEEK = 5;

    public List<RecommendationEntity> generate(String userId,
                                               @Nullable UserEntity user,
                                               List<WaterActivityEntity> last7Days,
                                               List<AiUsageEntity> aiLast7Days) {
        List<RecommendationEntity> out = new ArrayList<>();
        int household = user != null && user.getHouseholdSize() > 0 ? user.getHouseholdSize() : 1;

        // What the logs say about the last 7 days
        int showerLogs = 0, laundryLogs = 0, imageGens = 0, aiPrompts = 0;
        double showerLitres = 0, homeLitres = 0;
        for (WaterActivityEntity w : last7Days) {
            homeLitres += w.getAmountLitres();
            if ("Showering".equals(w.getCategory())) { showerLogs++; showerLitres += w.getAmountLitres(); }
            if ("Laundry".equals(w.getCategory())) laundryLogs++;
        }
        for (AiUsageEntity a : aiLast7Days) {
            String t = a.getTaskType() == null ? "" : a.getTaskType();
            if (t.contains("Image") || t.contains("Video")) imageGens += a.getPromptCount();
            else aiPrompts += a.getPromptCount();
        }

        // 1. Long showers (onboarding answer)
        if (user != null && user.getShowerDurationMinutes() > 5) {
            int d = user.getShowerDurationMinutes();
            int n = Math.max(1, user.getShowersDaily());
            double week = (d - 5) * WaterCalculationService.SHOWER_FLOW_RATE_LPM * n * 7;
            out.add(rec(userId, "shower", "Cut your shower to 5 minutes",
                    "Set a 5-minute timer or play one song. Each minute less saves about 9 L.",
                    String.format(Locale.getDefault(), "You said you shower for about %d min, %d× a day.", d, n),
                    "Bathroom", week, "Easy"));
        }

        // 2. Showers dominate the logged usage (log based)
        if (showerLogs >= 3 && homeLitres > 0 && showerLitres / homeLitres >= 0.5) {
            double week = showerLogs * WaterCalculationService.SHOWER_FLOW_RATE_LPM;
            out.add(rec(userId, "shower_lather", "Turn the water off while you lather",
                    "Wet, turn off, soap up, then rinse. It takes about a minute off every shower.",
                    String.format(Locale.getDefault(), "Showers were %.0f%% of what you logged this week.", 100 * showerLitres / homeLitres),
                    "Bathroom", week, "Easy"));
        }

        // 3. Tap left running while brushing
        if (user != null && user.isTapUsageBrushing()) {
            double week = TAP_LITRES_PER_MIN * BRUSH_MINUTES * 2 * 7 * household;
            out.add(rec(userId, "brushing", "Turn the tap off while brushing",
                    "Wet the brush, turn the tap off, and only turn it on again to rinse.",
                    "You said the tap runs while you brush.", "Bathroom", week, "Easy"));
        }

        // 4. Single-flush toilet
        if (user != null && user.getToiletFlushType() != null
                && !user.getToiletFlushType().toLowerCase(Locale.ROOT).contains("dual")) {
            double week = CISTERN_BOTTLE_LITRES * FLUSHES_PER_PERSON_PER_DAY * household * 7;
            out.add(rec(userId, "flush", "Put a filled bottle in the toilet cistern",
                    "A sealed 1-litre bottle of water in the cistern means every flush uses 1 L less.",
                    "Your toilet has a single flush, which uses 6–9 L every time.", "Bathroom", week, "Easy"));
        }

        // 5. Dishes
        if (user != null && user.getDishwashingMethod() != null) {
            String m = user.getDishwashingMethod().toLowerCase(Locale.ROOT);
            if (m.contains("dishwasher")) {
                out.add(rec(userId, "dishwasher", "Only run the dishwasher when it's full",
                        "Skip pre-rinsing under the tap; scrape plates into the bin instead.",
                        "You use a dishwasher.", "Kitchen",
                        WaterCalculationService.DISHWASHING_CYCLE_LITRES * 2, "Easy"));
            } else {
                out.add(rec(userId, "dishes_bowl", "Wash dishes in a filled bowl",
                        "Fill one bowl with soapy water and one for rinsing instead of a running tap.",
                        "You wash dishes by hand at the sink.", "Kitchen",
                        HAND_WASH_SAVING_PER_DAY * 7, "Easy"));
            }
        }

        // 6. Laundry (answer or logs, whichever is higher)
        int loadsPerWeek = Math.max(user != null ? user.getLaundryLoadsPerWeek() : 0, laundryLogs);
        if (loadsPerWeek > FULL_LOADS_PER_WEEK) {
            double week = (loadsPerWeek - FULL_LOADS_PER_WEEK) * WaterCalculationService.LAUNDRY_CYCLE_LITRES;
            out.add(rec(userId, "laundry", "Wait for full laundry loads",
                    "Combine half loads; a washing machine uses about 50 L however full it is.",
                    String.format(Locale.getDefault(), "You run about %d loads a week.", loadsPerWeek),
                    "Laundry", week, "Medium"));
        }

        // 7. Garden
        if (user != null && user.isGardening()) {
            out.add(rec(userId, "garden", "Water plants early morning, at the roots",
                    "Less evaporates before 9 am or after sunset, so plants need less.",
                    "You garden regularly.", "Outdoor", GARDEN_EVAPORATION_SAVING_WEEK, "Easy"));
        }

        // 8. Car washing
        if (user != null && user.isVehicleWashing()) {
            out.add(rec(userId, "car", "Wash the car with a bucket, not a hose",
                    "Two buckets and a sponge use about 30 L; a running hose uses about 150 L.",
                    "You wash vehicles at home.", "Outdoor", HOSE_VS_BUCKET_PER_WASH, "Medium"));
        }

        // 9. AI image / video generation
        if ((user != null && user.isImageGenUsage()) || imageGens > 0) {
            double week = IMAGES_SKIPPED_PER_WEEK * AiFootprintCalculator.WATER_ML_PER_IMAGE_GEN / 1000.0;
            String why = imageGens > 0
                    ? String.format(Locale.getDefault(), "You generated %d images/videos this week.", imageGens)
                    : "You use AI image or video generation.";
            out.add(rec(userId, "ai_images", "Generate fewer image variations",
                    "Write a more detailed prompt first instead of generating many variations.",
                    why + " Each image costs about 2.5 L of cooling water.", "AI", week, "Easy"));
        }

        // 10. Lots of AI prompts
        int promptsPerWeek = Math.max(user != null ? user.getPromptsPerDay() * 7 : 0, aiPrompts);
        if (promptsPerWeek >= 100) {
            double week = promptsPerWeek * PROMPT_BATCHING_REDUCTION * AiFootprintCalculator.WATER_ML_PER_TEXT_PROMPT / 1000.0;
            out.add(rec(userId, "ai_batch", "Batch related questions into one prompt",
                    "Ask everything you need in one message instead of many short follow-ups.",
                    String.format(Locale.getDefault(), "That's about %d prompts a week.", promptsPerWeek),
                    "AI", week, "Easy"));
        }

        // 11. Leaks: applies to every home
        out.add(rec(userId, "leaks", "Check for dripping taps and a running toilet",
                "Put a drop of food colouring in the cistern: if it shows in the bowl without flushing, it leaks.",
                "A slow drip wastes about 15 L a day.", "Home", DRIP_LITRES_PER_DAY * 7, "Medium"));

        return out;
    }

    private static RecommendationEntity rec(String userId, String key, String title, String action,
                                            String why, String category, double litresPerWeek,
                                            String difficulty) {
        String priority = litresPerWeek >= 100 ? "High" : litresPerWeek >= 30 ? "Medium" : "Low";
        RecommendationEntity r = new RecommendationEntity(userId + "_rec_" + key, userId, title, action,
                category, Math.round(litresPerWeek * 10) / 10.0, difficulty, priority);
        r.setProblemIdentified(why);
        r.setSuggestedAction(action);
        return r;
    }
}
