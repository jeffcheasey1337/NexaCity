package com.nexacity.app.sync;
import android.content.Context;
import androidx.work.*;
import java.util.concurrent.TimeUnit;
public class SyncManager {
    public static void schedulePeriodicSync(Context ctx) {
        PeriodicWorkRequest work = new PeriodicWorkRequest.Builder(
            SyncWorker.class, 15, TimeUnit.MINUTES)
            .setInputData(SyncWorker.buildInput(SyncWorker.TYPE_FULL))
            .setConstraints(new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build();
        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(
            "nexacity_sync", ExistingPeriodicWorkPolicy.KEEP, work);
    }
    public static void syncNow(Context ctx, String type) {
        OneTimeWorkRequest work = new OneTimeWorkRequest.Builder(SyncWorker.class)
            .setInputData(SyncWorker.buildInput(type)).build();
        WorkManager.getInstance(ctx).enqueue(work);
    }
}