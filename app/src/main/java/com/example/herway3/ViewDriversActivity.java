package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ViewDriversActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ProgressBar progressBar;
    AdminDriverAdapter adapter;
    List<AdminDriver> drivers;
    FloatingActionButton fabAdd;
    ImageButton btnBack;

    FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_drivers);

        recyclerView = findViewById(R.id.recyclerViewDrivers);
        progressBar = findViewById(R.id.progressBar);
        fabAdd = findViewById(R.id.fabAddDriver);
        btnBack = findViewById(R.id.btnBack);

        drivers = new ArrayList<>();
        adapter = new AdminDriverAdapter(drivers, new AdminDriverAdapter.OnDriverActionListener() {
            @Override
            public void onDelete(AdminDriver driver) {
                deleteDriver(driver);
            }

            @Override
            public void onEdit(AdminDriver driver) {
                editDriver(driver);
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        firestore = FirebaseFirestore.getInstance();

        btnBack.setOnClickListener(v -> finish());
        fabAdd.setOnClickListener(v -> startActivity(new Intent(this, AddDriverActivity.class)));

    }

    private void loadDrivers() {
        drivers.clear();
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);

        firestore.collection("users")
                .whereEqualTo("role", "driver")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    progressBar.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);

                    drivers.clear();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        AdminDriver d = new AdminDriver();
                        d.setId(doc.getId());
                        d.setName(doc.getString("name"));
                        d.setCarModel(doc.getString("carModel"));
                        d.setArea(doc.getString("area"));
                        Long p = doc.getLong("passengers");
                        d.setPassengers(p != null ? p.intValue() : 0);
                        d.setPhone(doc.getString("phone"));
                        d.setCarNumber(doc.getString("carNumber"));
                        d.setPlateNumber(doc.getString("plateNumber"));
                        drivers.add(d);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(ViewDriversActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void deleteDriver(AdminDriver driver) {
        if (driver.getId() == null) return;
        new android.app.AlertDialog.Builder(this)
                .setTitle("Delete Driver")
                .setMessage("Are you sure you want to delete this driver?")
                .setPositiveButton("Delete", (dialog, which) -> firestore.collection("users").document(driver.getId())
                        .delete()
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "Driver deleted", Toast.LENGTH_SHORT).show();
                            loadDrivers();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(this, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                        ))
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void editDriver(AdminDriver driver) {
        if (driver == null || driver.getId() == null) return;
        Intent intent = new Intent(this, AddDriverActivity.class);
        intent.putExtra("isEdit", true);
        intent.putExtra("driverId", driver.getId());
        intent.putExtra("name", driver.getName());
        intent.putExtra("carModel", driver.getCarModel());
        intent.putExtra("passengers", driver.getPassengers());
        intent.putExtra("area", driver.getArea());
        intent.putExtra("phone", driver.getPhone());
        intent.putExtra("carNumber", driver.getCarNumber());
        intent.putExtra("plateNumber", driver.getPlateNumber());
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDrivers();
    }
}
