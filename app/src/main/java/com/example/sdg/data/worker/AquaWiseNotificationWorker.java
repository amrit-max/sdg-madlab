package com.example.sdg.data.worker;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.example.sdg.utils.NotificationHelper;

public class AquaWiseNotificationWorker extends Worker {

    public AquaWiseNotificationWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            NotificationHelper.showNotification(
                    getApplicationContext(),
                    1001,
                    "AquaWise Daily Reminder",
                    "Don't forget to log your water consumption and maintain your streak today!"
            );
            return Result.success();
        } catch (Exception e) {
            return Result.failure();
        }
    }
}
