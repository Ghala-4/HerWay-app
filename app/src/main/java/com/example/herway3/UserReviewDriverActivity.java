package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class UserReviewDriverActivity extends AppCompatActivity {

    TextView tvDriverInfo, tvDestination, tvDate;
    Button btnAccept, btnReject;
    FirebaseFirestore firestore;
    FirebaseAuth auth;
    String bookingId, driverId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_review_driver);

        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        Intent intent = getIntent();
        bookingId = intent.getStringExtra("bookingId");
        driverId = intent.getStringExtra("driverId");
        String destination = intent.getStringExtra("destination");
        String date = intent.getStringExtra("date");

        tvDriverInfo = findViewById(R.id.tvDriverInfo);
        tvDestination = findViewById(R.id.tvDestination);
        tvDate = findViewById(R.id.tvDate);
        btnAccept = findViewById(R.id.btnAccept);
        btnReject = findViewById(R.id.btnReject);

        // زر الرجوع
        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // تحميل معلومات السائق
        if (driverId != null) {
            firestore.collection("users").document(driverId).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String name = documentSnapshot.getString("name");
                            String email = documentSnapshot.getString("email");
                            String phone = documentSnapshot.getString("phone");
                            String carModel = documentSnapshot.getString("carModel");
                            String plateNumber = documentSnapshot.getString("plateNumber");
                            String area = documentSnapshot.getString("area");
                            
                            String driverInfo = "Driver: " + name + "\n" +
                                    "Email: " + email + "\n" +
                                    "Phone: " + (phone != null ? phone : "N/A") + "\n" +
                                    "Car: " + (carModel != null ? carModel : "N/A") + "\n" +
                                    "Plate: " + (plateNumber != null ? plateNumber : "N/A") + "\n" +
                                    "Area: " + (area != null ? area : "N/A");
                            tvDriverInfo.setText(driverInfo);
                        }
                    });
        }

        tvDestination.setText("Destination: " + destination);
        tvDate.setText("Date: " + date);

        btnAccept.setOnClickListener(v -> {
            if (bookingId != null) {
                firestore.collection("bookings").document(bookingId)
                        .update("userAccepted", true, "status", "accepted")
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "Booking confirmed!", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            }
        });

        btnReject.setOnClickListener(v -> {
            if (bookingId != null) {
                firestore.collection("bookings").document(bookingId)
                        .update("status", "rejected", "userAccepted", false)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "Booking rejected", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            }
        });
    }
}

