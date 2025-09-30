package com.example.reliefreach.dataLayer;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Tasks;
import com.google.android.gms.wearable.MessageClient;
import com.google.android.gms.wearable.Node;
import com.google.android.gms.wearable.NodeClient;
import com.google.android.gms.wearable.Wearable;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * class that controls the process of sending task data from the phone to the wear module
 * use the Data Layer API to find active nodes, and send the message to the specified path
 */
public final class MessageSenderService {
    // Tag for logging
    private static final String TAG = "MessageSenderService";
    // Paths for different message types
    private static final String PATH_NEW_REQUEST = "/reliefreach/new_request";
    // Path for task updates
    private static final String PATH_TASK_UPDATE = "/reliefreach/task_update";

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    // send data to wear module when a task is added.
    public static void sendNewRequestToWear(@NonNull Context context, @NonNull String id, @NonNull String category, @NonNull String description, double latitude, double longitude) {
        //generate payload as string
        final String payload = id + "|" + category + "|" + description + "|" + latitude + "|" + longitude;
        EXECUTOR.execute(() -> {
            try {
                // find active nodes
                NodeClient nodeClient = Wearable.getNodeClient(context);
                List<Node> nodes = Tasks.await(nodeClient.getConnectedNodes());
                if (nodes == null || nodes.isEmpty()) {
                    Log.d(TAG, "No connected wear nodes; skipping message.");
                    return;
                }
                // generate message data
                MessageClient messageClient = Wearable.getMessageClient(context);
                byte[] data = payload.getBytes(StandardCharsets.UTF_8);
                // send data to the the specified path
                for (Node node : nodes) {
                    messageClient.sendMessage(node.getId(), PATH_NEW_REQUEST, data)
                            .addOnSuccessListener(new OnSuccessListener<Integer>() {
                                @Override
                                public void onSuccess(Integer integer) {
                                    Log.d(TAG, "Sent new request message to wear");
                                }
                            })
                            .addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    Log.w(TAG, "Failed to send message to wear", e);
                                }
                            });
                }
            } catch (Exception e) {
                Log.w(TAG, "Error while sending wear message", e);
            }
        });
    }

    // send data to wear module when a task is updated on the phone,
    public static void sendTaskUpdateToWear(@NonNull Context context,
                                            @NonNull String id,
                                            @NonNull String status,
                                            @NonNull String category,
                                            @NonNull String description,
                                            double latitude,
                                            double longitude) {
        final String payload = id + "|" + status + "|" + category + "|" + description + "|" + latitude + "|" + longitude;
        EXECUTOR.execute(() -> {
            try {
                NodeClient nodeClient = Wearable.getNodeClient(context);
                List<Node> nodes = Tasks.await(nodeClient.getConnectedNodes());
                if (nodes == null || nodes.isEmpty()) {
                    Log.d(TAG, "No connected wear nodes; skipping task update.");
                    return;
                }
                // messageClient to send the task update
                // to maintain the same data across devices
                MessageClient messageClient = Wearable.getMessageClient(context);
                byte[] data = payload.getBytes(StandardCharsets.UTF_8);
                for (Node node : nodes) {
                    messageClient.sendMessage(node.getId(), PATH_TASK_UPDATE, data);
                }
            } catch (Exception e) {
                Log.w(TAG, "Error while sending task update to wear", e);
            }
        });
    }
}


