package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;

public class UserDashboardActivity extends AppCompatActivity {

    Button btnBook, btnTrack, btnRate, btnTrackYour;
    FloatingActionButton fabMenu, fabHelp, fabSafety, fabAbout, fabSignOut;
    View fabMenuLayout;
    boolean isOpen = false;

    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        auth = FirebaseAuth.getInstance();

        // التحقق من تسجيل الدخول
        if (auth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // إظهار Snackbar عند تسجيل الدخول
        Intent intent = getIntent();
        if (intent != null && intent.getBooleanExtra("showLoginSuccess", false)) {
            View rootView = findViewById(android.R.id.content);
            Snackbar.make(rootView, "Login successful", Snackbar.LENGTH_SHORT).show();
        }

        btnBook = findViewById(R.id.btnBook);
        btnTrack = findViewById(R.id.btnTrack);
        btnRate = findViewById(R.id.btnRate);
        btnTrackYour = findViewById(R.id.btnTrackYour);

        btnBook.setOnClickListener(v ->
                startActivity(new Intent(UserDashboardActivity.this, SubscriptionActivity.class))
        );

        btnTrack.setOnClickListener(v ->
                startActivity(new Intent(UserDashboardActivity.this, TrackBookingActivity.class))
        );

        btnRate.setOnClickListener(v ->
                startActivity(new Intent(UserDashboardActivity.this, RateDriverActivity.class))
        );
        btnTrackYour.setOnClickListener(v ->
                startActivity(new Intent(UserDashboardActivity.this, TrackBookingUserActivity.class))
        );


        fabMenu = findViewById(R.id.fabMenu);
        fabHelp = findViewById(R.id.fabHelp);
        fabSafety = findViewById(R.id.fabSafety);
        fabAbout = findViewById(R.id.fabAbout);
        fabSignOut = findViewById(R.id.fabSignOut);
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

        fabSignOut.setOnClickListener(v -> {
            signOut();
        });
    }

    private void signOut() {
        auth.signOut();
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    private void closeMenu() {
        fabMenuLayout.setVisibility(View.GONE);
        isOpen = false;
    }

    @Override
    public void onBackPressed() {
        // عند الضغط على زر الرجوع، تسجيل الخروج
        auth.signOut();
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
