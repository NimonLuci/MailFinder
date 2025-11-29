package com.mailfinder;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.mailfinder.worker.GmailCheckWorker;

public class MailFinderWidget extends AppWidgetProvider {
    private static final String ACTION_CHECK_GMAIL = "com.mailfinder.ACTION_CHECK_GMAIL";

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int id : appWidgetIds) {
            Intent intent = new Intent(context, MailFinderWidget.class);
            intent.setAction(ACTION_CHECK_GMAIL);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.mailfinder_widget);
            views.setOnClickPendingIntent(R.id.btnWidgetCheckMail, pendingIntent);
            appWidgetManager.updateAppWidget(id, views);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_CHECK_GMAIL.equals(intent.getAction())) {
            // Launch WorkManager task to check Gmail
            OneTimeWorkRequest workRequest = new OneTimeWorkRequest.Builder(GmailCheckWorker.class).build();
            WorkManager.getInstance(context).enqueue(workRequest);
        }
    }
}
