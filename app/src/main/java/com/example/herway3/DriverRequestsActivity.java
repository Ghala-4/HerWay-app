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
import java.util.HashMap;
import java.util.List;

public class DriverRequestsActivity extends AppCompatActivity implements BookingAdapter.OnBookingClickListener {

    RecyclerView recyclerViewBookings;
    ProgressBar progressBar;
    TextView tvNoBookings;
    FloatingActionButton fabMenu, fabHelp, fabSafety, fabAbout;
    View fabMenuLayout;
    boolean isOpen = false;

    FirebaseFirestore firestore;
    FirebaseAuth auth;
    List<Booking> bookingsList;
    BookingAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_driver_requests);

            recyclerViewBookings = findViewById(R.id.recyclerViewBookings);
            progressBar = findViewById(R.id.progressBar);
            tvNoBookings = findViewById(R.id.tvNoBookings);

            if (recyclerViewBookings == null || progressBar == null || tvNoBookings == null) {
                Toast.makeText(this, "Error initializing views", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            // زر الرجوع
            ImageButton btnBack = findViewById(R.id.btnBack);
            if (btnBack != null) {
                btnBack.setOnClickListener(v -> finish());
            }

            firestore = FirebaseFirestore.getInstance();
            auth = FirebaseAuth.getInstance();

            bookingsList = new ArrayList<>();
            adapter = new BookingAdapter(bookingsList, this, "driver");
            
            recyclerViewBookings.setLayoutManager(new LinearLayoutManager(this));
            recyclerViewBookings.setAdapter(adapter);

            // القائمة العائمة
            fabMenu = findViewById(R.id.fabMenu);
            fabHelp = findViewById(R.id.fabHelp);
            fabSafety = findViewById(R.id.fabSafety);
            fabAbout = findViewById(R.id.fabAbout);
            fabMenuLayout = findViewById(R.id.fabMenuLayout);

            if (fabMenu != null && fabMenuLayout != null) {
                fabMenu.setOnClickListener(v -> {
                    if (fabMenuLayout != null) {
                        fabMenuLayout.setVisibility(isOpen ? View.GONE : View.VISIBLE);
                        isOpen = !isOpen;
                    }
                });
            }

            if (fabHelp != null) {
                fabHelp.setOnClickListener(v -> {
                    try {
                        startActivity(new Intent(this, HelpActivity.class));
                        closeMenu();
                    } catch (Exception e) {
                        Toast.makeText(this, "Error opening Help: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }

            if (fabSafety != null) {
                fabSafety.setOnClickListener(v -> {
                    try {
                        startActivity(new Intent(this, SafetyActivity.class));
                        closeMenu();
                    } catch (Exception e) {
                        Toast.makeText(this, "Error opening Safety: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }

            if (fabAbout != null) {
                fabAbout.setOnClickListener(v -> {
                    try {
                        startActivity(new Intent(this, AboutApp.class));
                        closeMenu();
                    } catch (Exception e) {
                        Toast.makeText(this, "Error opening About: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }

            // تحميل الطلبات
            loadBookings();
        } catch (Exception e) {
            Toast.makeText(this, "Error initializing activity: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
            finish();
        }
    }

    private void loadBookings() {
        try {
            if (auth == null || auth.getCurrentUser() == null) {
                Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            String driverId = auth.getCurrentUser().getUid();
            if (driverId == null || driverId.isEmpty()) {
                Toast.makeText(this, "Invalid user ID", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            if (progressBar != null) {
                progressBar.setVisibility(View.VISIBLE);
            }
            if (tvNoBookings != null) {
                tvNoBookings.setVisibility(View.GONE);
            }
            if (bookingsList != null) {
                bookingsList.clear();
            }

            firestore.collection("bookings")
                    .whereEqualTo("driverId", driverId)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        try {
                            if (progressBar != null) {
                                progressBar.setVisibility(View.GONE);
                            }
                            if (bookingsList != null) {
                                bookingsList.clear();
                            }
                            
                            if (queryDocumentSnapshots.isEmpty()) {
                                if (tvNoBookings != null) {
                                    tvNoBookings.setVisibility(View.VISIBLE);
                                }
                                if (recyclerViewBookings != null) {
                                    recyclerViewBookings.setVisibility(View.GONE);
                                }
                            } else {
                                if (bookingsList != null) {
                                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                                        try {
                                            String bookingId = document.getId();
                                            String userId = document.getString("userId");
                                            String destination = document.getString("destination");
                                            String date = document.getString("date");
                                            
                                            // إذا لم يكن هناك تاريخ، استخدم createdAt
                                            if (date == null || date.isEmpty()) {
                                                com.google.firebase.Timestamp createdAt = document.getTimestamp("createdAt");
                                                if (createdAt != null) {
                                                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy hh:mm a", java.util.Locale.ENGLISH);
                                                    date = sdf.format(createdAt.toDate());
                                                }
                                            }
                                            
                                            String status = document.getString("status");
                                            Boolean driverAccepted = document.getBoolean("driverAccepted");
                                            
                                            // التحقق من عدم وجود الطلب مسبقاً في القائمة
                                            boolean exists = false;
                                            if (bookingId != null) {
                                                for (Booking existingBooking : bookingsList) {
                                                    if (existingBooking.getBookingId() != null && existingBooking.getBookingId().equals(bookingId)) {
                                                        exists = true;
                                                        break;
                                                    }
                                                }
                                            }
                                            
                                            if (status != null && (status.equals("pending_driver") || status.equals("pending_user")) && !exists) {
                                                bookingsList.add(new Booking(
                                                    bookingId != null ? bookingId : "",
                                                    userId != null ? userId : "",
                                                    driverId,
                                                    destination != null ? destination : "",
                                                    date != null ? date : "",
                                                    status,
                                                    driverAccepted != null ? driverAccepted : false
                                                ));
                                            }
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }
                                    }
                                    if (adapter != null) {
                                        adapter.notifyDataSetChanged();
                                    }
                                }
                                
                                // التحقق من أن القائمة فارغة بعد التصفية
                                if (bookingsList != null && bookingsList.isEmpty()) {
                                    if (tvNoBookings != null) {
                                        tvNoBookings.setVisibility(View.VISIBLE);
                                    }
                                    if (recyclerViewBookings != null) {
                                        recyclerViewBookings.setVisibility(View.GONE);
                                    }
                                } else {
                                    if (tvNoBookings != null) {
                                        tvNoBookings.setVisibility(View.GONE);
                                    }
                                    if (recyclerViewBookings != null) {
                                        recyclerViewBookings.setVisibility(View.VISIBLE);
                                    }
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            if (progressBar != null) {
                                progressBar.setVisibility(View.GONE);
                            }
                            Toast.makeText(this, "Error processing bookings: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        if (progressBar != null) {
                            progressBar.setVisibility(View.GONE);
                        }
                        Toast.makeText(this, "Error loading bookings: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        e.printStackTrace();
                    });
        } catch (Exception e) {
            e.printStackTrace();
            if (progressBar != null) {
                progressBar.setVisibility(View.GONE);
            }
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void closeMenu() {
        try {
            if (fabMenuLayout != null) {
                fabMenuLayout.setVisibility(View.GONE);
            }
            isOpen = false;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onBookingClick(Booking booking) {
        if (booking == null) {
            Toast.makeText(this, "Invalid booking", Toast.LENGTH_SHORT).show();
            return;
        }
        
        try {
            // عرض تفاصيل الطلب وموافقة/رفض
            // تحميل معلومات إضافية من Firestore
            String bookingId = booking.getBookingId();
            if (bookingId == null || bookingId.isEmpty()) {
                Toast.makeText(this, "Invalid booking ID", Toast.LENGTH_SHORT).show();
                return;
            }
            
            firestore.collection("bookings").document(bookingId).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String pickupLocation = documentSnapshot.getString("pickupLocation");
                            String subscriptionType = documentSnapshot.getString("subscriptionType");
                            String tripInfo = documentSnapshot.getString("tripInfo");
                            
                            Intent intent = new Intent(this, DriverReviewRequestActivity.class);
                            intent.putExtra("bookingId", bookingId);
                            intent.putExtra("userId", booking.getUserId() != null ? booking.getUserId() : "");
                            intent.putExtra("pickupLocation", pickupLocation != null ? pickupLocation : "");
                            intent.putExtra("destination", booking.getDestination() != null ? booking.getDestination() : "");
                            intent.putExtra("subscriptionType", subscriptionType != null ? subscriptionType : "");
                            intent.putExtra("tripInfo", tripInfo != null ? tripInfo : "");
                            startActivity(intent);
                        } else {
                            Toast.makeText(this, "Booking not found", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error loading booking: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // إعادة تحميل البيانات تلقائياً عند العودة للصفحة
        loadBookings();
    }

    public static class Booking {
        private String bookingId;
        private String userId;
        private String driverId;
        private String destination;
        private String date;
        private String status;
        private boolean driverAccepted;

        public Booking(String bookingId, String userId, String driverId, String destination, String date, String status, boolean driverAccepted) {
            this.bookingId = bookingId;
            this.userId = userId;
            this.driverId = driverId;
            this.destination = destination;
            this.date = date;
            this.status = status;
            this.driverAccepted = driverAccepted;
        }

        public String getBookingId() { return bookingId; }
        public String getUserId() { return userId; }
        public String getDriverId() { return driverId; }
        public String getDestination() { return destination; }
        public String getDate() { return date; }
        public String getStatus() { return status; }
        public boolean isDriverAccepted() { return driverAccepted; }
    }
}

