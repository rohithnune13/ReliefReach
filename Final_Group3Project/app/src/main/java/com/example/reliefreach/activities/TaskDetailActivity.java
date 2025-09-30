package com.example.reliefreach.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.reliefreach.databinding.ActivityTaskDetailBinding;
import com.example.reliefreach.models.Task;
import com.example.reliefreach.utils.NotificationUtils;
import com.example.reliefreach.utils.TaskStorage;

import java.util.List;

/**
 * Activity that displays the details of a selected task
 * Contains action button to change task status
 * Allows navigation to the the task location using google maps API.
 */
public class TaskDetailActivity extends AppCompatActivity implements OnClickListener {

    // view-binding object
    private ActivityTaskDetailBinding binding;
    private Task task;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTaskDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Set toolbar as action bar and enable back navigation
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
		binding.toolbar.setNavigationOnClickListener(this);

        // Retrieve task data from shared preferences using task_id received from the
        // caller intent.
        String taskId = getIntent().getStringExtra("task_id");
        List<Task> tasks = TaskStorage.loadTasks(this);
        for (Task t : tasks) {
            if (t.getId().equals(taskId)) {
                task = t;
                break;
            }
        }

        // check for invalid task_id -> no task found.
        if (task == null) {
            Toast.makeText(this, getString(com.example.reliefreach.R.string.toast_task_not_found), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // if task is found then populate UI elements with task data.
        binding.tvCategory.setText(task.getCategory());
        binding.tvDescription.setText(task.getDescription());
        binding.tvLocation.setText(getString(com.example.reliefreach.R.string.lat_lng_format, task.getLatitude(), task.getLongitude()));
        binding.tvStatus.setText(getString(com.example.reliefreach.R.string.status_prefix) + task.getStatus());
        // check for buttons to be visible according to task status.
        updateButtonVisibility(task.getStatus());

        // Set up listeners
        binding.btnAccept.setOnClickListener(this);
        binding.btnComplete.setOnClickListener(this);
        binding.btnNavigate.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == binding.btnAccept.getId()) {
            updateStatus("Accepted");
            updateButtonVisibility("Accepted");
            goBackToVolunteerHomeActivity();

        } else if (id == binding.btnComplete.getId()) {
            updateStatus("Completed");
            updateButtonVisibility("Completed");
            goBackToVolunteerHomeActivity();
            // launch google navigation intent using the task latitude and longitude
        } else if (id == binding.btnNavigate.getId()) {
            String uri = "google.navigation:q=" + task.getLatitude() + "," + task.getLongitude();
            Intent navIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            navIntent.setPackage("com.google.android.apps.maps");
            try {
                startActivity(navIntent);
            } catch (Exception e) {
                Toast.makeText(this, getString(com.example.reliefreach.R.string.toast_google_maps_not_installed), Toast.LENGTH_SHORT).show();
            }
		} else {
			// Toolbar navigation or any unhandled click -> navigate back
			getOnBackPressedDispatcher().onBackPressed();
        }
    }

    // support back button for navigation
    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }

    // update task status.
    private void updateStatus(String status) {
        task.setStatus(status);
        TaskStorage.addTask(this, task); // Overwrite in SharedPreferences
        Toast.makeText(this, getString(com.example.reliefreach.R.string.toast_task_marked_as, status), Toast.LENGTH_SHORT).show();
    }

    // control button visibility based on task status
    private void updateButtonVisibility(String status) {
        if ("Pending".equalsIgnoreCase(status)) {
            binding.btnAccept.setVisibility(View.VISIBLE);
            binding.btnComplete.setVisibility(View.GONE);
            binding.btnNavigate.setVisibility(View.VISIBLE);
        } else if ("Accepted".equalsIgnoreCase(status)) {
            binding.btnAccept.setVisibility(View.GONE);
            binding.btnComplete.setVisibility(View.VISIBLE);
            binding.btnNavigate.setVisibility(View.VISIBLE);
        } else if ("Completed".equalsIgnoreCase(status)) {
            binding.btnAccept.setVisibility(View.GONE);
            binding.btnComplete.setVisibility(View.GONE);
            binding.btnNavigate.setVisibility(View.GONE);
        }else if ("Rejected".equalsIgnoreCase(status)) {
            binding.btnAccept.setVisibility(View.GONE);
            binding.btnComplete.setVisibility(View.GONE);
            binding.btnNavigate.setVisibility(View.GONE);
        }
    }

    // return to volunteer home activity
    private void goBackToVolunteerHomeActivity() {
        Intent intent = new Intent(TaskDetailActivity.this, VolunteerHomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }
}
