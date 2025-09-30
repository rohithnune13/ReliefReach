package com.example.reliefreachwearapp.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.reliefreachwearapp.R;
import com.example.reliefreachwearapp.databinding.ActivityMainBinding;
import com.example.reliefreachwearapp.utils.NotificationUtils;

/**
 * Main activity class for the wear app.
 */
public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    // view-binding object
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Notification setup
        NotificationUtils.createNotificationChannels(this);
        NotificationUtils.requestNotificationPermissionIfNeeded(this);

        // Set up listeners
        binding.btnListTasks.setOnClickListener(this);
        binding.btnSos.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                vibrateWatch(getApplicationContext());
                Toast.makeText(MainActivity.this, getString(R.string.sos_toast), Toast.LENGTH_SHORT).show();
                return true;
            }
        });
    }

    private void vibrateWatch(Context context) {
        Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        if(vibrator != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                VibrationEffect effect = VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE);
                Log.i("Vibrator","Vibrator activated");
                vibrator.vibrate(effect);
            } else {
                vibrator.vibrate(500);
            }
        }
    }

    @Override
    public void onClick(View v) {
        if (v == binding.btnListTasks) {
            // launch task list activity.
            startActivity(new Intent(MainActivity.this, TaskListActivity.class));
        }
    }
}
