package com.example.reliefreach.utils;

import static android.Manifest.permission.POST_NOTIFICATIONS;

import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.reliefreach.R;

/**
 * class to control push notifications
 */
public final class NotificationUtils {

    public static final String CHANNEL_ID_NEW_REQUEST = "reliefreach_new_request_default";
    private static final String CHANNEL_NAME_NEW_REQUEST = "New Requests";
    private static final String CHANNEL_DESC_NEW_REQUEST = "Notifications when a help request is created";
    private static final int NOTIFICATION_ID_NEW_REQUEST = 1001;
    private static final int NOTIFICATION_ID_STATUS_UPDATE = 1002;
    private static final int REQUEST_CODE_POST_NOTIFICATIONS = 501;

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
        return ActivityCompat.checkSelfPermission(context, POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    // to request notification permission
    public static void requestNotificationPermissionIfNeeded(@NonNull Activity activity) {
        if (Build.VERSION.SDK_INT >= 33) {
            if (!hasNotificationPermission(activity)) {
                ActivityCompat.requestPermissions(
                        activity,
                        new String[]{POST_NOTIFICATIONS},
                        REQUEST_CODE_POST_NOTIFICATIONS
                );
            }
        }
    }

    // to show notification on the device
    public static void showNewRequestNotification(@NonNull Context context, @NonNull String taskId, @NonNull String category, @NonNull String description) {
        createNotificationChannels(context);
        if (!hasNotificationPermission(context)) return; // Graceful no-op if not granted

        String title = context.getString(R.string.app_name) + ": New Help Request";
        String body = category + " - " + description;

        // Launch TaskDetailActivity when tapped
        Intent intent = new Intent();
        intent.setClassName(context.getPackageName(), "TaskDetailActivity");
        intent.putExtra("task_id", taskId);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentPendingIntent = PendingIntent.getActivity(
                context, 100, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_NEW_REQUEST)
                .setSmallIcon(R.drawable.ic_notification_bell)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(contentPendingIntent);

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_NEW_REQUEST, builder.build());
        } catch (SecurityException se) {
            // Permission may have been revoked between check and post
        }
    }

    // show status changed notification on the device
    public static void showStatusNotification(@NonNull Context context,
                                              @NonNull String taskId,
                                              @NonNull String title,
                                              @NonNull String body) {
        createNotificationChannels(context);
        if (!hasNotificationPermission(context)) return;

        Intent intent = new Intent();
        intent.setClassName(context.getPackageName(), "TaskDetailActivity");
        intent.putExtra("task_id", taskId);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentPendingIntent = PendingIntent.getActivity(
                context, 200, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_NEW_REQUEST)
                .setSmallIcon(com.example.reliefreach.R.drawable.ic_notification_bell)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(contentPendingIntent);

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_STATUS_UPDATE, builder.build());
        } catch (SecurityException ignored) {}
    }
}


