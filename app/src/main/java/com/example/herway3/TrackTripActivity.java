package com.example.herway3;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class TrackTripActivity extends AppCompatActivity {

    TextView tvCurrentStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_track_trip);

        tvCurrentStatus = findViewById(R.id.tvTripStatus);

        tvCurrentStatus.setText("Trip Status: On The Way");
    }
}
