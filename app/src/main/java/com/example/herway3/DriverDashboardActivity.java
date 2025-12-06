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
import com.google.firebase.firestore.FirebaseFirestore;

public class DriverDashboardActivity extends AppCompatActivity {

    Button btnViewBookings, btnTrackTrips;
    FloatingActionButton fabMenu, fabHelp, fabSafety, fabAbout, fabSignOut;
    View fabMenuLayout;
    boolean isMenuOpen = false;

    FirebaseAuth auth;
    FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_dashboard);

        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // التحقق من تسجيل الدخول
        if (auth.getCurrentUser() == null) {
            startActivity(new Intent(this, DriverSignInActivity.class));
            finish();
            return;
        }

        // التحقق من أن المستخدم سائق
        String uid = auth.getCurrentUser().getUid();
        firestore.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (!documentSnapshot.exists()) {
                        Toast.makeText(this, "This account is not registered as a driver", Toast.LENGTH_LONG).show();
                        auth.signOut();
                        startActivity(new Intent(this, DriverSignInActivity.class));
                        finish();
                    } else {
                        String role = documentSnapshot.getString("role");
                        if (!"driver".equals(role)) {
                            Toast.makeText(this, "This account is not registered as a driver", Toast.LENGTH_LONG).show();
                            auth.signOut();
                            startActivity(new Intent(this, DriverSignInActivity.class));
                            finish();
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error checking driver status: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });

        btnViewBookings = findViewById(R.id.btnViewBookings);
        btnTrackTrips = findViewById(R.id.btnTrackTrips);

        fabMenu = findViewById(R.id.fabMenu);
        fabHelp = findViewById(R.id.fabHelp);
        fabSafety = findViewById(R.id.fabSafety);
        fabAbout = findViewById(R.id.fabAbout);
        fabSignOut = findViewById(R.id.fabSignOut);
        fabMenuLayout = findViewById(R.id.fabMenuLayout);

        btnViewBookings.setOnClickListener(v ->
                startActivity(new Intent(this, DriverRequestsActivity.class))
        );

        btnTrackTrips.setOnClickListener(v -> {
            Intent intent = new Intent(this, PreviousRequestsActivity.class);
            intent.putExtra("userType", "driver");
            startActivity(intent);
        });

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

        fabSignOut.setOnClickListener(v -> {
            // تسجيل الخروج ثم الانتقال إلى صفحة Splash Screen
            auth.signOut();
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, SplashActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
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
