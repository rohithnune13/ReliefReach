package com.example.reliefreach.utils;

import android.app.Activity;
import android.content.Context;
import android.location.Location;
import android.Manifest;
import android.content.pm.PackageManager;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

/**
 * class to fetch the current location of the device
 */
public class LocationHelper {

    private static final int PERMISSION_REQUEST_CODE = 1;
    // Method to get the current location of the device
    public static void getCurrentLocation(Context context, final LocationResultListener callback) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions((Activity) context, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, PERMISSION_REQUEST_CODE);
            return;
        }
        // If permission is granted, proceed to get the location
        FusedLocationProviderClient client = LocationServices.getFusedLocationProviderClient(context);
        // Create a location request with high accuracy
        LocationRequest request = LocationRequest.create().setPriority(Priority.PRIORITY_HIGH_ACCURACY).setInterval(10000);

        LocationCallback locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                if (locationResult.getLastLocation() != null) {
                    callback.onLocationReceived(locationResult.getLastLocation());
                    client.removeLocationUpdates(this);
                }
            }
        };
        // Request location updates
        client.requestLocationUpdates(request, locationCallback, null);
    }
    // Interface to handle the location result
    public interface LocationResultListener {
        void onLocationReceived(Location location);
    }
}