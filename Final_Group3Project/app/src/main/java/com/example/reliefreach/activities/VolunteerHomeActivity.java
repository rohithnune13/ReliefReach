package com.example.reliefreach.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.reliefreach.adapters.TaskAdapter;
import com.example.reliefreach.databinding.ActivityVolunteerHomeBinding;
import com.example.reliefreach.models.Task;
import com.example.reliefreach.utils.TaskStorage;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity that represents the volunteer's home view, and contains all the related methods.
 */
public class VolunteerHomeActivity extends AppCompatActivity implements View.OnClickListener {

    // view-binding object
    private ActivityVolunteerHomeBinding binding;
    private final List<Task> allTasks = new ArrayList<>();
    private TaskAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityVolunteerHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
		// Set toolbar as action bar and enable back navigation
		setSupportActionBar(binding.toolbar);
		if (getSupportActionBar() != null) {
			getSupportActionBar().setDisplayHomeAsUpEnabled(true);
		}
		binding.toolbar.setNavigationOnClickListener(this);
        // Load tasks from storage and display them
        setupRecycler();
        setupFilters();
        loadAndDisplayTasks();

        // set up listener
        binding.btnViewMap.setOnClickListener(this);
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload tasks when returning to screen
        loadAndDisplayTasks();
    }

    private void loadAndDisplayTasks() {
        List<Task> taskList = TaskStorage.loadTasks(this);
        allTasks.clear();
        // Add all tasks to the list
        allTasks.addAll(taskList);
        // apply filters based on the selected value
        applyFilter(getCurrentFilter());
    }

    // set up recycler view
    private void setupRecycler() {
        adapter = new TaskAdapter(this, new ArrayList<>(), true, true);
        binding.recyclerPendingTasks.setAdapter(adapter);
        binding.recyclerPendingTasks.setLayoutManager(new LinearLayoutManager(this));
    }

    // set up filters using view-binding object
    private void setupFilters() {
        binding.chipAll.setOnClickListener(this);
        binding.chipPending.setOnClickListener(this);
        binding.chipAccepted.setOnClickListener(this);
        binding.chipStarted.setOnClickListener(this);
        binding.chipRejected.setOnClickListener(this);
        binding.chipCompleted.setOnClickListener(this);
    }

    // to check which of the filters is selected by the user.
    private String getCurrentFilter() {
        if (binding.chipPending.isChecked()) return "pending";
        if (binding.chipAccepted.isChecked()) return "accepted";
        if (binding.chipStarted.isChecked()) return "started";
        if (binding.chipRejected.isChecked()) return "rejected";
        if (binding.chipCompleted.isChecked()) return "completed";
        return "all";
    }

    // method to apply filters according to the volunteer's selection
    // and generate the filtered list for the adapter.
    private void applyFilter(String filter) {
        List<Task> filtered = new ArrayList<>();
        for (Task t : allTasks) {
            String status = t.getStatus() == null ? "" : t.getStatus();
            if ("pending".equals(filter) && "Pending".equalsIgnoreCase(status)) {
                filtered.add(t);
            } else if ("accepted".equals(filter) && "Accepted".equalsIgnoreCase(status)) {
                filtered.add(t);
            } else if ("started".equals(filter) && "Started".equalsIgnoreCase(status)) {
                filtered.add(t);
            } else if ("rejected".equals(filter) && "Rejected".equalsIgnoreCase(status)) {
                filtered.add(t);
            } else if ("completed".equals(filter) && "Completed".equalsIgnoreCase(status)) {
                filtered.add(t);
            } else if ("all".equals(filter)) {
                filtered.add(t);
            }
        }
        adapter = new TaskAdapter(this, filtered, true, true);
        binding.recyclerPendingTasks.setAdapter(adapter);
    }

    // onClick method to control filters and launch map activity
    @Override
    public void onClick(View v) {
        if (v == binding.chipAll) {
            applyFilter("all");
        } else if (v == binding.chipPending) {
            applyFilter("pending");
        } else if (v == binding.chipAccepted) {
            applyFilter("accepted");
        } else if (v == binding.chipStarted) {
            applyFilter("started");
        } else if (v == binding.chipRejected) {
            applyFilter("rejected");
        } else if (v == binding.chipCompleted) {
            applyFilter("completed");
        } else if (v == binding.btnViewMap) {
            // Navigate to the volunteer map activity
            startActivity(new Intent(VolunteerHomeActivity.this, VolunteerMapActivity.class));
		} else {
			// Toolbar navigation or any unhandled click -> navigate back
			getOnBackPressedDispatcher().onBackPressed();
        }
    }
}
