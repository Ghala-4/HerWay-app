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
        setContentView(R.layout.activity_driver_requests);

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
        adapter = new BookingAdapter(bookingsList, this, "driver");
        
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

        String driverId = auth.getCurrentUser().getUid();
        progressBar.setVisibility(View.VISIBLE);
        tvNoBookings.setVisibility(View.GONE);
        bookingsList.clear();

        firestore.collection("bookings")
                .whereEqualTo("driverId", driverId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    progressBar.setVisibility(View.GONE);
                    if (queryDocumentSnapshots.isEmpty()) {
                        tvNoBookings.setVisibility(View.VISIBLE);
                        recyclerViewBookings.setVisibility(View.GONE);
                    } else {
                        tvNoBookings.setVisibility(View.GONE);
                        recyclerViewBookings.setVisibility(View.VISIBLE);
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            String bookingId = document.getId();
                            String userId = document.getString("userId");
                            String destination = document.getString("destination");
                            String date = document.getString("date");
                            String status = document.getString("status");
                            Boolean driverAccepted = document.getBoolean("driverAccepted");
                            
                            if (status != null && (status.equals("pending_driver") || status.equals("pending_user"))) {
                                bookingsList.add(new Booking(bookingId, userId, driverId, destination, date, status, driverAccepted != null ? driverAccepted : false));
                            }
                        }
                        adapter.notifyDataSetChanged();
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
    public void onBookingClick(Booking booking) {
        // عرض تفاصيل الطلب وموافقة/رفض
        Intent intent = new Intent(this, DriverReviewRequestActivity.class);
        intent.putExtra("bookingId", booking.getBookingId());
        intent.putExtra("userId", booking.getUserId());
        intent.putExtra("destination", booking.getDestination());
        intent.putExtra("date", booking.getDate());
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookings(); // إعادة تحميل عند العودة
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

