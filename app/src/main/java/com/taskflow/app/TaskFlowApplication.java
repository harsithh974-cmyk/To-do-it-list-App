package com.taskflow.app;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.taskflow.app.data.SettingsManager;
import com.taskflow.app.reminder.ReminderReceiver;

/**
 * Application entry point initializing theme preference and notification channel.
 */
public class TaskFlowApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        SettingsManager settings = new SettingsManager(this);
        AppCompatDelegate.setDefaultNightMode(
                settings.isDarkThemeEnabled()
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );
        ReminderReceiver.ensureNotificationChannel(this);
    }
}
