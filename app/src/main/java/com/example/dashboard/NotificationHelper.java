package com.example.dashboard;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import com.google.firebase.messaging.FirebaseMessaging;
import java.util.concurrent.TimeUnit;

public class NotificationHelper {
    private static final String TASK_CHANNEL_ID = "task_channel";
    private final Context context;
    private final NotificationManager notificationManager;
    public long dueNowTime;

    public NotificationHelper(Context context) {
        this.context = context;
        this.notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        createNotificationChannel();
        subscribeToTopic();
    }



    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel taskChannel = new NotificationChannel(
                    TASK_CHANNEL_ID,
                    "Task Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );
            taskChannel.setDescription("Channel for task reminders");
            notificationManager.createNotificationChannel(taskChannel);
        }
    }

    private void subscribeToTopic() {
        FirebaseMessaging.getInstance().subscribeToTopic("task_reminders")
                .addOnCompleteListener(task -> {
                    String msg = task.isSuccessful() ? "Subscribed to notifications" : "Subscribe failed";
                    System.out.println(msg);
                });
    }

    public void scheduleTaskReminder(Task task) {
        Log.d("NotificationHelper", "Scheduling multiple reminders for task: " + task.getId());

        long currentTime = System.currentTimeMillis();
        long dueTime = task.getDueDate();

        // Calculate reminder times relative to the due date
        long threeDaysBefore = dueTime - TimeUnit.DAYS.toMillis(3);
        long oneDayBefore = dueTime - TimeUnit.DAYS.toMillis(1);
        long fiveHoursBefore = dueTime - TimeUnit.HOURS.toMillis(5);
        long oneHourBefore = dueTime - TimeUnit.HOURS.toMillis(1);
        long oneDayAfter = dueTime + TimeUnit.DAYS.toMillis(1);

        // Ensure that only future reminders are scheduled
        if (threeDaysBefore > currentTime) {
            long delayThreeDays = threeDaysBefore - currentTime;
            scheduleSingleTaskReminder(task, delayThreeDays, "3 days.");
        }

        if (oneDayBefore > currentTime) {
            long delayOneDay = oneDayBefore - currentTime;
            scheduleSingleTaskReminder(task, delayOneDay, "1 day.");
        }

        if (fiveHoursBefore > currentTime) {
            long delayFiveHours = fiveHoursBefore - currentTime;
            scheduleSingleTaskReminder(task, delayFiveHours, "5 hours.");
        }

        if (oneHourBefore > currentTime) {
            long delayOneHour = oneHourBefore - currentTime;
            scheduleSingleTaskReminder(task, delayOneHour, "1 hour.");
        }

        if (oneDayAfter > currentTime) {
            long delayOneDayAfter = oneDayAfter - currentTime;
            scheduleSingleTaskReminder(task, delayOneDayAfter, "yesterday!");
        }
    }

    private void scheduleSingleTaskReminder(Task task, long delay, String timeLabel) {
        Data inputData = new Data.Builder()
                .putString("taskId", task.getId())
                .putString("taskText", task.getTaskText())
                .putLong("dueTime", task.getDueDate())
                .putString("timeLabel", timeLabel)
                .build();

        OneTimeWorkRequest notificationWork = new OneTimeWorkRequest.Builder(TaskReminderWorker.class)
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(inputData)
                .addTag("task_" + task.getId() + "_" + timeLabel)
                .build();

        WorkManager.getInstance(context).enqueue(notificationWork);
    }


    public void showNotification(String taskId, String taskText, String timeLabel) {
        if (taskId == null || taskText == null) {
            Log.e("NotificationHelper", "Task ID or Task Text is null. Notification cannot be shown.");
            return;
        }

        Intent intent = new Intent(context, Todolist.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, TASK_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Task Due Soon!")
                .setContentText("Don't forget to finish " + taskText + ", due " + timeLabel)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        notificationManager.notify((taskId + timeLabel).hashCode(), builder.build());
    }

    public void cancelNotification(String taskId) {
        WorkManager.getInstance(context).cancelAllWorkByTag("task_" + taskId);
        notificationManager.cancel(taskId.hashCode());
    }

}
