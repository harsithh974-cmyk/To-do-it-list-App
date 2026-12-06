package com.taskflow.app.reminder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.taskflow.app.data.TaskRepository;

/**
 * Reschedules pending reminders after device reboot.
 */
public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) {
            return;
        }
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            TaskRepository.getInstance(context).rescheduleAllReminders();
        }
    }
}
