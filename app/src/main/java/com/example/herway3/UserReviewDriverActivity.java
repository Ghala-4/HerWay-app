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
import com.google.firebase.Timestamp;

public class UserReviewDriverActivity extends AppCompatActivity {

    TextView tvDriverInfo, tvPickupLocation, tvDestination, tvSubscriptionType;
    View btnAccept, btnReject;
    FirebaseFirestore firestore;
    FirebaseAuth auth;
    String bookingId, driverId, status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_review_driver);

        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        Intent intent = getIntent();
        bookingId = intent.getStringExtra("bookingId");
        driverId = intent.getStringExtra("driverId");
        String pickupLocation = intent.getStringExtra("pickupLocation");
        String destination = intent.getStringExtra("destination");
        String subscriptionType = intent.getStringExtra("subscriptionType");
        status = intent.getStringExtra("status");

        tvDriverInfo = findViewById(R.id.tvDriverInfo);
        tvPickupLocation = findViewById(R.id.tvPickupLocation);
        tvDestination = findViewById(R.id.tvDestination);
        tvSubscriptionType = findViewById(R.id.tvSubscriptionType);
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
                            Long passengersLong = documentSnapshot.getLong("passengers");
                            String area = documentSnapshot.getString("area");
                            
                            String passengers = passengersLong != null ? String.valueOf(passengersLong) : "N/A";
                            
                            String driverInfo = "Driver: " + name + "\n" +
                                    "Email: " + email + "\n" +
                                    "Phone: " + (phone != null ? phone : "N/A") + "\n" +
                                    "Car: " + (carModel != null ? carModel : "N/A") + "\n" +
                                    "Passengers: " + passengers + "\n" +
                                    "Area: " + (area != null ? area : "N/A");
                            tvDriverInfo.setText(driverInfo);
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

        // إظهار/إخفاء الأزرار بناءً على status
        // الأزرار تظهر فقط عندما يكون status = "pending_user"
        if (status != null && status.equals("pending_user")) {
            btnAccept.setVisibility(View.VISIBLE);
            btnReject.setVisibility(View.VISIBLE);
        } else {
            btnAccept.setVisibility(View.GONE);
            btnReject.setVisibility(View.GONE);
        }

        btnAccept.setOnClickListener(v -> {
            if (bookingId != null) {
                // التحقق من أن السائق قبل بالفعل قبل تحديث الحالة
                firestore.collection("bookings").document(bookingId).get()
                        .addOnSuccessListener(documentSnapshot -> {
                            if (documentSnapshot.exists()) {
                                Boolean driverAccepted = documentSnapshot.getBoolean("driverAccepted");
                                
                                if (driverAccepted != null && driverAccepted) {
                                    // السائق قبل والمستخدم يقبل الآن = يتم العقد
                                    // هنا فقط نضع driverId ونغير status إلى "accepted" ليختفي من باقي السائقين
                                    String selectedDriverId = documentSnapshot.getString("selectedDriverId");
                                    
                                    if (selectedDriverId != null && !selectedDriverId.isEmpty()) {
                                        firestore.collection("bookings").document(bookingId)
                                                .update("userAccepted", true,
                                                        "driverId", selectedDriverId, // نقل selectedDriverId إلى driverId
                                                        "status", "accepted",
                                                        "confirmedAt", Timestamp.now())
                                                .addOnSuccessListener(aVoid -> {
                                                    Toast.makeText(this, "✅ Contract confirmed! Both parties agreed.", Toast.LENGTH_LONG).show();
                                                    finish();
                                                })
                                                .addOnFailureListener(e -> {
                                                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                                });
                                    } else {
                                        Toast.makeText(this, "Driver information not found", Toast.LENGTH_SHORT).show();
                                    }
                                } else {
                                    Toast.makeText(this, "Driver has not accepted yet", Toast.LENGTH_SHORT).show();
                                }
                            }
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(this, "Error checking booking: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            }
        });

        btnReject.setOnClickListener(v -> {
            if (bookingId != null) {
                // عند رفض المستخدم، نعيد الطلب ليصبح متاحاً لجميع السائقين مرة أخرى
                firestore.collection("bookings").document(bookingId)
                        .update("status", "pending_driver", 
                                "userAccepted", false,
                                "driverAccepted", false,
                                "selectedDriverId", null) // إزالة selectedDriverId لإتاحة الطلب مرة أخرى
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "Booking rejected. Request is now available for all drivers.", Toast.LENGTH_LONG).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            }
        });
    }
}

