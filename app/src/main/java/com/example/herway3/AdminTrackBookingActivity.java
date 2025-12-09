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

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminTrackBookingActivity extends AppCompatActivity implements AdminBookingAdapter.OnBookingClickListener {

    RecyclerView recyclerViewBookings;
    ProgressBar progressBar;
    TextView tvNoBookings;

    FirebaseFirestore firestore;
    List<AdminBooking> bookingsList;
    AdminBookingAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_track_booking);

        recyclerViewBookings = findViewById(R.id.recyclerViewBookings);
        progressBar = findViewById(R.id.progressBar);
        tvNoBookings = findViewById(R.id.tvNoBookings);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        firestore = FirebaseFirestore.getInstance();
        bookingsList = new ArrayList<>();
        adapter = new AdminBookingAdapter(bookingsList, this);
        recyclerViewBookings.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewBookings.setAdapter(adapter);

        loadBookings();
    }

    private void loadBookings() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerViewBookings.setVisibility(View.GONE);
        tvNoBookings.setVisibility(View.GONE);
        bookingsList.clear();

        firestore.collection("bookings")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    progressBar.setVisibility(View.GONE);

                    if (queryDocumentSnapshots.isEmpty()) {
                        tvNoBookings.setVisibility(View.VISIBLE);
                        return;
                    }

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        String bookingId = document.getId();
                        String destination = document.getString("destination");
                        String date = document.getString("date");
                        String status = document.getString("status");
                        Boolean driverAccepted = document.getBoolean("driverAccepted");
                        Boolean userAccepted = document.getBoolean("userAccepted");

                        if (date == null || date.isEmpty()) {
                            com.google.firebase.Timestamp createdAt = document.getTimestamp("createdAt");
                            if (createdAt != null) {
                                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy hh:mm a", java.util.Locale.ENGLISH);
                                date = sdf.format(createdAt.toDate());
                            }
                        }

                        bookingsList.add(new AdminBooking(
                                bookingId,
                                destination,
                                date,
                                status != null ? status : "unknown",
                                driverAccepted != null && driverAccepted,
                                userAccepted != null && userAccepted
                        ));
                    }

                    if (bookingsList.isEmpty()) {
                        tvNoBookings.setVisibility(View.VISIBLE);
                    } else {
                        recyclerViewBookings.setVisibility(View.VISIBLE);
                        adapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Error loading bookings: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onBookingClick(AdminBooking booking) {
        Intent intent = new Intent(this, TrackBookingActivity.class);
        intent.putExtra("bookingId", booking.getBookingId());
        startActivity(intent);
    }
}

