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
    View btnSelectDriver, btnConfirm;
    TextView tvSelectedDriver;
    String selectedDriverId, selectedDriverName;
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
        btnSelectDriver = findViewById(R.id.btnSelectDriver);
        btnConfirm = findViewById(R.id.btnConfirmBooking);
        tvSelectedDriver = findViewById(R.id.tvSelectedDriver);

        // إعداد Spinner لنوع الاشتراك
        String[] subscriptionTypes = {"Weekly", "Monthly", "Annual"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, subscriptionTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSubscriptionType.setAdapter(adapter);

        // اختيار السائق
        btnSelectDriver.setOnClickListener(v -> {
            Intent intent = new Intent(SubscriptionActivity.this, SelectDriverForBookingActivity.class);
            startActivityForResult(intent, 100);
        });

        btnConfirm.setOnClickListener(v -> {
            String pickupLocation = etPickupLocation.getText().toString().trim();
            String dest = etDestination.getText().toString().trim();
            String tripInfo = etTripInfo.getText().toString().trim();
            String subscriptionType = spinnerSubscriptionType.getSelectedItem().toString();

            if (pickupLocation.isEmpty() || dest.isEmpty()) {
                Toast.makeText(this, "Please fill pickup location and destination", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedDriverId == null || selectedDriverId.isEmpty()) {
                Toast.makeText(this, "Please select a driver", Toast.LENGTH_SHORT).show();
                return;
            }

            if (auth.getCurrentUser() == null) {
                Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
                return;
            }

            // إنشاء طلب حجز في Firestore
            String userId = auth.getCurrentUser().getUid();
            
            // إنشاء تاريخ ووقت بصيغة dd/MM/yyyy hh:mm a (AM/PM)
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy hh:mm a", java.util.Locale.ENGLISH);
            String currentDate = sdf.format(new java.util.Date());
            
            HashMap<String, Object> booking = new HashMap<>();
            booking.put("userId", userId);
            booking.put("driverId", selectedDriverId);
            booking.put("driverName", selectedDriverName);
            booking.put("pickupLocation", pickupLocation);
            booking.put("destination", dest);
            booking.put("subscriptionType", subscriptionType);
            booking.put("tripInfo", tripInfo);
            booking.put("date", currentDate); // تاريخ إنشاء الطلب
            booking.put("status", "pending_driver"); // في انتظار موافقة السائق
            booking.put("driverAccepted", false);
            booking.put("userAccepted", false);
            booking.put("createdAt", Timestamp.now());

            firestore.collection("bookings")
                    .add(booking)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(this, "Booking request sent to driver!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error creating booking: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK) {
            selectedDriverId = data.getStringExtra("driverId");
            selectedDriverName = data.getStringExtra("driverName");
            if (tvSelectedDriver != null) {
                tvSelectedDriver.setText("Selected: " + selectedDriverName);
            }
        }
    }
}

