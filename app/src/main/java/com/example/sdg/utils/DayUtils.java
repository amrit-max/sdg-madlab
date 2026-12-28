package com.example.sdg.utils;

import java.util.Calendar;

/** Calendar-day helpers (device time zone). */
public final class DayUtils {
    private DayUtils() { }

    public static long startOfDay(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public static long startOfToday() { return startOfDay(System.currentTimeMillis()); }

    /** Start of the day {@code days} days after the day containing {@code millis} (negative = before). */
    public static long addDays(long millis, int days) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(startOfDay(millis));
        c.add(Calendar.DAY_OF_YEAR, days);
        return c.getTimeInMillis();
    }

    /** Whole calendar days from {@code from} to {@code to}; 0 = same day, 1 = consecutive days. */
    public static int daysBetween(long from, long to) {
        // Rounding absorbs the 23h/25h days around daylight-saving changes.
        return (int) Math.round((startOfDay(to) - startOfDay(from)) / 86_400_000.0);
    }

    /** Stable key for a calendar day, e.g. 20261211. */
    public static String dayKey(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        return String.format(java.util.Locale.US, "%04d%02d%02d",
                c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    public static int safeInt(String s, int fallback) {
        try {
            int v = Integer.parseInt(s.trim());
            return v < 0 ? fallback : v;
        } catch (Exception e) {
            return fallback;
        }
    }
}
