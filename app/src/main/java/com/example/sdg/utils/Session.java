package com.example.sdg.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.sdg.data.local.AquaWiseDatabase;

/**
 * App state kept on the phone. There is no login: the app has one local profile,
 * created by the onboarding questionnaire.
 */
public final class Session {
    /** Single on-device profile; every table is keyed by this id. */
    public static final String USER_ID = "default_user";

    private static final String PREFS = "aquawise_session";
    private static final String KEY_ONBOARDED = "onboarded";
    private static final String KEY_NAME = "name";
    private static final String KEY_REMINDERS = "reminders_enabled";
    private static final String KEY_ASKED_NOTIF = "asked_notification_permission";

    private Session() { }

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean isOnboarded(Context c) { return prefs(c).getBoolean(KEY_ONBOARDED, false); }
    public static String getName(Context c) { return prefs(c).getString(KEY_NAME, ""); }

    public static void setOnboarded(Context c, String name) {
        SharedPreferences.Editor e = prefs(c).edit().putBoolean(KEY_ONBOARDED, true);
        if (name != null && !name.isEmpty()) e.putString(KEY_NAME, name);
        e.apply();
    }

    public static boolean remindersEnabled(Context c) { return prefs(c).getBoolean(KEY_REMINDERS, true); }
    public static void setRemindersEnabled(Context c, boolean on) { prefs(c).edit().putBoolean(KEY_REMINDERS, on).apply(); }

    public static boolean askedNotificationPermission(Context c) { return prefs(c).getBoolean(KEY_ASKED_NOTIF, false); }
    public static void setAskedNotificationPermission(Context c) { prefs(c).edit().putBoolean(KEY_ASKED_NOTIF, true).apply(); }

    /**
     * Wipe everything (profile, logs, XP, streaks, badges, tips, settings) so the app starts
     * again from the Welcome screen. Must be called off the main thread.
     */
    public static void resetEverything(Context c) {
        prefs(c).edit().clear().commit();
        AquaWiseDatabase.getInstance(c).clearAllTables();
        WorkScheduler.cancelDailyReminder(c);
    }
}
