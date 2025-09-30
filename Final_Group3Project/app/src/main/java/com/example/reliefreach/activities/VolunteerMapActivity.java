package com.example.reliefreach.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.reliefreach.databinding.ActivityVolunteerMapBinding;
import com.example.reliefreach.models.Task;
import com.example.reliefreach.utils.LocationHelper;
import com.example.reliefreach.utils.TaskStorage;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.List;

/**
 * Activity that represents the map view for a volunteer
 * Contains a google map view showing all added tasks
 * Tasks are color coded pins to allow easy interpretation
 * The map also supports filtering tasks by distance or category
 * Standard google map functionalities have been used to display markers and launch intents/
 */
public class VolunteerMapActivity extends AppCompatActivity implements
        OnMapReadyCallback,
        View.OnClickListener,
        AdapterView.OnItemSelectedListener,
        SeekBar.OnSeekBarChangeListener {

    // view-binding object
    private ActivityVolunteerMapBinding binding;
    // google map object
    private GoogleMap mMap;
    private List<Task> taskList;

    private boolean isDistanceFilterActive = false;
    private double currentLat = 0, currentLng = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityVolunteerMapBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Set toolbar as action bar and enable back navigation
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(this);

        // Load saved tasks
        taskList = TaskStorage.loadTasks(this);

        // Setup category Spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, com.example.reliefreach.R.array.task_categories_filter, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerCategory.setAdapter(adapter);
        binding.spinnerCategory.setSelection(0);

        // Set up listeners
        binding.spinnerCategory.setOnItemSelectedListener(this);
        binding.seekBarDistance.setOnSeekBarChangeListener(this);
        binding.btnResetFilters.setOnClickListener(this);

        // Get current location and initialize map
        LocationHelper.getCurrentLocation(this, new LocationHelper.LocationResultListener() {
            @Override
            public void onLocationReceived(android.location.Location location) {
                currentLat = location.getLatitude();
                currentLng = location.getLongitude();
                SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                        .findFragmentById(com.example.reliefreach.R.id.mapFragment);
                if (mapFragment != null) {
                    mapFragment.getMapAsync(VolunteerMapActivity.this);
                }
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        resetFilters();
    }

    // reset map filters.
    private void resetFilters() {
        binding.spinnerCategory.setSelection(0);
        binding.seekBarDistance.setProgress(5);
        binding.tvDistanceLabel.setText(getString(com.example.reliefreach.R.string._5_km));
        isDistanceFilterActive = false;
        renderFilteredMarkers();
    }

    // method to configure map and markers and
    // launch Task detail activity as an intent on clicking any marker
    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setOnInfoWindowClickListener(new GoogleMap.OnInfoWindowClickListener() {
            @Override
            public void onInfoWindowClick(@NonNull com.google.android.gms.maps.model.Marker marker) {
                String taskId = (String) marker.getTag();
                Intent intent = new Intent(VolunteerMapActivity.this, TaskDetailActivity.class);
                intent.putExtra("task_id", taskId);
                startActivity(intent);
            }
        });

        renderFilteredMarkers();
    }

    // apply filters on the map and render the matching markers only.
    private void renderFilteredMarkers() {
        if (mMap == null) return;

        mMap.clear();

        String selectedCategory = binding.spinnerCategory.getSelectedItem().toString();
        int maxDistance = Math.max(binding.seekBarDistance.getProgress(), 1);

        LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();
        boolean hasMarkers = false;

        for (Task task : taskList) {
            if (!"All".equalsIgnoreCase(selectedCategory) &&
                    !task.getCategory().equalsIgnoreCase(selectedCategory)) continue;

            double distance = haversine(currentLat, currentLng, task.getLatitude(), task.getLongitude());
            if (isDistanceFilterActive && distance > maxDistance) continue;

            LatLng location = new LatLng(task.getLatitude(), task.getLongitude());

            MarkerOptions markerOptions = new MarkerOptions()
                    .position(location)
                    .title(task.getCategory())
                    .snippet(task.getDescription());

            // Color-code based on status
            String status = task.getStatus().toLowerCase();
            if ("pending".equals(status)) {
                markerOptions.icon(com.google.android.gms.maps.model.BitmapDescriptorFactory.defaultMarker(
                        com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_ORANGE));
            } else if ("accepted".equals(status)) {
                markerOptions.icon(com.google.android.gms.maps.model.BitmapDescriptorFactory.defaultMarker(
                        com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_BLUE));
            } else {
                markerOptions.icon(com.google.android.gms.maps.model.BitmapDescriptorFactory.defaultMarker(
                        com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_GREEN));
            }

            mMap.addMarker(markerOptions).setTag(task.getId());
            boundsBuilder.include(location);
            hasMarkers = true;
        }

        if (hasMarkers) {
            mMap.setOnMapLoadedCallback(new GoogleMap.OnMapLoadedCallback() {
                @Override
                public void onMapLoaded() {
                    mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(boundsBuilder.build(), 100));
                }
            });
        }
    }

    // returns the straight-line distance over the Earth’s surface
    // for the two points using their respective coordinates.
    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // km
        double dLat = Math.toRadians(lat2 - lat1), dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * (2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a)));
    }

    @Override
    public void onClick(View v) {
        if (v == binding.btnResetFilters) {
            resetFilters();
        } else {
            // Toolbar navigation or any unhandled click -> navigate back
            getOnBackPressedDispatcher().onBackPressed();
        }
    }

    // AdapterView.OnItemSelectedListener
    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
        renderFilteredMarkers();
    }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {
        // No action needed
    }

    // SeekBar.OnSeekBarChangeListener
    @SuppressLint("SetTextI18n")
    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        int display = Math.max(progress, 1);
        binding.tvDistanceLabel.setText(display + getString(com.example.reliefreach.R.string.km_suffix));
        if (fromUser) {
            isDistanceFilterActive = true;
        }
        renderFilteredMarkers();
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
        // No action needed
    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
        // No action needed
    }
}
