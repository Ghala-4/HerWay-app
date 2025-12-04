package com.example.herway3;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class DriverDashboardActivity extends AppCompatActivity {

    Button btnViewBookings, btnTrackTrips;
    FloatingActionButton fabMenu, fabHelp, fabSafety, fabAbout;
    View fabMenuLayout;
    boolean isMenuOpen = false;

    FirebaseAuth auth;
    DatabaseReference driversRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_dashboard);

        auth = FirebaseAuth.getInstance();
        driversRef = FirebaseDatabase.getInstance().getReference("drivers");

        // التحقق من تسجيل الدخول
        if (auth.getCurrentUser() == null) {
            startActivity(new Intent(this, DriverSignInActivity.class));
            finish();
            return;
        }

        // التحقق من أن المستخدم سائق
        String uid = auth.getCurrentUser().getUid();
        driversRef.child(uid).get().addOnSuccessListener(snapshot -> {
            if (!snapshot.exists()) {
                Toast.makeText(this, "This account is not registered as a driver", Toast.LENGTH_LONG).show();
                auth.signOut();
                startActivity(new Intent(this, DriverSignInActivity.class));
                finish();
            }
        });

        btnViewBookings = findViewById(R.id.btnViewBookings);
        btnTrackTrips = findViewById(R.id.btnTrackTrips);

        fabMenu = findViewById(R.id.fabMenu);
        fabHelp = findViewById(R.id.fabHelp);
        fabSafety = findViewById(R.id.fabSafety);
        fabAbout = findViewById(R.id.fabAbout);
        fabMenuLayout = findViewById(R.id.fabMenuLayout);

        btnViewBookings.setOnClickListener(v ->
                startActivity(new Intent(this, TrackBookingActivity.class))
        );

        btnTrackTrips.setOnClickListener(v ->
                startActivity(new Intent(this, TrackTripActivity.class))
        );

        fabMenu.setOnClickListener(v -> {
            fabMenuLayout.setVisibility(isMenuOpen ? View.GONE : View.VISIBLE);
            isMenuOpen = !isMenuOpen;
        });

        fabHelp.setOnClickListener(v -> {
            startActivity(new Intent(this, HelpActivity.class));
            closeMenu();
        });

        fabSafety.setOnClickListener(v -> {
            startActivity(new Intent(this, SafetyActivity.class));
            closeMenu();
        });

        fabAbout.setOnClickListener(v -> {
            startActivity(new Intent(this, AboutApp.class));
            closeMenu();
        });
    }

    private void closeMenu() {
        fabMenuLayout.setVisibility(View.GONE);
        isMenuOpen = false;
    }

    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        // عند الضغط على زر الرجوع، تسجيل الخروج
        auth.signOut();
        startActivity(new Intent(this, DriverSignInActivity.class));
        finish();
    }
}
