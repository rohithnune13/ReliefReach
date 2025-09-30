package com.example.reliefreachwearapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.reliefreachwearapp.models.Task;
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

    // write data to persistent store.
    public static void saveTasks(Context context, List<Task> tasks) {
        // Remove completed tasks before persisting to stay lean and match requirement
        List<Task> filtered = new ArrayList<>();
        for (Task t : tasks) {
            if (!"Completed".equalsIgnoreCase(t.status)) {
                filtered.add(t);
            }
        }
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_TASK_LIST, new Gson().toJson(filtered));
        editor.apply();
    }
}