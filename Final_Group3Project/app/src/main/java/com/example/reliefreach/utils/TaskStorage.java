package com.example.reliefreach.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.reliefreach.dataLayer.MessageSenderService;
import com.example.reliefreach.models.Task;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * class to control all data persistence methods for the app
 * stores and retrieves task data to and from the shared preferences.
 */
public class TaskStorage {

    // file name for data persistence
    private static final String PREF_NAME = "ReliefReachPrefs";
    // key for the task data
    private static final String KEY_TASK_LIST = "taskList";

    private static List<Task> taskList = new ArrayList<>();

    // load tasks from shared preferences.
    public static List<Task> loadTasks(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_TASK_LIST, null);
        if (json != null) {
            Type listType = new TypeToken<ArrayList<Task>>() {}.getType();
            taskList = new Gson().fromJson(json, listType);
        }
        return taskList;
    }

    // add new task to shared preferences
    // also checks if a task already exists and updates it instead.
    public static void addTask(Context context, Task task) {
        boolean taskExists = false;

        // Check if task already exists and update it
        for (Task t : taskList) {
            if (t.getId().equals(task.getId())) {
                taskList.set(taskList.indexOf(t), task);
                taskExists = true;
                break;
            }
        }

        // If the task doesn't exist, add a new task
        if (!taskExists) {
            taskList.add(task);
        }

        saveTasks(context);

        // Push update to Wear to keep SharedPreferences in sync.
        try {
            MessageSenderService.sendTaskUpdateToWear(
                    context.getApplicationContext(),
                    task.getId(),
                    task.getStatus() == null ? "" : task.getStatus(),
                    task.getCategory() == null ? "" : task.getCategory(),
                    task.getDescription() == null ? "" : task.getDescription(),
                    task.getLatitude(),
                    task.getLongitude()
            );
        } catch (Exception ignored) {}
    }

    // write data to persistent store.
    private static void saveTasks(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        String json = new Gson().toJson(taskList);
        editor.putString(KEY_TASK_LIST, json);
        editor.apply();
    }

    // delete task from shared preferences.
    public static void deleteTask(Context context, String taskId) {
        if (taskId == null) return;
        List<Task> updated = new ArrayList<>();
        for (Task t : taskList) {
            if (!taskId.equals(t.getId())) {
                updated.add(t);
            }
        }
        taskList = updated;
        saveTasks(context);
        // Let wear know the task is removed by sending a Completed status update
        try {
            MessageSenderService.sendTaskUpdateToWear(
                    context.getApplicationContext(),
                    taskId,
                    "Completed",
                    "",
                    "",
                    0.0,
                    0.0
            );
        } catch (Exception ignored) {}
    }
}