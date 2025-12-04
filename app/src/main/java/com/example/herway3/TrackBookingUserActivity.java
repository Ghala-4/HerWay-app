package com.example.herway3;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

public class TrackBookingUserActivity extends AppCompatActivity {

    private TextView trackingStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_track_booking_user);

        ImageButton btnBack = findViewById(R.id.btnBackTrack);
        trackingStatus = findViewById(R.id.tvTrackingStatus);

        // زر الرجوع
        btnBack.setOnClickListener(v -> onBackPressed());

        // رسالة مبدئية
        trackingStatus.setText("Tracking your ride in real-time...\nPlease wait while we connect to your driver.");

        
    }
}


