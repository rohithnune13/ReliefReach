package com.example.reliefreach.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.reliefreach.databinding.ActivityPostTaskBinding;
import com.example.reliefreach.models.Task;
import com.example.reliefreach.utils.LocationHelper;
import com.example.reliefreach.utils.TaskStorage;
import com.example.reliefreach.utils.NotificationUtils;
import com.example.reliefreach.dataLayer.MessageSenderService;

import java.util.Locale;
import java.util.UUID;
import java.util.List;

/**
 * Activity that controls the process of posting a new task/request by a help seeker
 * The class contains all the necessary methods for the operation
 * Stores task data into the SharedPreferences of the phone for data persistence
 * Sends task data to the wear module using the Data Layer API to keep both data
 * stores synced at all times.
 */
public class PostTaskActivity extends AppCompatActivity implements View.OnClickListener {

    // view-binding object
    private ActivityPostTaskBinding binding;
    private double latitude = 0;
    private double longitude = 0;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPostTaskBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        // Set toolbar as action bar and enable back navigation
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
		binding.toolbar.setNavigationOnClickListener(this);
        // Fetch current location for the device
        LocationHelper.getCurrentLocation(this, location -> {
            latitude = location.getLatitude();
            longitude = location.getLongitude();
            binding.tvLocation.setText(getString(com.example.reliefreach.R.string.lat_lng_format, latitude, longitude));
        });
        // Set up listener
        binding.btnSubmit.setOnClickListener(this);
    }

    /**
     * onClick method bound to the submit button
     * performs all necessary validations for the inputs
     * stores task data into SharedPreferences on the phone
     * sends task data to the wear module.
     * @param v - current View
     */
    @Override
    public void onClick(View v) {
		if (v == binding.btnSubmit) {
            String category = binding.spinnerCategory.getSelectedItem().toString();
            String description = binding.etDescription.getText().toString();
            String addressText = binding.etAddress.getText().toString().trim();

            // If address entered, geocode to coordinates
            if (!addressText.isEmpty()) {
                try {
                    Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                    List<Address> results = geocoder.getFromLocationName(addressText, 1);
                    if (results == null || results.isEmpty()) {
                        Toast.makeText(this, getString(com.example.reliefreach.R.string.toast_address_not_found), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Address address = results.get(0);
                    latitude = address.getLatitude();
                    longitude = address.getLongitude();
                    binding.tvLocation.setText(getString(com.example.reliefreach.R.string.address_with_lat_lng, addressText, latitude, longitude));
                } catch (Exception e) {
                    Toast.makeText(this, getString(com.example.reliefreach.R.string.toast_failed_geocode), Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            // check for empty task description
            if (description.isEmpty()) {
                binding.etDescription.setError(getString(com.example.reliefreach.R.string.error_description_required));
                return;
            }

            // to generate a random unique ID  for each task.
            String id = UUID.randomUUID().toString();
            // create a new Task object using the data received as input
            Task task = new Task(
                    id,
                    category,
                    description,
                    latitude,
                    longitude,
                    "Pending",  // Initially, all tasks are "Pending"
                    "User",      // The user who posted the task
                    null         // No volunteer assigned initially
            );

            // Save the task to shared preferences.
            TaskStorage.addTask(getApplicationContext(), task);
            // show task added notification on phone app.
            NotificationUtils.showNewRequestNotification(getApplicationContext(), id, category, description);
            // send task data to wear module
            MessageSenderService.sendNewRequestToWear(getApplicationContext(), id, category, description, latitude, longitude);
            Toast.makeText(this, getString(com.example.reliefreach.R.string.toast_request_submitted), Toast.LENGTH_SHORT).show();
            // Redirect to task status list
            startActivity(new Intent(this, HelpSeekerHomeActivity.class));
			finish();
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
