package com.example.sdg.data.worker;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.example.sdg.data.local.AquaWiseDatabase;
import com.example.sdg.data.local.entity.UserGamificationEntity;
import com.example.sdg.utils.DayUtils;
import com.example.sdg.utils.NotificationHelper;
import com.example.sdg.utils.Session;

/** Daily reminder: only notifies when nothing has been logged today, mentioning the streak at stake. */
public class AquaWiseNotificationWorker extends Worker {
    public static final String KEY_FORCE = "force";

    public AquaWiseNotificationWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            Context ctx = getApplicationContext();
            boolean force = getInputData().getBoolean(KEY_FORCE, false);
            if (!force && (!Session.isOnboarded(ctx) || !Session.remindersEnabled(ctx))) return Result.success();

            AquaWiseDatabase db = AquaWiseDatabase.getInstance(ctx);
            Long last = db.waterActivityDao().getLastLogTime(Session.USER_ID);
            boolean loggedToday = last != null && last >= DayUtils.startOfToday();
            if (loggedToday && !force) return Result.success();

            UserGamificationEntity g = db.gamificationDao().getUserGamification(Session.USER_ID);
            int streak = g == null ? 0 : g.getCurrentStreak();
            boolean streakAlive = g != null && g.getLastActiveDate() > 0
                    && DayUtils.daysBetween(g.getLastActiveDate(), System.currentTimeMillis()) <= 1;

            String message = streakAlive && streak > 0
                    ? "Log today's water to keep your " + streak + "-day streak going."
                    : "Take 10 seconds to log today's water and start a new streak.";
            NotificationHelper.showNotification(ctx, 1001, "How much water did you use today?", message);
            return Result.success();
        } catch (Exception e) {
            return Result.failure();
        }
    }
}
