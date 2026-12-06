package com.taskflow.app.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.taskflow.app.domain.SortOrder;
import com.taskflow.app.model.Category;
import com.taskflow.app.model.Priority;

/**
 * SharedPreferences manager for TaskFlow user preferences and app settings.
 */
public class SettingsManager {

    private static final String PREFS_NAME = "taskflow_settings";

    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_DEFAULT_PRIORITY = "default_priority";
    private static final String KEY_DEFAULT_CATEGORY = "default_category";
    private static final String KEY_SORT_ORDER = "sort_order";
    private static final String KEY_REMINDERS_ENABLED = "reminders_enabled";
    private static final String KEY_SHOW_COMPLETED_DASHBOARD = "show_completed_dashboard";
    private static final String KEY_DARK_THEME = "dark_theme_enabled";
    private static final String KEY_FIRST_LAUNCH_DONE = "first_launch_done";

    private final SharedPreferences prefs;

    public SettingsManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public String getUserName() {
        String name = prefs.getString(KEY_USER_NAME, "Alex");
        return name != null && !name.trim().isEmpty() ? name.trim() : "Alex";
    }

    public void setUserName(String name) {
        String sanitized = name != null && !name.trim().isEmpty() ? name.trim() : "Alex";
        prefs.edit().putString(KEY_USER_NAME, sanitized).apply();
    }

    public Priority getDefaultPriority() {
        return Priority.fromString(prefs.getString(KEY_DEFAULT_PRIORITY, Priority.MEDIUM.name()));
    }

    public void setDefaultPriority(Priority priority) {
        prefs.edit().putString(KEY_DEFAULT_PRIORITY,
                (priority != null ? priority : Priority.MEDIUM).name()).apply();
    }

    public Category getDefaultCategory() {
        return Category.fromName(prefs.getString(KEY_DEFAULT_CATEGORY, Category.WORK.name()));
    }

    public void setDefaultCategory(Category category) {
        prefs.edit().putString(KEY_DEFAULT_CATEGORY,
                (category != null ? category : Category.WORK).name()).apply();
    }

    public SortOrder getSortOrder() {
        return SortOrder.fromName(prefs.getString(KEY_SORT_ORDER, SortOrder.DUE_DATE.name()));
    }

    public void setSortOrder(SortOrder sortOrder) {
        prefs.edit().putString(KEY_SORT_ORDER,
                (sortOrder != null ? sortOrder : SortOrder.DUE_DATE).name()).apply();
    }

    public boolean isRemindersEnabled() {
        return prefs.getBoolean(KEY_REMINDERS_ENABLED, true);
    }

    public void setRemindersEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_REMINDERS_ENABLED, enabled).apply();
    }

    public boolean isShowCompletedOnDashboard() {
        return prefs.getBoolean(KEY_SHOW_COMPLETED_DASHBOARD, false);
    }

    public void setShowCompletedOnDashboard(boolean show) {
        prefs.edit().putBoolean(KEY_SHOW_COMPLETED_DASHBOARD, show).apply();
    }

    public boolean isDarkThemeEnabled() {
        return prefs.getBoolean(KEY_DARK_THEME, false);
    }

    public void setDarkThemeEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_DARK_THEME, enabled).apply();
    }

    public boolean isFirstLaunchDone() {
        return prefs.getBoolean(KEY_FIRST_LAUNCH_DONE, false);
    }

    public void setFirstLaunchDone(boolean done) {
        prefs.edit().putBoolean(KEY_FIRST_LAUNCH_DONE, done).apply();
    }
}
