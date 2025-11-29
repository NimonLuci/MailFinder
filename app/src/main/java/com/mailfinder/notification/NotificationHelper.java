package com.mailfinder.notification;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import com.mailfinder.MainActivity;
import com.mailfinder.R;

public class NotificationHelper {
    private static final String CHANNEL_ID = "gmail_monitor_channel";
    private static final String CHANNEL_NAME = "Gmail Monitor Notifications";
    private static final String CHANNEL_DESCRIPTION = "Notifications for matched emails";

    private Context context;

    public NotificationHelper(Context context) {
        this.context = context;
        createNotificationChannel();
    }

    // Create the notification channel (required for Android 8.0+)
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH); // High importance makes it pop up
            channel.setDescription(CHANNEL_DESCRIPTION);

            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    // Show a notification for a matched email
    public void showNotification(String title, String content) {
        // Create an intent to open MainActivity when the notification is tapped
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground) // Replace with your app's icon
                .setContentTitle(title)
                .setContentText(content)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent) // Set the click action
                .setAutoCancel(true); // Dismiss the notification on click

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);

        // A unique ID for the notification is required
        int notificationId = (int) System.currentTimeMillis();
        try {
            notificationManager.notify(notificationId, builder.build());
        } catch (SecurityException e) {
            // This can happen if the POST_NOTIFICATIONS permission is not granted on Android 13+
            // The permission request should be handled in MainActivity.
            e.printStackTrace();
        }
    }
}
