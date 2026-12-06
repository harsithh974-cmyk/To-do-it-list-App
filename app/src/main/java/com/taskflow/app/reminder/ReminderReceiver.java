package com.taskflow.app.reminder;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.taskflow.app.R;
import com.taskflow.app.data.SettingsManager;
import com.taskflow.app.data.TaskRepository;
import com.taskflow.app.model.Task;
import com.taskflow.app.ui.taskform.EditTaskActivity;

/**
 * Displays rich task reminder notifications with a quick "Mark Done" action.
 */
public class ReminderReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID = "taskflow_reminders";

    public static void ensureNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager == null) {
                return;
            }
            NotificationChannel existing = manager.getNotificationChannel(CHANNEL_ID);
            if (existing == null) {
                NotificationChannel channel = new NotificationChannel(
                        CHANNEL_ID,
                        "Task Reminders",
                        NotificationManager.IMPORTANCE_HIGH
                );
                channel.setDescription("Scheduled alerts for upcoming and due tasks in TaskFlow");
                channel.enableVibration(true);
                manager.createNotificationChannel(channel);
            }
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) {
            return;
        }
        SettingsManager settings = new SettingsManager(context);
        if (!settings.isRemindersEnabled()) {
            return;
        }

        long taskId = intent.getLongExtra(ReminderScheduler.EXTRA_TASK_ID, -1L);
        if (taskId <= 0L) {
            return;
        }

        Task task = TaskRepository.getInstance(context).getTaskById(taskId);
        if (task == null || task.isCompleted()) {
            return;
        }

        ensureNotificationChannel(context);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        Intent openIntent = new Intent(context, EditTaskActivity.class);
        openIntent.putExtra(EditTaskActivity.EXTRA_TASK_ID, taskId);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentPendingIntent = PendingIntent.getActivity(
                context,
                ReminderScheduler.requestCodeFor(taskId),
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Intent doneIntent = new Intent(context, ReminderActionReceiver.class);
        doneIntent.setAction(ReminderActionReceiver.ACTION_MARK_DONE);
        doneIntent.putExtra(ReminderScheduler.EXTRA_TASK_ID, taskId);
        PendingIntent donePendingIntent = PendingIntent.getBroadcast(
                context,
                ReminderScheduler.requestCodeFor(taskId) + 10000,
                doneIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        String subtitle = task.getCategory().getDisplayName() + " • " + task.getPriority().getLabel() + " Priority";
        String body = task.getDescription().isEmpty() ? subtitle : task.getDescription();

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification_task)
                .setContentTitle(task.getTitle())
                .setContentText(body)
                .setSubText(subtitle)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(contentPendingIntent)
                .addAction(R.drawable.ic_check_circle, "Mark Done", donePendingIntent);

        NotificationManagerCompat.from(context)
                .notify(ReminderScheduler.requestCodeFor(taskId), builder.build());
    }
}
