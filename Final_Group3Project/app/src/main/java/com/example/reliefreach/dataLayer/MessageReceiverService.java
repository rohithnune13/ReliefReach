package com.example.reliefreach.dataLayer;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.reliefreach.models.Task;
import com.example.reliefreach.utils.NotificationUtils;
import com.example.reliefreach.utils.TaskStorage;
import com.google.android.gms.wearable.MessageEvent;
import com.google.android.gms.wearable.WearableListenerService;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * class that listens for any incoming data from the wear module,
 * extends the WearableListenerService
 * performs the related action on the phone module.
 */
public class MessageReceiverService extends WearableListenerService {
    private static final String TAG = "WearMsgReceiver";
    private static final String PATH_TASK_DECISION = "/reliefreach/task_decision";
    private static final String PATH_START_NAVIGATION = "/reliefreach/start_navigation";

    @Override
    public void onMessageReceived(@NonNull MessageEvent messageEvent) {
        super.onMessageReceived(messageEvent);
        // if a task status has been updated
        if (PATH_TASK_DECISION.equals(messageEvent.getPath())) {
            String payload = new String(messageEvent.getData(), StandardCharsets.UTF_8);
            String id = payload;
            String decision = "";
            int sep = payload.indexOf('|');
            if (sep >= 0) {
                id = payload.substring(0, sep);
                decision = payload.substring(sep + 1);
            }
            Log.d(TAG, "Decision received for id=" + id + ": " + decision);
            Context context = getApplicationContext();
            List<Task> tasks = TaskStorage.loadTasks(context);
            for (Task t : tasks) {
                if (t.getId().equals(id)) {
                    if ("Accepted".equalsIgnoreCase(decision)) {
                        t.setStatus("Accepted");
                        NotificationUtils.showStatusNotification(
                                context,
                                t.getId(),
                                "Task accepted",
                                t.getCategory() + " accepted by volunteer"
                        );
                    } else if ("Started".equalsIgnoreCase(decision)) {
                        t.setStatus("Started");
                        NotificationUtils.showStatusNotification(
                                context,
                                t.getId(),
                                "Task started",
                                t.getCategory() + " started by volunteer"
                        );
                    } else if ("Completed".equalsIgnoreCase(decision)) {
                        t.setStatus("Completed");
                        NotificationUtils.showStatusNotification(
                                context,
                                t.getId(),
                                "Task completed",
                                t.getCategory() + " completed by volunteer"
                        );
                    } else if ("Rejected".equalsIgnoreCase(decision)) {
                        t.setStatus("Rejected");
                        NotificationUtils.showStatusNotification(
                                context,
                                t.getId(),
                                "Task rejected",
                                t.getCategory() + " rejected by volunteer"
                        );
                    }
                    // update persistent storage
                    TaskStorage.addTask(context, t);
                    // Push update to wear to keep SharedPreferences in sync there
                    MessageSenderService.sendTaskUpdateToWear(
                            context,
                            t.getId(),
                            t.getStatus(),
                            t.getCategory(),
                            t.getDescription(),
                            t.getLatitude(),
                            t.getLongitude()
                    );
                    break;
                }
            }
            // request to start navigation
        } else if (PATH_START_NAVIGATION.equals(messageEvent.getPath())) {
            String id = new String(messageEvent.getData(), StandardCharsets.UTF_8);
            Context context = getApplicationContext();
            List<Task> tasks = TaskStorage.loadTasks(context);
            // fetch coordinates for the task and launch google map activity
            for (Task t : tasks) {
                if (t.getId().equals(id)) {
                    String uri = "google.navigation:q=" + t.getLatitude() + "," + t.getLongitude();
                    Intent navIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                    navIntent.setPackage("com.google.android.apps.maps");
                    navIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    try {
                        startActivity(navIntent);
                    } catch (Exception ignored) {}
                    break;
                }
            }
        }
    }
}


