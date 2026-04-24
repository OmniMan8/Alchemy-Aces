package com.example.dashboard;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;

public class NotificationHelperStudySession {
    private static final int TIMER_NOTIFICATION_ID = 1001;
    private static final String STUDY_CHANNEL_ID = "study_channel";
    private final Context context;
    private final NotificationManager notificationManager;

    public NotificationHelperStudySession(Context context) {
        this.context = context;
        this.notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        createNotificationChannel();
    }

    public void showNotificationTimer(String studyId, String studyText) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                1,
                intent,
                PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, STUDY_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(studyId)
                .setContentText(studyText)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setSound(null);

        notificationManager.notify(TIMER_NOTIFICATION_ID, builder.build());
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel studyChannel = new NotificationChannel(
                    STUDY_CHANNEL_ID,
                    "Study Sessions",
                    NotificationManager.IMPORTANCE_HIGH
            );
            studyChannel.setDescription("Channel for study session reminders");
            notificationManager.createNotificationChannel(studyChannel);
        }
    }
}
