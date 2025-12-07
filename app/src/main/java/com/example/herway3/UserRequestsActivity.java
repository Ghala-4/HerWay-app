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

public class UserRequestsActivity extends AppCompatActivity implements BookingAdapter.OnBookingClickListener {

    RecyclerView recyclerViewBookings;
    ProgressBar progressBar;
    TextView tvNoBookings;
    FloatingActionButton fabMenu, fabHelp, fabSafety, fabAbout;
    View fabMenuLayout;
    boolean isOpen = false;

    FirebaseFirestore firestore;
    FirebaseAuth auth;
    List<DriverRequestsActivity.Booking> bookingsList;
    BookingAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_requests);

        recyclerViewBookings = findViewById(R.id.recyclerViewBookings);
        progressBar = findViewById(R.id.progressBar);
        tvNoBookings = findViewById(R.id.tvNoBookings);

        // زر الرجوع
        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        bookingsList = new ArrayList<>();
        adapter = new BookingAdapter(bookingsList, this, "user");
        
        recyclerViewBookings.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewBookings.setAdapter(adapter);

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

        // تحميل الطلبات
        loadBookings();
    }

    private void loadBookings() {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String userId = auth.getCurrentUser().getUid();
        progressBar.setVisibility(View.VISIBLE);
        tvNoBookings.setVisibility(View.GONE);
        bookingsList.clear();

        firestore.collection("bookings")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    progressBar.setVisibility(View.GONE);
                    bookingsList.clear();
                    
                    if (queryDocumentSnapshots.isEmpty()) {
                        tvNoBookings.setVisibility(View.VISIBLE);
                        recyclerViewBookings.setVisibility(View.GONE);
                    } else {
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            String bookingId = document.getId();
                            String driverId = document.getString("driverId");
                            String selectedDriverId = document.getString("selectedDriverId");
                            String destination = document.getString("destination");
                            String date = document.getString("date");
                            
                            // إذا لم يكن هناك تاريخ، استخدم createdAt أو confirmedAt
                            if (date == null || date.isEmpty()) {
                                com.google.firebase.Timestamp createdAt = document.getTimestamp("createdAt");
                                com.google.firebase.Timestamp confirmedAt = document.getTimestamp("confirmedAt");
                                
                                if (confirmedAt != null) {
                                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy hh:mm a", java.util.Locale.ENGLISH);
                                    date = sdf.format(confirmedAt.toDate());
                                } else if (createdAt != null) {
                                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy hh:mm a", java.util.Locale.ENGLISH);
                                    date = sdf.format(createdAt.toDate());
                                }
                            }
                            
                            String status = document.getString("status");
                            Boolean driverAccepted = document.getBoolean("driverAccepted");
                            
                            // التحقق من عدم وجود الطلب مسبقاً في القائمة
                            boolean exists = false;
                            for (DriverRequestsActivity.Booking existingBooking : bookingsList) {
                                if (existingBooking.getBookingId() != null && existingBooking.getBookingId().equals(bookingId)) {
                                    exists = true;
                                    break;
                                }
                            }
                            
                            // عرض الطلبات المعلقة فقط (pending_driver - حتى لو قبلها سائق)
                            if (status != null && !exists && status.equals("pending_driver")) {
                                // استخدام selectedDriverId إذا كان موجوداً، وإلا driverId (null)
                                String actualDriverId = (selectedDriverId != null && !selectedDriverId.isEmpty()) ? selectedDriverId : driverId;
                                bookingsList.add(new DriverRequestsActivity.Booking(bookingId, userId, actualDriverId, destination, date, status, driverAccepted != null ? driverAccepted : false));
                            }
                        }
                        
                        adapter.notifyDataSetChanged();
                        
                        // التحقق من أن القائمة فارغة بعد التصفية
                        if (bookingsList.isEmpty()) {
                            tvNoBookings.setVisibility(View.VISIBLE);
                            recyclerViewBookings.setVisibility(View.GONE);
                        } else {
                            tvNoBookings.setVisibility(View.GONE);
                            recyclerViewBookings.setVisibility(View.VISIBLE);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Error loading bookings: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void closeMenu() {
        fabMenuLayout.setVisibility(View.GONE);
        isOpen = false;
    }

    @Override
    public void onBookingClick(DriverRequestsActivity.Booking booking) {
        String status = booking.getStatus();
        
        // تحميل معلومات إضافية من Firestore للتحقق من selectedDriverId
        firestore.collection("bookings").document(booking.getBookingId()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String pickupLocation = documentSnapshot.getString("pickupLocation");
                        String subscriptionType = documentSnapshot.getString("subscriptionType");
                        String selectedDriverId = documentSnapshot.getString("selectedDriverId");
                        Boolean driverAccepted = documentSnapshot.getBoolean("driverAccepted");
                        
                        // إذا كان هناك selectedDriverId و driverAccepted = true، يعني السائق قبل
                        if (selectedDriverId != null && !selectedDriverId.isEmpty() && 
                            driverAccepted != null && driverAccepted) {
                            // السائق قبل - افتح صفحة المراجعة مع الأزرار
                            Intent intent = new Intent(this, UserReviewDriverActivity.class);
                            intent.putExtra("bookingId", booking.getBookingId());
                            intent.putExtra("driverId", selectedDriverId);
                            intent.putExtra("pickupLocation", pickupLocation != null ? pickupLocation : "");
                            intent.putExtra("destination", booking.getDestination());
                            intent.putExtra("subscriptionType", subscriptionType != null ? subscriptionType : "");
                            intent.putExtra("status", "pending_user"); // نرسل pending_user للصفحة
                            startActivity(intent);
                        } else {
                            // لا يوجد سائق قبل بعد
                            Toast.makeText(this, "Waiting for driver to accept the request", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error loading booking: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // إعادة تحميل البيانات تلقائياً عند العودة للصفحة
        loadBookings();
    }
}

