/*package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class TrackBookingActivity extends AppCompatActivity {

    TextView tvStatus, tvDriver;
    FloatingActionButton fabMenu, fabHelp, fabSafety, fabAbout;
    View fabMenuLayout;
    boolean isOpen = false;

    DatabaseReference bookingRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_track_booking);

        tvStatus = findViewById(R.id.tvBookingStatus);
        tvDriver = findViewById(R.id.tvDriverInfo);

        // هنا يفترض يكون عندك bookingId — الآن استخدمنا قيمة ثابتة كمثال
        String bookingId = "booking001";

        bookingRef = FirebaseDatabase.getInstance().getReference("bookings").child(bookingId);

        bookingRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String status = snapshot.child("status").getValue(String.class);
                    String driver = snapshot.child("driverName").getValue(String.class);

                    tvStatus.setText("Status: " + status);
                    tvDriver.setText("Driver: " + driver);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) { }
        });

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
    }

    private void closeMenu() {
        fabMenuLayout.setVisibility(View.GONE);
        isOpen = false;
    }
}
 */
package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class TrackBookingActivity extends AppCompatActivity {

    TextView tvStatus, tvDriver;
    FloatingActionButton fabMenu, fabHelp, fabSafety, fabAbout;
    View fabMenuLayout;
    boolean isOpen = false;

    DatabaseReference bookingRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_track_booking);

        tvStatus = findViewById(R.id.tvBookingStatus);
        tvDriver = findViewById(R.id.tvDriverInfo);

        // ✅ استلام bookingId من Intent
        String bookingId = getIntent().getStringExtra("bookingId");

        if (bookingId == null || bookingId.isEmpty()) {
            // هنا يمكنك التعامل مع الحالة إذا لم يرسل bookingId
            tvStatus.setText("Booking ID not provided!");
            return;
        }

        // ربط الـDatabaseReference بالـbookingId
        bookingRef = FirebaseDatabase.getInstance().getReference("bookings").child(bookingId);

        bookingRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String status = snapshot.child("status").getValue(String.class);
                    String driver = snapshot.child("driverName").getValue(String.class);

                    tvStatus.setText("Status: " + status);
                    tvDriver.setText("Driver: " + driver);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) { }
        });

        // FAB Menu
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
    }

    private void closeMenu() {
        fabMenuLayout.setVisibility(View.GONE);
        isOpen = false;
    }
}
