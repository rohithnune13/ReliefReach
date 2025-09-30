package com.example.reliefreachwearapp.utils;

import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.reliefreachwearapp.R;
import com.example.reliefreachwearapp.activities.TaskDetailActivity;

/**
 * class to control push notifications
 */
public final class NotificationUtils {
    public static final String CHANNEL_ID_NEW_REQUEST = "reliefreach_new_request_default";
    private static final String CHANNEL_NAME_NEW_REQUEST = "New Requests";
    private static final String CHANNEL_DESC_NEW_REQUEST = "Notifications when a help request is created";
    private static final int NOTIFICATION_ID_NEW_REQUEST = 1001;
    private static final int REQUEST_CODE_POST_NOTIFICATIONS = 601;

    private NotificationUtils() {}

    // to create notification channel
    public static void createNotificationChannels(@NonNull Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID_NEW_REQUEST,
                    CHANNEL_NAME_NEW_REQUEST,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription(CHANNEL_DESC_NEW_REQUEST);
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    // to check for permission
    public static boolean hasNotificationPermission(@NonNull Context context) {
        if (Build.VERSION.SDK_INT < 33) return true;
        return ActivityCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    // to request notification permission
    public static void requestNotificationPermissionIfNeeded(@NonNull Activity activity) {
        if (Build.VERSION.SDK_INT >= 33) {
            if (!hasNotificationPermission(activity)) {
                ActivityCompat.requestPermissions(
                        activity,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                        REQUEST_CODE_POST_NOTIFICATIONS
                );
            }
        }
    }

    // to show notification on the device
    public static void showNewRequestNotification(@NonNull Context context, @NonNull String id, @NonNull String title, @NonNull String body, double latitude, double longitude) {
        createNotificationChannels(context);
        if (!hasNotificationPermission(context)) return;

        Intent openIntent = new Intent(context, TaskDetailActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra("extra_id", id)
                .putExtra("extra_category", title.replace("New Help Request", "").trim())
                .putExtra("extra_description", body)
                .putExtra("extra_latitude", latitude)
                .putExtra("extra_longitude", longitude);
        PendingIntent viewPending = PendingIntent.getActivity(context, 101, openIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_NEW_REQUEST)
                .setSmallIcon(R.drawable.ic_notification_bell)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(viewPending);

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_NEW_REQUEST, builder.build());
        } catch (SecurityException se) {
            // Permission may have been revoked between check and post
        }
    }
}


