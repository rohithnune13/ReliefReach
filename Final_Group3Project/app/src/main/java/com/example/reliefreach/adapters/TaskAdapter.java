package com.example.reliefreach.adapters;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reliefreach.R;
import com.example.reliefreach.activities.TaskDetailActivity;
import com.example.reliefreach.databinding.ItemPendingTaskBinding;
import com.example.reliefreach.models.Task;
import com.example.reliefreach.utils.TaskStorage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * TaskAdapter is a RecyclerView.Adapter implementation for displaying a list of Task objects
 */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private final List<Task> taskList;
    private final Context context;
    private final boolean isClickable;
    private final boolean shouldSort;
    private final boolean showDeleteForCompleted;
    // Constructor to initialize the adapter with context, task list, and flags for clickability and sorting
    public TaskAdapter(Context context, List<Task> tasks, boolean isClickable, boolean shouldSort) {
        this.context = context;
        this.taskList = new ArrayList<>(tasks);
        this.isClickable = isClickable;
        this.shouldSort = shouldSort;
        this.showDeleteForCompleted = true;

        if (shouldSort) sortTasksByStatus();
    }
    // Method to sort tasks by their status
    private void sortTasksByStatus() {
        taskList.sort(new Comparator<Task>() {
            @Override
            public int compare(Task t1, Task t2) {
                return getStatusPriority(t1.getStatus()) - getStatusPriority(t2.getStatus());
            }
        });
    }
    // Method to get the priority of a task status for sorting purposes
    private int getStatusPriority(String status) {
        switch (status.toLowerCase()) {
            case "pending": return 1;
            case "accepted": return 2;
            case "started": return 3;
            default: return 4;
        }
    }
    // Constructor to initialize the adapter with context, task list, flags for clickability, sorting, and delete visibility
    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPendingTaskBinding binding = ItemPendingTaskBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TaskViewHolder(binding);
    }
    // Method to bind data to the ViewHolder
    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.binding.tvCategory.setText(task.getCategory());
        holder.binding.tvDescription.setText(task.getDescription());
        styleStatusChip(holder.binding, task.getStatus());

        // Show delete icon only for Completed tasks
        if (showDeleteForCompleted && task.getStatus() != null && "Completed".equalsIgnoreCase(task.getStatus())) {
            holder.binding.btnDelete.setVisibility(View.VISIBLE);
            holder.binding.btnDelete.setOnClickListener(v -> {
                removeTask(task);
            });
        } else {
            holder.binding.btnDelete.setVisibility(View.GONE);
            holder.binding.btnDelete.setOnClickListener(null);
        }

        if (isClickable) {
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(context, TaskDetailActivity.class);
                    intent.putExtra("task_id", task.getId());
                    context.startActivity(intent);
                }
            });
        } else {
            holder.itemView.setOnClickListener(null); // No-op
        }
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    /**
     * ViewHolder class to hold item views.
     */
    public class TaskViewHolder extends RecyclerView.ViewHolder {
        ItemPendingTaskBinding binding;

        public TaskViewHolder(@NonNull ItemPendingTaskBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
    // Method to style the status chip based on the task status
    private void styleStatusChip(@NonNull ItemPendingTaskBinding binding, String status) {
        String s = status == null ? "" : status;
        binding.chipStatus.setText(s.isEmpty() ? binding.getRoot().getResources().getString(com.example.reliefreach.R.string.unknown) : s);
        int color;
        switch (s.toLowerCase()) {
            case "pending":
                color = context.getResources().getColor(R.color.status_pending);
                break;
            case "accepted":
                color = context.getResources().getColor(R.color.status_accepted);
                break;
            case "started":
                color = context.getResources().getColor(R.color.status_started);
                break;
            case "rejected":
                color = context.getResources().getColor(R.color.status_rejected);
                break;
            case "completed":
                color = context.getResources().getColor(R.color.status_completed);
                break;
            default:
                color = context.getResources().getColor(R.color.status_default);
        }
        binding.chipStatus.setChipBackgroundColor(ColorStateList.valueOf(0x1F000000 | (color & 0x00FFFFFF)));
        binding.chipStatus.setChipStrokeColor(ColorStateList.valueOf(color));
        binding.chipStatus.setTextColor(color);
    }

    /**
     * Removes task from list and persistent storage.
     */
    private void removeTask(@NonNull Task task) {
        // Remove from in-memory list and storage, and notify changes
        for (int i = 0; i < taskList.size(); i++) {
            if (taskList.get(i).getId().equals(task.getId())) {
                taskList.remove(i);
                notifyItemRemoved(i);
                break;
            }
        }
        try {
            TaskStorage.deleteTask(context.getApplicationContext(), task.getId());
        } catch (Exception ignored) {}
            Toast.makeText(context, context.getString(com.example.reliefreach.R.string.toast_deleted), Toast.LENGTH_SHORT).show();
    }
}