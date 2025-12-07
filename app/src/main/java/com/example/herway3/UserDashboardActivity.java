package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;

public class UserDashboardActivity extends AppCompatActivity {

    View btnBook, btnTrack, btnRate, btnTrackYour, btnPreviousRequests, btnPendingRequests, btnAllRequests;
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
        btnPreviousRequests = findViewById(R.id.btnPreviousRequests);
        btnPendingRequests = findViewById(R.id.btnPendingRequests);
        btnAllRequests = findViewById(R.id.btnAllRequests);

        btnBook.setOnClickListener(v ->
                startActivity(new Intent(UserDashboardActivity.this, SubscriptionActivity.class))
        );

        btnTrack.setOnClickListener(v ->
                startActivity(new Intent(UserDashboardActivity.this, SelectBookingToTrackActivity.class))
        );

        btnRate.setOnClickListener(v ->
                startActivity(new Intent(UserDashboardActivity.this, SelectDriverActivity.class))
        );
        
        btnTrackYour.setOnClickListener(v ->
                startActivity(new Intent(UserDashboardActivity.this, TrackBookingUserActivity.class))
        );

        btnPreviousRequests.setOnClickListener(v -> {
            Intent previousIntent = new Intent(UserDashboardActivity.this, PreviousRequestsActivity.class);
            previousIntent.putExtra("userType", "user");
            startActivity(previousIntent);
        });

        btnPendingRequests.setOnClickListener(v ->
                startActivity(new Intent(UserDashboardActivity.this, UserRequestsActivity.class))
        );

        btnAllRequests.setOnClickListener(v ->
                startActivity(new Intent(UserDashboardActivity.this, AllUserRequestsActivity.class))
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
        Intent intent = new Intent(this, SplashActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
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
        Intent intent = new Intent(this, SplashActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
