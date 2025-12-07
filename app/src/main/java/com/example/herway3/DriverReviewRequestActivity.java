package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class DriverReviewRequestActivity extends AppCompatActivity {

    TextView tvUserInfo, tvPickupLocation, tvDestination, tvSubscriptionType, tvTripInfo;
    View btnAccept, btnReject;
    FirebaseFirestore firestore;
    FirebaseAuth auth;
    String bookingId, userId, driverId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_review_request);

        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // الحصول على driverId للسائق الحالي
        if (auth.getCurrentUser() != null) {
            driverId = auth.getCurrentUser().getUid();
        }

        Intent intent = getIntent();
        bookingId = intent.getStringExtra("bookingId");
        userId = intent.getStringExtra("userId");
        String pickupLocation = intent.getStringExtra("pickupLocation");
        String destination = intent.getStringExtra("destination");
        String subscriptionType = intent.getStringExtra("subscriptionType");
        String tripInfo = intent.getStringExtra("tripInfo");

        tvUserInfo = findViewById(R.id.tvUserInfo);
        tvPickupLocation = findViewById(R.id.tvPickupLocation);
        tvDestination = findViewById(R.id.tvDestination);
        tvSubscriptionType = findViewById(R.id.tvSubscriptionType);
        tvTripInfo = findViewById(R.id.tvTripInfo);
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

        if (pickupLocation != null && !pickupLocation.isEmpty()) {
            tvPickupLocation.setText("📍 Pickup Location: " + pickupLocation);
        } else {
            tvPickupLocation.setVisibility(View.GONE);
        }
        
        tvDestination.setText("🎯 Destination: " + destination);
        
        if (subscriptionType != null && !subscriptionType.isEmpty()) {
            tvSubscriptionType.setText("📅 Subscription: " + subscriptionType);
        } else {
            tvSubscriptionType.setVisibility(View.GONE);
        }
        
        if (tripInfo != null && !tripInfo.isEmpty()) {
            tvTripInfo.setText("ℹ️ Trip Information:\n" + tripInfo);
        } else {
            tvTripInfo.setVisibility(View.GONE);
        }

        btnAccept.setOnClickListener(v -> {
            if (bookingId != null && driverId != null) {
                // التحقق أولاً من أن الطلب لا يزال متاحاً (بدون driverId)
                firestore.collection("bookings").document(bookingId).get()
                        .addOnSuccessListener(documentSnapshot -> {
                            if (documentSnapshot.exists()) {
                                String existingDriverId = documentSnapshot.getString("driverId");
                                String status = documentSnapshot.getString("status");
                                
                                // التحقق من أن الطلب لا يزال متاحاً
                                if ((existingDriverId == null || existingDriverId.isEmpty()) && 
                                    status != null && status.equals("pending_driver")) {
                                    // الطلب متاح - نضع selectedDriverId (بدون تغيير status)
                                    // نبقي status = "pending_driver" حتى يبقى الطلب مرئياً لجميع السائقين حتى يقبل المستخدم
                                    firestore.collection("bookings").document(bookingId)
                                            .update("selectedDriverId", driverId,
                                                    "driverAccepted", true)
                                            // لا نغير status هنا - يبقى "pending_driver"
                                            .addOnSuccessListener(aVoid -> {
                                                Toast.makeText(this, "Request accepted! Waiting for user approval.", Toast.LENGTH_SHORT).show();
                                                finish();
                                            })
                                            .addOnFailureListener(e -> {
                                                Toast.makeText(this, "Error accepting request: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                            });
                                } else {
                                    // الطلب تم قبوله بالفعل من سائق آخر
                                    Toast.makeText(this, "This request has already been accepted by another driver", Toast.LENGTH_LONG).show();
                                    finish();
                                }
                            } else {
                                Toast.makeText(this, "Request not found", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(this, "Error checking request: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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

