package com.example.reliefreachwearapp.dataLayer;

import android.content.Context;

import com.google.android.gms.wearable.MessageClient;
import com.google.android.gms.wearable.Wearable;

import java.nio.charset.StandardCharsets;

//to be renamed as sender
public final class MessageSenderService {
    private static final String PATH_TASK_DECISION = "/reliefreach/task_decision";

    public static void sendTaskDecision(Context context, String id, String decision) {
        if (id == null) return;
        String payload = id + "|" + decision;
        MessageClient client = Wearable.getMessageClient(context);
        // Get connected nodes and send the message to each node
        Wearable.getNodeClient(context).getConnectedNodes().addOnSuccessListener(nodes -> {
            for (com.google.android.gms.wearable.Node node : nodes) {
                client.sendMessage(node.getId(), PATH_TASK_DECISION, payload.getBytes(StandardCharsets.UTF_8));
            }
        });
    }
}


