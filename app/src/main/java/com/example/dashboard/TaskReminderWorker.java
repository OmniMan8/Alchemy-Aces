package com.example.dashboard;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.google.firebase.firestore.FirebaseFirestore;

public class TaskReminderWorker extends Worker {
    private final Context context;
    private final FirebaseFirestore db;
    private final NotificationHelper notificationHelper;


    public TaskReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
        this.context = context;
        this.db = FirebaseFirestore.getInstance();
        this.notificationHelper = new NotificationHelper(context);

    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d("TaskReminderWorker", "Worker executed!");

        String taskId = getInputData().getString("taskId");
        String taskText = getInputData().getString("taskText");
        String timeLabel = getInputData().getString("timeLabel");
        NotificationHelper notificationHelper = new NotificationHelper(getApplicationContext());
        notificationHelper.showNotification(taskId, taskText, timeLabel);
        return Result.success();
    }
}
