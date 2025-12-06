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

public class DriverReviewRequestActivity extends AppCompatActivity {

    TextView tvUserInfo, tvDestination, tvDate;
    Button btnAccept, btnReject;
    FirebaseFirestore firestore;
    FirebaseAuth auth;
    String bookingId, userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_review_request);

        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        Intent intent = getIntent();
        bookingId = intent.getStringExtra("bookingId");
        userId = intent.getStringExtra("userId");
        String destination = intent.getStringExtra("destination");
        String date = intent.getStringExtra("date");

        tvUserInfo = findViewById(R.id.tvUserInfo);
        tvDestination = findViewById(R.id.tvDestination);
        tvDate = findViewById(R.id.tvDate);
        btnAccept = findViewById(R.id.btnAccept);
        btnReject = findViewById(R.id.btnReject);

        // زر الرجوع
        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // تحميل معلومات المستخدم
        if (userId != null) {
            firestore.collection("users").document(userId).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String username = documentSnapshot.getString("username");
                            String email = documentSnapshot.getString("email");
                            String neighborhood = documentSnapshot.getString("neighborhood");
                            tvUserInfo.setText("User: " + username + "\nEmail: " + email + "\nArea: " + (neighborhood != null ? neighborhood : "N/A"));
                        }
                    });
        }

        tvDestination.setText("Destination: " + destination);
        tvDate.setText("Date: " + date);

        btnAccept.setOnClickListener(v -> {
            if (bookingId != null) {
                firestore.collection("bookings").document(bookingId)
                        .update("driverAccepted", true, "status", "pending_user")
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "Request accepted! Waiting for user approval.", Toast.LENGTH_SHORT).show();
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
                        .update("status", "rejected", "driverAccepted", false)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "Request rejected", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            }
        });
    }
}

