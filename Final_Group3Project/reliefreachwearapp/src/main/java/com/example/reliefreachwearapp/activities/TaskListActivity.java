package com.example.reliefreachwearapp.activities;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.wear.widget.WearableLinearLayoutManager;
import androidx.wear.widget.WearableRecyclerView;

import com.example.reliefreachwearapp.databinding.ActivityTaskListBinding;
import com.example.reliefreachwearapp.databinding.ItemWearTaskBinding;
import com.example.reliefreachwearapp.models.Task;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.List;

/**
 * Displays the list of tasks on the WearOS device.
 * Only tasks with status "Pending", "Accepted", or "Started" are shown.
 */
public class TaskListActivity extends AppCompatActivity {

    // SharedPreferences keys for persisting task list
    private static final String PREF_NAME = "ReliefReachPrefs";
    private static final String KEY_TASK_LIST = "taskList";

    private ActivityTaskListBinding binding;
    private final List<Task> displayTasks = new ArrayList<>(); // filtered list for UI

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTaskListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // WearableRecyclerView setup
        binding.recycler.setEdgeItemsCenteringEnabled(true);
        binding.recycler.setHasFixedSize(true);
        binding.recycler.setCircularScrollingGestureEnabled(true);
        binding.recycler.setScrollDegreesPerScreen(90f);

        // Custom layout manager for smooth scaling effect
        binding.recycler.setLayoutManager(
                new WearableLinearLayoutManager(
                        this,
                        new WearableLinearLayoutManager.LayoutCallback() {
                            @Override
                            public void onLayoutFinished(@NonNull View child, @NonNull RecyclerView parent) {
                                float centerOffset = (float) child.getHeight() / 2.0f / (float) parent.getHeight();
                                float yRelativeToCenterOffset = (child.getY() / parent.getHeight()) + centerOffset;

                                // Scale between 0.94 and 1.0 based on distance from center
                                float scale = 1.0f - (Math.abs(0.5f - yRelativeToCenterOffset) * 0.12f);
                                child.setScaleX(scale);
                                child.setScaleY(scale);

                                // Slight fade for off-center items
                                child.setAlpha(0.85f + (scale - 0.94f) * 1.5f);
                            }
                        }
                )
        );

        binding.recycler.setAdapter(new TaskAdapter());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    /**
     * Loads tasks from storage, filters them, and updates UI.
     */
    @SuppressLint("NotifyDataSetChanged")
    private void loadTasks() {
        List<Task> allTasks = loadAllTasks(this);
        displayTasks.clear();

        // Filter: show only Pending, Accepted, or Started tasks
        for (Task task : allTasks) {
            String status = task.status == null ? "" : task.status;
            if ("Pending".equalsIgnoreCase(status) ||
                    "Accepted".equalsIgnoreCase(status) ||
                    "Started".equalsIgnoreCase(status)) {
                displayTasks.add(task);
            }
        }

        RecyclerView.Adapter<?> adapter = binding.recycler.getAdapter();
        if (adapter != null) adapter.notifyDataSetChanged();

        // Show empty view if no tasks
        binding.empty.setVisibility(displayTasks.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /**
     * Reads all tasks stored in SharedPreferences.
     */
    private static List<Task> loadAllTasks(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_TASK_LIST, null);
        if (json == null) return new ArrayList<>();
        try {
            java.lang.reflect.Type listType = new TypeToken<ArrayList<Task>>() {}.getType();
            return new Gson().fromJson(json, listType);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    /**
     * Adapter for displaying tasks in the wearable list.
     */
    private class TaskAdapter extends RecyclerView.Adapter<TaskViewHolder> {
        @NonNull
        @Override
        public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemWearTaskBinding itemBinding =
                    ItemWearTaskBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new TaskViewHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
            Task task = displayTasks.get(position);
            holder.binding.tvTitle.setText(task.category);
            holder.binding.tvSubtitle.setText(task.description);
            holder.binding.tvStatus.setText(task.status);

            // On click: open TaskDetailActivity
            holder.itemView.setOnClickListener(v ->
                    TaskDetailActivity.start(
                            TaskListActivity.this,
                            task.id,
                            task.category,
                            task.description,
                            task.latitude,
                            task.longitude
                    )
            );
        }

        @Override
        public int getItemCount() {
            return displayTasks.size();
        }
    }

    /**
     * ViewHolder for wearable task items.
     */
    private static class TaskViewHolder extends WearableRecyclerView.ViewHolder {
        final ItemWearTaskBinding binding;
        TaskViewHolder(ItemWearTaskBinding b) {
            super(b.getRoot());
            this.binding = b;
        }
    }

}
