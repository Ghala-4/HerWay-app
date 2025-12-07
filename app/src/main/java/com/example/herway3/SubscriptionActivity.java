package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.Timestamp;

import java.util.HashMap;

public class SubscriptionActivity extends AppCompatActivity {

    EditText etPickupLocation, etDestination, etTripInfo;
    Spinner spinnerSubscriptionType;
    View btnConfirm;
    FirebaseAuth auth;
    FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // زر الرجوع
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        etPickupLocation = findViewById(R.id.etPickupLocation);
        etDestination = findViewById(R.id.etDestination);
        etTripInfo = findViewById(R.id.etTripInfo);
        spinnerSubscriptionType = findViewById(R.id.spinnerSubscriptionType);
        btnConfirm = findViewById(R.id.btnConfirmBooking);

        // إعداد Spinner لنوع الاشتراك
        String[] subscriptionTypes = {"Weekly", "Monthly", "Annual"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, subscriptionTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSubscriptionType.setAdapter(adapter);

        btnConfirm.setOnClickListener(v -> {
            String pickupLocation = etPickupLocation.getText().toString().trim();
            String dest = etDestination.getText().toString().trim();
            String tripInfo = etTripInfo.getText().toString().trim();
            String subscriptionType = spinnerSubscriptionType.getSelectedItem().toString();

            if (pickupLocation.isEmpty() || dest.isEmpty()) {
                Toast.makeText(this, "Please fill pickup location and destination", Toast.LENGTH_SHORT).show();
                return;
            }

            if (auth.getCurrentUser() == null) {
                Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
                return;
            }

            // إنشاء طلب حجز في Firestore - بدون driverId (يظهر لجميع السائقين)
            String userId = auth.getCurrentUser().getUid();
            
            // إنشاء تاريخ ووقت بصيغة dd/MM/yyyy hh:mm a (AM/PM)
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy hh:mm a", java.util.Locale.ENGLISH);
            String currentDate = sdf.format(new java.util.Date());
            
            HashMap<String, Object> booking = new HashMap<>();
            booking.put("userId", userId);
            // لا نضع driverId - سيظهر الطلب لجميع السائقين
            booking.put("pickupLocation", pickupLocation);
            booking.put("destination", dest);
            booking.put("subscriptionType", subscriptionType);
            booking.put("tripInfo", tripInfo);
            booking.put("date", currentDate); // تاريخ إنشاء الطلب
            booking.put("status", "pending_driver"); // في انتظار موافقة السائق الأول
            booking.put("driverAccepted", false);
            booking.put("userAccepted", false);
            booking.put("createdAt", Timestamp.now());

            firestore.collection("bookings")
                    .add(booking)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this, "Booking request sent! All drivers can see it.", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error creating booking: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }
}

