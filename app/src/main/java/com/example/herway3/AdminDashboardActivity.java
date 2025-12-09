package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class AdminDashboardActivity extends AppCompatActivity {

    View btnManageDrivers, btnTrackBooking;
    FloatingActionButton fabMenu, fabHelp, fabSafety, fabAbout, btnSignOutFab;
    View fabMenuLayout;
    boolean isOpen = false;

    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        auth = FirebaseAuth.getInstance();

        // ⭐ ربط العناصر مع XML
        btnManageDrivers = findViewById(R.id.btnManageDrivers);
        btnTrackBooking = findViewById(R.id.btnTrackBooking);
        View btnTrackBooking = findViewById(R.id.btnTrackBooking);

        // ⭐ الانتقالات الأساسية
        btnManageDrivers.setOnClickListener(v ->
                startActivity(new Intent(this, ViewDriversActivity.class))
        );

        if (btnTrackBooking != null) {
            btnTrackBooking.setOnClickListener(v ->
                    startActivity(new Intent(this, AdminTrackBookingActivity.class))
            );
        }

        // ⭐ الأزرار العائمة
        fabMenu = findViewById(R.id.fabMenu);
        fabHelp = findViewById(R.id.fabHelp);
        fabSafety = findViewById(R.id.fabSafety);
        fabAbout = findViewById(R.id.fabAbout);
        btnSignOutFab = findViewById(R.id.btnSignOutFab);
        fabMenuLayout = findViewById(R.id.fabMenuLayout);

        fabMenu.setOnClickListener(v -> {
            fabMenuLayout.setVisibility(isOpen ? View.GONE : View.VISIBLE);
            isOpen = !isOpen;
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

        btnSignOutFab.setOnClickListener(v -> {
            signOut();
        });
    }

    private void closeMenu() {
        fabMenuLayout.setVisibility(View.GONE);
        isOpen = false;
    }

    private void signOut() {
        if (auth != null) auth.signOut();
        Intent intent = new Intent(this, SplashActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
