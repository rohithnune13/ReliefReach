package com.example.reliefreach.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.reliefreach.databinding.ActivityMainBinding;
import com.example.reliefreach.utils.NotificationUtils;

/**
 * Main activity class for the phone app.
 */
public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    //view-binding object
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        // create notification channel
        NotificationUtils.createNotificationChannels(this);
        // ask for permission before posting notifications.
        NotificationUtils.requestNotificationPermissionIfNeeded(this);
        // Set up listeners
        binding.btnHelpSeeker.setOnClickListener(this);
        binding.btnVolunteer.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        if (v == binding.btnHelpSeeker) {
            // launch help seeker home activity
            startActivity(new Intent(this, HelpSeekerHomeActivity.class));
        } else if (v == binding.btnVolunteer) {
            // launch volunteer home activity
            startActivity(new Intent(this, VolunteerHomeActivity.class));
        }
    }

}
