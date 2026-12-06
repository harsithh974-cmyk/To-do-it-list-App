package com.taskflow.app.domain;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Pure Java date/time utilities for due dates, reminders, and dashboard greetings.
 */
public final class DateUtils {

    private DateUtils() {
    }

    public static String getGreeting(long nowMillis) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(nowMillis);
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        if (hour < 12) {
            return "Good Morning";
        } else if (hour < 17) {
            return "Good Afternoon";
        } else {
            return "Good Evening";
        }
    }

    public static String formatFullTodayHeader(long nowMillis) {
        SimpleDateFormat fmt = new SimpleDateFormat("EEEE, MMM d", Locale.getDefault());
        return fmt.format(new Date(nowMillis));
    }

    public static String formatDueDate(long millis) {
        if (millis <= 0L) {
            return "No due date";
        }
        SimpleDateFormat fmt = new SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault());
        return fmt.format(new Date(millis));
    }

    public static String formatTime(long millis) {
        if (millis <= 0L) {
            return "";
        }
        SimpleDateFormat fmt = new SimpleDateFormat("h:mm a", Locale.getDefault());
        return fmt.format(new Date(millis));
    }

    public static String formatCompactDue(long dueMillis, long nowMillis) {
        if (dueMillis <= 0L) {
            return "No date";
        }
        Calendar due = Calendar.getInstance();
        due.setTimeInMillis(dueMillis);

        Calendar today = Calendar.getInstance();
        today.setTimeInMillis(nowMillis);

        Calendar tomorrow = (Calendar) today.clone();
        tomorrow.add(Calendar.DAY_OF_YEAR, 1);

        Calendar yesterday = (Calendar) today.clone();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);

        String timePart = formatTime(dueMillis);
        if (isSameDay(due, today)) {
            return "Today • " + timePart;
        }
        if (isSameDay(due, tomorrow)) {
            return "Tomorrow • " + timePart;
        }
        if (isSameDay(due, yesterday)) {
            return "Yesterday • " + timePart;
        }
        SimpleDateFormat fmt = new SimpleDateFormat("MMM d", Locale.getDefault());
        return fmt.format(new Date(dueMillis)) + " • " + timePart;
    }

    public static boolean isSameDay(Calendar a, Calendar b) {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }

    public static long todayEndOfDay(long nowMillis) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(nowMillis);
        cal.set(Calendar.HOUR_OF_DAY, 18);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= nowMillis) {
            cal.set(Calendar.HOUR_OF_DAY, 23);
            cal.set(Calendar.MINUTE, 59);
        }
        return cal.getTimeInMillis();
    }

    public static long addDaysAtHour(long nowMillis, int days, int hourOfDay, int minute) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(nowMillis);
        cal.add(Calendar.DAY_OF_YEAR, days);
        cal.set(Calendar.HOUR_OF_DAY, hourOfDay);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }
}
