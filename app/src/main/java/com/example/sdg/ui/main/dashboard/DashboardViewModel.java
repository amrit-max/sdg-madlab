package com.example.sdg.ui.main.dashboard;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.sdg.data.local.AquaWiseDatabase;
import com.example.sdg.data.local.entity.AiUsageEntity;
import com.example.sdg.data.local.entity.WaterActivityEntity;
import com.example.sdg.utils.DayUtils;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Real numbers for the Home screen: last-7-days chart and a short insight from the logs. */
public class DashboardViewModel extends AndroidViewModel {

    public static class Week {
        public final float[] litres = new float[7];      // oldest .. today, home + AI
        public final String[] labels = new String[7];
        public boolean hasData;
    }

    private final AquaWiseDatabase db;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final MutableLiveData<Week> week = new MutableLiveData<>();
    private final MutableLiveData<String> insight = new MutableLiveData<>();

    public DashboardViewModel(@NonNull Application application) {
        super(application);
        db = AquaWiseDatabase.getInstance(application);
    }

    public LiveData<Week> getWeek() { return week; }
    public LiveData<String> getInsight() { return insight; }

    public void load(String userId) {
        executor.execute(() -> {
            long now = System.currentTimeMillis();
            long from = DayUtils.addDays(now, -6);
            long to = DayUtils.addDays(now, 1);
            List<WaterActivityEntity> water = db.waterActivityDao().getActivitiesBetween(userId, from, to);
            List<AiUsageEntity> ai = db.aiUsageDao().getAiUsagesBetween(userId, from, to);

            Week w = new Week();
            SimpleDateFormat dayName = new SimpleDateFormat("EEE", Locale.getDefault());
            for (int i = 0; i < 7; i++) {
                long day = DayUtils.addDays(from, i);
                w.labels[i] = i == 6 ? "Today" : dayName.format(new Date(day));
            }
            Map<String, Double> byCategory = new HashMap<>();
            double home = 0, aiLitres = 0;
            for (WaterActivityEntity e : water) {
                int i = DayUtils.daysBetween(from, e.getTimestamp());
                if (i >= 0 && i < 7) w.litres[i] += (float) e.getAmountLitres();
                home += e.getAmountLitres();
                String c = e.getCategory() == null ? "Other" : e.getCategory();
                byCategory.put(c, byCategory.getOrDefault(c, 0.0) + e.getAmountLitres());
            }
            for (AiUsageEntity e : ai) {
                int i = DayUtils.daysBetween(from, e.getTimestamp());
                if (i >= 0 && i < 7) w.litres[i] += (float) (e.getEstimatedWaterMl() / 1000.0);
                aiLitres += e.getEstimatedWaterMl() / 1000.0;
            }
            w.hasData = !water.isEmpty() || !ai.isEmpty();
            week.postValue(w);
            insight.postValue(buildInsight(byCategory, home, aiLitres));
        });
    }

    private static String buildInsight(Map<String, Double> byCategory, double home, double ai) {
        if (home <= 0 && ai <= 0) {
            return "Log something on the Track tab and this card will show where your water goes.";
        }
        String top = null;
        double topLitres = 0;
        for (Map.Entry<String, Double> e : byCategory.entrySet()) {
            if (e.getValue() > topLitres) { top = e.getKey(); topLitres = e.getValue(); }
        }
        StringBuilder sb = new StringBuilder();
        if (top != null && home > 0) {
            sb.append(String.format(Locale.getDefault(), "%s was %.0f%% of the water you logged this week (%.0f L).",
                    friendly(top), 100 * topLitres / home, topLitres));
        }
        if (ai > 0) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(String.format(Locale.getDefault(), "Your AI use added about %.1f L on top.", ai));
        }
        return sb.toString();
    }

    private static String friendly(String category) {
        switch (category) {
            case "Showering": return "Showering";
            case "VehicleWashing": return "Car washing";
            case "Toilet": return "Toilet flushing";
            default: return category;
        }
    }
}
