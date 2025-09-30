package com.example.reliefreach.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.reliefreach.adapters.TaskAdapter;
import com.example.reliefreach.databinding.ActivityRequestStatusBinding;
import com.example.reliefreach.models.Task;
import com.example.reliefreach.utils.TaskStorage;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity that represents the help seeker's home view, and contains all the related methods.
 */
public class HelpSeekerHomeActivity extends AppCompatActivity implements View.OnClickListener {
    // view-binding object
    private ActivityRequestStatusBinding binding;
    private TaskAdapter adapter;
    private List<Task> allTasks = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRequestStatusBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Set toolbar as action bar and enable back navigation
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
		binding.toolbar.setNavigationOnClickListener(this);

        // Load tasks from storage and display them
        loadAndDisplayTasks();
        setupRecycler();
        setupFilters();
        // Set up listeners
        binding.btnPostNewRequest.setOnClickListener(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload tasks when returning to screen
        loadAndDisplayTasks();
    }

    private void loadAndDisplayTasks() {
        List<Task> taskList = TaskStorage.loadTasks(getApplicationContext());
        allTasks.clear();
        // Add all tasks to the list
        allTasks.addAll(taskList);
        // apply filters based on the selected value
        applyFilter(getCurrentFilter());
    }

    // set up recycler view
    private void setupRecycler() {
        adapter = new TaskAdapter(this, new ArrayList<Task>(), false, true);
        binding.recyclerView.setAdapter(adapter);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    // set up filters using view-binding object
    private void setupFilters() {
        binding.chipAllRequester.setOnClickListener(this);
        binding.chipPendingRequester.setOnClickListener(this);
        binding.chipAcceptedRequester.setOnClickListener(this);
        binding.chipStartedRequester.setOnClickListener(this);
        binding.chipRejectedRequester.setOnClickListener(this);
        binding.chipCompletedRequester.setOnClickListener(this);
    }

    // to check which of the filters is selected by the user.
    private String getCurrentFilter() {
        if (binding.chipPendingRequester.isChecked()) return "pending";
        if (binding.chipAcceptedRequester.isChecked()) return "accepted";
        if (binding.chipStartedRequester.isChecked()) return "started";
        if (binding.chipRejectedRequester.isChecked()) return "rejected";
        if (binding.chipCompletedRequester.isChecked()) return "completed";
        return "all";
    }

    // method to apply filters according to the user's selection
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
        adapter = new TaskAdapter(this, filtered, false, true);
        binding.recyclerView.setAdapter(adapter);
    }

    // onClick method to control filters and post new task button
    @Override
    public void onClick(View v) {
        if (v == binding.btnPostNewRequest) {
            // Navigate to post new request/Task
            startActivity(new Intent(this, PostTaskActivity.class));
        } else if (v == binding.chipAllRequester) {
            applyFilter("all");
        } else if (v == binding.chipPendingRequester) {
            applyFilter("pending");
        } else if (v == binding.chipAcceptedRequester) {
            applyFilter("accepted");
        } else if (v == binding.chipStartedRequester) {
            applyFilter("started");
        } else if (v == binding.chipRejectedRequester) {
            applyFilter("rejected");
        } else if (v == binding.chipCompletedRequester) {
			applyFilter("completed");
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
}
