package com.mailfinder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import com.mailfinder.worker.GmailCheckWorker;
import java.util.concurrent.TimeUnit;

public class BootReceiver extends BroadcastReceiver {
    private static final String TAG = "BootReceiver";
    private static final String WORK_NAME = "gmail_check_work";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            Log.d(TAG, "Device booted. Restarting Gmail monitoring.");

            // Reschedule the periodic email check
            PeriodicWorkRequest workRequest = new PeriodicWorkRequest.Builder(
                    GmailCheckWorker.class,
                    15, TimeUnit.MINUTES) // Check every 15 minutes
                    .build();

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                    WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP, // Don't restart if already running
                    workRequest);

            Log.d(TAG, "Gmail monitoring restarted successfully.");
        }
    }
}
