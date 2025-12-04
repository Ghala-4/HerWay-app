package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import androidx.appcompat.app.AppCompatActivity;

public class AdminDashboardActivity extends AppCompatActivity {

    Button btnManageUsers, btnManageDrivers, btnAddDriver, btnApproveSubs;
    FloatingActionButton fabMenu, fabHelp, fabSafety, fabAbout;
    View fabMenuLayout;
    boolean isOpen = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // ❌ شِلنا كل شغل FirebaseAuth و role هنا

        // ⭐ ربط العناصر مع XML
        btnManageUsers = findViewById(R.id.btnManageUsers);
        btnManageDrivers = findViewById(R.id.btnManageDrivers);
        btnAddDriver = findViewById(R.id.btnAddDriver);
        btnApproveSubs = findViewById(R.id.btnApproveSubscriptions);

        // ⭐ الانتقالات الأساسية
        btnManageUsers.setOnClickListener(v ->
                startActivity(new Intent(this, ViewUserInfoActivity.class))
        );

        btnManageDrivers.setOnClickListener(v ->
                startActivity(new Intent(this, ViewDriversActivity.class))
        );

        btnAddDriver.setOnClickListener(v ->
                startActivity(new Intent(this, AddDriverActivity.class))
        );

        btnApproveSubs.setOnClickListener(v ->
                startActivity(new Intent(this, ApproveSubscriptionsActivity.class))
        );

        // ⭐ الأزرار العائمة
        fabMenu = findViewById(R.id.fabMenu);
        fabHelp = findViewById(R.id.fabHelp);
        fabSafety = findViewById(R.id.fabSafety);
        fabAbout = findViewById(R.id.fabAbout);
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
    }

    private void closeMenu() {
        fabMenuLayout.setVisibility(View.GONE);
        isOpen = false;
    }
}
