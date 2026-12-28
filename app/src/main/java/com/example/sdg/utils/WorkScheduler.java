package com.example.sdg.utils;

import android.content.Context;
import androidx.work.Data;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import com.example.sdg.data.worker.AquaWiseNotificationWorker;
import java.util.Calendar;
import java.util.concurrent.TimeUnit;

/** Schedules the background jobs. */
public final class WorkScheduler {
    public static final String DAILY_REMINDER = "daily_reminder";
    public static final int REMINDER_HOUR = 19; // 7 PM

    private WorkScheduler() { }

    public static void scheduleAll(Context context) {
        if (Session.remindersEnabled(context)) scheduleDailyReminder(context);
        else cancelDailyReminder(context);
    }

    /** Every day at about 7 PM: remind the user if they haven't logged anything yet today. */
    public static void scheduleDailyReminder(Context context) {
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                AquaWiseNotificationWorker.class, 1, TimeUnit.DAYS)
                .setInitialDelay(millisUntilNext(REMINDER_HOUR), TimeUnit.MILLISECONDS)
                .build();
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                DAILY_REMINDER, ExistingPeriodicWorkPolicy.KEEP, request);
    }

    public static void cancelDailyReminder(Context context) {
        WorkManager.getInstance(context).cancelUniqueWork(DAILY_REMINDER);
    }

    /** Fire the reminder now, even if something was logged today (for testing / demos). */
    public static void sendTestReminder(Context context) {
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(AquaWiseNotificationWorker.class)
                .setInputData(new Data.Builder().putBoolean(AquaWiseNotificationWorker.KEY_FORCE, true).build())
                .build();
        WorkManager.getInstance(context).enqueue(request);
    }

    private static long millisUntilNext(int hour) {
        Calendar now = Calendar.getInstance();
        Calendar next = (Calendar) now.clone();
        next.set(Calendar.HOUR_OF_DAY, hour);
        next.set(Calendar.MINUTE, 0);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);
        if (!next.after(now)) next.add(Calendar.DAY_OF_YEAR, 1);
        return next.getTimeInMillis() - now.getTimeInMillis();
    }
}
