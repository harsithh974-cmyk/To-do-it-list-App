package com.taskflow.app.reminder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationManagerCompat;

import com.taskflow.app.data.TaskRepository;

/**
 * Handles inline notification actions such as marking a task complete.
 */
public class ReminderActionReceiver extends BroadcastReceiver {

    public static final String ACTION_MARK_DONE = "com.taskflow.app.ACTION_MARK_DONE";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !ACTION_MARK_DONE.equals(intent.getAction())) {
            return;
        }
        long taskId = intent.getLongExtra(ReminderScheduler.EXTRA_TASK_ID, -1L);
        if (taskId <= 0L) {
            return;
        }
        TaskRepository.getInstance(context).setTaskCompleted(taskId, true);
        NotificationManagerCompat.from(context).cancel(ReminderScheduler.requestCodeFor(taskId));
    }
}
