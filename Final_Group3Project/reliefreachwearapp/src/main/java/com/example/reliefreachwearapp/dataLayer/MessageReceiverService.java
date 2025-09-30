package com.example.reliefreachwearapp.dataLayer;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.reliefreachwearapp.R;
import com.example.reliefreachwearapp.models.Task;
import com.example.reliefreachwearapp.utils.NotificationUtils;
import com.example.reliefreachwearapp.utils.TaskStorage;
import com.google.android.gms.wearable.MessageEvent;
import com.google.android.gms.wearable.WearableListenerService;

import java.nio.charset.StandardCharsets;
import java.util.List;

public class MessageReceiverService extends WearableListenerService {
    private static final String TAG = "WearMsgListener";
    private static final String PATH_NEW_REQUEST = "/reliefreach/new_request";
    private static final String PATH_TASK_UPDATE = "/reliefreach/task_update";

    // send the data as a task object then to string and then byte array
    @Override
    public void onMessageReceived(@NonNull MessageEvent messageEvent) {
        super.onMessageReceived(messageEvent);
        // Check the path of the message event
        if (PATH_NEW_REQUEST.equals(messageEvent.getPath())) {
            String payload = new String(messageEvent.getData(), StandardCharsets.UTF_8);
            String id = payload;
            String category = "";
            String description = "";
            double latitude = 0.0;
            double longitude = 0.0;

            int first = payload.indexOf('|');
            int second = first > 0 ? payload.indexOf('|', first + 1) : -1;
            int third = second > 0 ? payload.indexOf('|', second + 1) : -1;
            int fourth = third > 0 ? payload.indexOf('|', third + 1) : -1;
            if (first > 0 && second > first && third > second && fourth > third) {
                id = payload.substring(0, first);
                category = payload.substring(first + 1, second);
                description = payload.substring(second + 1, third);
                try {
                    latitude = Double.parseDouble(payload.substring(third + 1, fourth));
                    longitude = Double.parseDouble(payload.substring(fourth + 1));
                } catch (NumberFormatException ignored) {}
            }
            Log.d(TAG, "Received new request: " + category);
            Context context = getApplicationContext();
            NotificationUtils.createNotificationChannels(context);
            NotificationUtils.showNewRequestNotification(
                    context,
                    id,
                    context.getString(R.string.new_help_request),
                    category + " - " + description,
                    latitude,
                    longitude
            );
            // Persist or update the task in SharedPreferences for listing (status defaults to Pending)
            List<Task> tasks = TaskStorage.loadTasks(context);
            boolean updated = false;
            for (int i = 0; i < tasks.size(); i++) {
                if (tasks.get(i).id.equals(id)) {
                    tasks.set(i, new Task(id, category, description, latitude, longitude, "Pending"));
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                tasks.add(new Task(id, category, description, latitude, longitude, "Pending"));
            }
            TaskStorage.saveTasks(context, tasks);
            // Optionally, you can also send a message back to the mobile device
        } else if (PATH_TASK_UPDATE.equals(messageEvent.getPath())) {
            // Payload: id|status|category|description|lat|lon
            String payload = new String(messageEvent.getData(), StandardCharsets.UTF_8);
            String[] parts = payload.split("\\|", -1);
            // Ensure we have enough parts to avoid ArrayIndexOutOfBoundsException
            if (parts.length >= 6) {
                String id = parts[0];
                String status = parts[1];
                String category = parts[2];
                String description = parts[3];
                double latitude = 0.0;
                double longitude = 0.0;
                try {
                    latitude = Double.parseDouble(parts[4]);
                    longitude = Double.parseDouble(parts[5]);
                } catch (NumberFormatException ignored) {}
                Context context = getApplicationContext();
                List<Task> tasks = TaskStorage.loadTasks(context);
                boolean found = false;
                // Update the task if it exists, otherwise add it as a new task
                for (int i = 0; i < tasks.size(); i++) {
                    if (tasks.get(i).id.equals(id)) {
                        tasks.set(i, new Task(id, category, description, latitude, longitude, status));
                        found = true;
                        break;
                    }
                }
                // If the task was not found, add it as a new task
                if (!found) {
                    tasks.add(new Task(id, category, description, latitude, longitude, status));
                }
                TaskStorage.saveTasks(context, tasks);
            }
        }
    }
}


