package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class SelectDriverForBookingActivity extends AppCompatActivity implements DriverAdapter.OnDriverClickListener {

    RecyclerView recyclerViewDrivers;
    ProgressBar progressBar;
    TextView tvNoDrivers;
    FloatingActionButton fabMenu, fabHelp, fabSafety, fabAbout;
    View fabMenuLayout;
    boolean isOpen = false;

    FirebaseFirestore firestore;
    FirebaseAuth auth;
    List<SelectDriverActivity.Driver> driversList;
    DriverAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_driver);

        recyclerViewDrivers = findViewById(R.id.recyclerViewDrivers);
        progressBar = findViewById(R.id.progressBar);
        tvNoDrivers = findViewById(R.id.tvNoDrivers);

        // زر الرجوع
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        driversList = new ArrayList<>();
        adapter = new DriverAdapter(driversList, this);
        
        recyclerViewDrivers.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewDrivers.setAdapter(adapter);

        // القائمة العائمة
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

        // تحميل قائمة السائقين
        loadDrivers();
    }

    private void loadDrivers() {
        progressBar.setVisibility(View.VISIBLE);
        tvNoDrivers.setVisibility(View.GONE);
        driversList.clear();

        firestore.collection("users")
                .whereEqualTo("role", "driver")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    progressBar.setVisibility(View.GONE);
                    if (queryDocumentSnapshots.isEmpty()) {
                        tvNoDrivers.setVisibility(View.VISIBLE);
                        recyclerViewDrivers.setVisibility(View.GONE);
                    } else {
                        tvNoDrivers.setVisibility(View.GONE);
                        recyclerViewDrivers.setVisibility(View.VISIBLE);
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            String driverId = document.getString("uid");
                            String name = document.getString("name");
                            String carModel = document.getString("carModel");
                            String area = document.getString("area");
                            
                            if (name != null && driverId != null) {
                                driversList.add(new SelectDriverActivity.Driver(driverId, name, carModel != null ? carModel : "N/A", area != null ? area : "N/A"));
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Error loading drivers: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void closeMenu() {
        fabMenuLayout.setVisibility(View.GONE);
        isOpen = false;
    }

    @Override
    public void onDriverClick(SelectDriverActivity.Driver driver) {
        // إرجاع السائق المختار
        Intent resultIntent = new Intent();
        resultIntent.putExtra("driverId", driver.getDriverId());
        resultIntent.putExtra("driverName", driver.getName());
        setResult(RESULT_OK, resultIntent);
        finish();
    }
}

