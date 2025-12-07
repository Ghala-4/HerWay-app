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

public class PreviousRequestsActivity extends AppCompatActivity implements BookingAdapter.OnBookingClickListener {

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
    String userType; // "user" or "driver"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_previous_requests);

        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // تحديد نوع المستخدم
        Intent intent = getIntent();
        userType = intent.getStringExtra("userType");
        if (userType == null) {
            // محاولة تحديد النوع من Firestore
            if (auth.getCurrentUser() != null) {
                String uid = auth.getCurrentUser().getUid();
                firestore.collection("users").document(uid).get()
                        .addOnSuccessListener(documentSnapshot -> {
                            if (documentSnapshot.exists()) {
                                String role = documentSnapshot.getString("role");
                                userType = role != null ? role : "user";
                                setupUI();
                            }
                        });
            } else {
                userType = "user";
                setupUI();
            }
        } else {
            setupUI();
        }
    }

    private void setupUI() {
        recyclerViewBookings = findViewById(R.id.recyclerViewBookings);
        progressBar = findViewById(R.id.progressBar);
        tvNoBookings = findViewById(R.id.tvNoBookings);

        // زر الرجوع
        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        bookingsList = new ArrayList<>();
        adapter = new BookingAdapter(bookingsList, this, userType);
        
        recyclerViewBookings.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewBookings.setAdapter(adapter);

        // القائمة العائمة
        fabMenu = findViewById(R.id.fabMenu);
        fabHelp = findViewById(R.id.fabHelp);
        fabSafety = findViewById(R.id.fabSafety);
        fabAbout = findViewById(R.id.fabAbout);
        fabMenuLayout = findViewById(R.id.fabMenuLayout);

        if (fabMenu != null) {
            fabMenu.setOnClickListener(v -> {
                fabMenuLayout.setVisibility(isOpen ? View.GONE : View.VISIBLE);
                isOpen = !isOpen;
            });
        }

        if (fabHelp != null) {
            fabHelp.setOnClickListener(v -> {
                startActivity(new Intent(this, HelpActivity.class));
                closeMenu();
            });
        }

        if (fabSafety != null) {
            fabSafety.setOnClickListener(v -> {
                startActivity(new Intent(this, SafetyActivity.class));
                closeMenu();
            });
        }

        if (fabAbout != null) {
            fabAbout.setOnClickListener(v -> {
                startActivity(new Intent(this, AboutApp.class));
                closeMenu();
            });
        }

        // تحميل الطلبات السابقة
        loadPreviousBookings();
    }

    private void loadPreviousBookings() {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String currentUserId = auth.getCurrentUser().getUid();
        progressBar.setVisibility(View.VISIBLE);
        tvNoBookings.setVisibility(View.GONE);
        bookingsList.clear();

        String fieldName = userType.equals("driver") ? "driverId" : "userId";
        
        firestore.collection("bookings")
                .whereEqualTo(fieldName, currentUserId)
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
                            String userId = document.getString("userId");
                            String driverId = document.getString("driverId");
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
                            if (bookingId != null) {
                                for (DriverRequestsActivity.Booking existingBooking : bookingsList) {
                                    if (existingBooking.getBookingId() != null && existingBooking.getBookingId().equals(bookingId)) {
                                        exists = true;
                                        break;
                                    }
                                }
                            }
                            
                            // عرض فقط الطلبات المكتملة أو المرفوضة
                            if (status != null && (status.equals("accepted") || status.equals("rejected") || status.equals("completed")) && !exists) {
                                bookingsList.add(new DriverRequestsActivity.Booking(bookingId, userId, driverId, destination, date, status, driverAccepted != null ? driverAccepted : false));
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
        if (fabMenuLayout != null) {
            fabMenuLayout.setVisibility(View.GONE);
            isOpen = false;
        }
    }

    @Override
    public void onBookingClick(DriverRequestsActivity.Booking booking) {
        String status = booking.getStatus();
        
        // إذا كان الطلب مرفوض، عرض رسالة
        if (status != null && status.equals("rejected")) {
            Toast.makeText(this, "This request has been rejected", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // عرض تفاصيل الطلب السابق وإمكانية التقييم إذا كان مكتمل
        if (status != null && (status.equals("accepted") || status.equals("completed"))) {
            if (userType.equals("user")) {
                // التحقق من وجود تقييم لهذا الطلب قبل فتح صفحة التقييم
                String bookingId = booking.getBookingId();
                String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
                
                if (bookingId != null && userId != null) {
                    // البحث عن تقييم لهذا الـ bookingId و userId
                    firestore.collection("ratings")
                            .whereEqualTo("bookingId", bookingId)
                            .whereEqualTo("userId", userId)
                            .get()
                            .addOnSuccessListener(queryDocumentSnapshots -> {
                                if (!queryDocumentSnapshots.isEmpty()) {
                                    // يوجد تقييم بالفعل
                                    Toast.makeText(this, "You have already rated this driver", Toast.LENGTH_SHORT).show();
                                } else {
                                    // لا يوجد تقييم، يمكن فتح صفحة التقييم
                                    // تحميل اسم السائق
                                    firestore.collection("users").document(booking.getDriverId()).get()
                                            .addOnSuccessListener(documentSnapshot -> {
                                                if (documentSnapshot.exists()) {
                                                    String driverName = documentSnapshot.getString("name");
                                                    Intent intent = new Intent(this, RateDriverActivity.class);
                                                    intent.putExtra("driverId", booking.getDriverId());
                                                    intent.putExtra("driverName", driverName != null ? driverName : "Driver");
                                                    intent.putExtra("bookingId", booking.getBookingId());
                                                    startActivity(intent);
                                                } else {
                                                    Toast.makeText(this, "Driver information not found", Toast.LENGTH_SHORT).show();
                                                }
                                            })
                                            .addOnFailureListener(e -> {
                                                Toast.makeText(this, "Error loading driver info: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                            });
                                }
                            })
                            .addOnFailureListener(e -> {
                                // في حالة الخطأ، يمكن فتح صفحة التقييم (لنكون آمنين)
                                firestore.collection("users").document(booking.getDriverId()).get()
                                        .addOnSuccessListener(documentSnapshot -> {
                                            if (documentSnapshot.exists()) {
                                                String driverName = documentSnapshot.getString("name");
                                                Intent intent = new Intent(this, RateDriverActivity.class);
                                                intent.putExtra("driverId", booking.getDriverId());
                                                intent.putExtra("driverName", driverName != null ? driverName : "Driver");
                                                intent.putExtra("bookingId", booking.getBookingId());
                                                startActivity(intent);
                                            }
                                        });
                            });
                } else {
                    Toast.makeText(this, "Invalid booking or user information", Toast.LENGTH_SHORT).show();
                }
            } else {
                // للسائق، يمكن عرض تفاصيل الطلب فقط
                Toast.makeText(this, "Request status: " + status, Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // إعادة تحميل البيانات تلقائياً عند العودة للصفحة
        loadPreviousBookings();
    }
}

