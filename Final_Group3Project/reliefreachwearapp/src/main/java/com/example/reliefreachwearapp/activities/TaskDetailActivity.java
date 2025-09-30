package com.example.reliefreachwearapp.activities;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.reliefreachwearapp.databinding.ActivityTaskDetailBinding;
import com.example.reliefreachwearapp.models.Task;
import com.google.android.gms.wearable.MessageClient;
import com.google.android.gms.wearable.Wearable;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * class that displays the individual task detail from the notification
 * also send data back to the phone using the data layer API
 */
public class TaskDetailActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String EXTRA_ID = "extra_id";
    private static final String EXTRA_CATEGORY = "extra_category";
    private static final String EXTRA_DESCRIPTION = "extra_description";
    private static final String EXTRA_LATITUDE = "extra_latitude";
    private static final String EXTRA_LONGITUDE = "extra_longitude";
    private static final String PATH_TASK_DECISION = "/reliefreach/task_decision";

    // SharedPreferences keys for persisting task list
    private static final String PREF_NAME = "ReliefReachPrefs";
    private static final String KEY_TASK_LIST = "taskList";

    private ActivityTaskDetailBinding binding;

    private String id;
    private String category;
    private String description;
    private double latitude;
    private double longitude;
    // Static method to start this activity with task details
    @SuppressLint("WearRecents")
    public static void start(Context context, String id, String category, String description, double latitude, double longitude) {
        Intent i = new Intent(context, TaskDetailActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        i.putExtra(EXTRA_ID, id);
        i.putExtra(EXTRA_CATEGORY, category);
        i.putExtra(EXTRA_DESCRIPTION, description);
        i.putExtra(EXTRA_LATITUDE, latitude);
        i.putExtra(EXTRA_LONGITUDE, longitude);
        context.startActivity(i);
    }
    // onCreate method to initialize the activity
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTaskDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        // Check for location permission
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1001);
        }
        // Retrieve task details from intent extras
        id = getIntent().getStringExtra(EXTRA_ID);
        category = getIntent().getStringExtra(EXTRA_CATEGORY);
        description = getIntent().getStringExtra(EXTRA_DESCRIPTION);
        latitude = getIntent().getDoubleExtra(EXTRA_LATITUDE, 0.0);
        longitude = getIntent().getDoubleExtra(EXTRA_LONGITUDE, 0.0);

        binding.tvTitle.setText(category);
        binding.tvDescription.setText(description);
        // Set the location text
        String initialStatus = null;
        List<Task> savedTasks = loadTasks();
        for (Task t : savedTasks) {
            if (id != null && id.equals(t.id)) {
                initialStatus = t.status;
                break;
            }
        }
        // If the task is not found, we assume it's a new task
        if (initialStatus != null) {
            if ("Accepted".equalsIgnoreCase(initialStatus) || "Started".equalsIgnoreCase(initialStatus)) {
                binding.btnAccept.setVisibility(View.GONE);
                binding.btnReject.setVisibility(View.GONE);
                binding.btnStartNavigation.setVisibility(View.VISIBLE);
            } else if ("Rejected".equalsIgnoreCase(initialStatus) || "Completed".equalsIgnoreCase(initialStatus)) {
                binding.btnAccept.setVisibility(View.GONE);
                binding.btnReject.setVisibility(View.GONE);
                binding.btnStartNavigation.setVisibility(View.GONE);
            }
        }

        // Set click listeners
        binding.btnAccept.setOnClickListener(this);
        binding.btnReject.setOnClickListener(this);
        binding.btnStartNavigation.setOnClickListener(this);
    }
    // onClick method to handle button clicks
    @Override
    public void onClick(View v) {
        if (v == binding.btnAccept) {
            sendDecision(id, "Accepted");
            updateLocalTask(id, category, description, latitude, longitude, "Accepted");
            binding.btnAccept.setVisibility(View.GONE);
            binding.btnReject.setVisibility(View.GONE);
            binding.btnStartNavigation.setVisibility(View.VISIBLE);
        // Update the local task status to Accepted
        } else if (v == binding.btnReject) {
            sendDecision(id, "Rejected");
            updateLocalTask(id, category, description, latitude, longitude, "Rejected");
            finish();
        // Update the local task status to Rejected
        } else if (v == binding.btnStartNavigation) {
            sendDecision(id, "Started");
            Intent nav = new Intent(TaskDetailActivity.this, NavigationActivity.class)
                    .putExtra(NavigationActivity.EXTRA_ID, id)
                    .putExtra(NavigationActivity.EXTRA_LATITUDE, latitude)
                    .putExtra(NavigationActivity.EXTRA_LONGITUDE, longitude);
            startActivity(nav);
        }
    }
    // onResume method to check the current task status
    @Override
    protected void onResume() {
        super.onResume();
        String currentStatus = null;
        List<Task> savedTasks = loadTasks();
        for (Task t : savedTasks) {
            if (id != null && id.equals(t.id)) {
                currentStatus = t.status;
                break;
            }
        }
        // If the task is not found, we assume it's a new task
        if (currentStatus == null) {
            finish();
            return;
        }
        // Update the UI based on the current task status
        if ("Completed".equalsIgnoreCase(currentStatus) || "Rejected".equalsIgnoreCase(currentStatus)) {
            finish();
            return;
        }
        // Update the visibility of buttons based on the task status
        if ("Accepted".equalsIgnoreCase(currentStatus) || "Started".equalsIgnoreCase(currentStatus)) {
            binding.btnAccept.setVisibility(View.GONE);
            binding.btnReject.setVisibility(View.GONE);
            binding.btnStartNavigation.setVisibility(View.VISIBLE);
        } else {
            binding.btnAccept.setVisibility(View.VISIBLE);
            binding.btnReject.setVisibility(View.VISIBLE);
            binding.btnStartNavigation.setVisibility(View.GONE);
        }
    }
    // Method to send the decision back to the phone using the Data Layer API
    private void sendDecision(String id, String decision) {
        if (id == null) return;
        String payload = id + "|" + decision;
        MessageClient client = Wearable.getMessageClient(this);
        Wearable.getNodeClient(this).getConnectedNodes().addOnSuccessListener(nodes -> {
            for (com.google.android.gms.wearable.Node node : nodes) {
                client.sendMessage(node.getId(), PATH_TASK_DECISION, payload.getBytes(StandardCharsets.UTF_8));
            }
        });
    }
    // Method to update the local task list in SharedPreferences
    private void updateLocalTask(String id, String category, String description, double latitude, double longitude, String status) {
        if (id == null) return;
        List<Task> tasks = loadTasks();
        boolean updated = false;
        for (int i = 0; i < tasks.size(); i++) {
            if (id.equals(tasks.get(i).id)) {
                tasks.set(i, new Task(id, category, description, latitude, longitude, status));
                updated = true;
                break;
            }
        }
        if (!updated) {
            tasks.add(new Task(id, category, description, latitude, longitude, status));
        }
        saveTasks(tasks);
    }
    // Method to load the task list from SharedPreferences
    private List<Task> loadTasks() {
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_TASK_LIST, null);
        if (json == null) return new ArrayList<>();
        try {
            java.lang.reflect.Type listType = new TypeToken<ArrayList<Task>>() {}.getType();
            return new Gson().fromJson(json, listType);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
    // Method to save the task list to SharedPreferences
    private void saveTasks(List<Task> tasks) {
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_TASK_LIST, new Gson().toJson(tasks)).apply();
    }
}
