package com.example.reliefreachwearapp.activities;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.wear.widget.ConfirmationOverlay;

import com.example.reliefreachwearapp.R;
import com.example.reliefreachwearapp.databinding.ActivityNavigationBinding;
import com.example.reliefreachwearapp.dataLayer.MessageSenderService;
import com.example.reliefreachwearapp.models.Task;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * activity that controls the navigation on the watch
 * also allows the volunteer to mark a task as complete.
 */

public class NavigationActivity extends AppCompatActivity implements View.OnClickListener {

    public static final String EXTRA_ID = "extra_id";
    public static final String EXTRA_LATITUDE = "extra_latitude";
    public static final String EXTRA_LONGITUDE = "extra_longitude";
    private static final int REQ_LOCATION = 2001;

    //view-binding object
    private ActivityNavigationBinding binding;
    private FusedLocationProviderClient fusedClient;
    private double destLat;
    private double destLng;
    private String taskId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNavigationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        taskId = getIntent().getStringExtra(EXTRA_ID);
        destLat = getIntent().getDoubleExtra(EXTRA_LATITUDE, 0.0);
        destLng = getIntent().getDoubleExtra(EXTRA_LONGITUDE, 0.0);

        fusedClient = LocationServices.getFusedLocationProviderClient(this);

        // set up click listeners,
        binding.btnComplete.setOnClickListener(this);
        // Hide complete button initially; will show only when ETA == 0 and arrived
        binding.btnComplete.setVisibility(View.GONE);
        // Show hint initially until conditions are met
        binding.tvCompleteHint.setVisibility(View.VISIBLE);

        //check for permissions
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQ_LOCATION);
        } else {
            startGuidance();
        }
    }

    @Override
    public void onClick(View v) {
        if (v == binding.btnComplete) {
            //send task decision data to the phone app using data layer API
            MessageSenderService.sendTaskDecision(this, taskId, "Completed");
            // update wear data store according to the new status
            persistCompletion(taskId);
            // confirmation activity after task completion
            new ConfirmationOverlay()
                    .setType(ConfirmationOverlay.SUCCESS_ANIMATION)
                    .setMessage(getString(R.string.app_name) + " — " + getString(R.string.completed))
                    .showOn(NavigationActivity.this);

            binding.getRoot().postDelayed(new Runnable() {
                @Override
                public void run() {
                    finish();
                }
            }, 1200);
        }
    }

    // update task status and store in shared preferences,
    private void persistCompletion(String id) {
        if (id == null) return;
        SharedPreferences prefs = getSharedPreferences("ReliefReachPrefs", MODE_PRIVATE);
        String json = prefs.getString("taskList", null);
        List<Task> tasks = new ArrayList<>();
        if (json != null) {
            try {
                Type listType = new TypeToken<ArrayList<Task>>() {}.getType();
                tasks = new Gson().fromJson(json, listType);
            } catch (Exception ignored) {}
        }
        boolean updated = false;
        for (int i = 0; i < tasks.size(); i++) {
            Task t = tasks.get(i);
            if (id.equals(t.id)) {
                tasks.set(i, new Task(
                        t.id, t.category, t.description, t.latitude, t.longitude, "Completed"));
                updated = true;
                break;
            }
        }
        // if task not found, add a new one
        List<Task> filtered = new ArrayList<>();
        for (Task t : tasks) {
            if (!"Completed".equalsIgnoreCase(t.status)) {
                filtered.add(t);
            }
        }
        prefs.edit().putString("taskList", new Gson().toJson(filtered)).apply();
    }

    // start navigation on watch
    private void startGuidance() {
        try {
            String uri = "google.navigation:q=" + destLat + "," + destLng;
            Intent navIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            navIntent.setPackage("com.google.android.apps.maps");
            startActivity(navIntent);
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.calculating_route), Toast.LENGTH_SHORT).show();
        }

        LocationRequest request = LocationRequest.create()
                .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                .setInterval(10_000);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        // request location updates from FusedLocationProviderClient
        fusedClient.requestLocationUpdates(request, new LocationCallback() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location loc = locationResult.getLastLocation();
                if (loc == null) return;
                double km = haversine(loc.getLatitude(), loc.getLongitude(), destLat, destLng);
                double hours = km / 5.0;
                int totalMinutes = (int) Math.floor(hours * 60);
                int hh = totalMinutes / 60;
                int mm = totalMinutes % 60;
                String etaHhMm = String.format(Locale.getDefault(), "%02d:%02d", hh, mm);
                binding.tvEta.setText(getString(R.string.eta_prefix) + etaHhMm);
                boolean arrived = km < 0.05;
                if (arrived) {
                    binding.tvDirections.setText(getString(R.string.you_have_arrived));
                } else {
                    binding.tvDirections.setText(getString(R.string.proceed_to_destination));
                }
                // Show Complete button only when ETA is 0 and volunteer has arrived
                if (totalMinutes == 0 && arrived) {
                    binding.btnComplete.setVisibility(View.VISIBLE);
                    binding.tvCompleteHint.setVisibility(View.GONE);
                } else {
                    binding.btnComplete.setVisibility(View.GONE);
                    binding.tvCompleteHint.setVisibility(View.VISIBLE);
                }
            }
        }, Looper.getMainLooper());
    }
    // calculate distance between two points using Haversine formula
    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;
        double dLat = Math.toRadians(lat2 - lat1), dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * (2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a)));
    }
    // handle permission result for location access
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOCATION && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startGuidance();
        }
    }
}
