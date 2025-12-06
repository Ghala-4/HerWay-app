package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.Timestamp;

import java.util.HashMap;

public class RateDriverActivity extends AppCompatActivity {

    RatingBar ratingBar;
    EditText etComment;
    Button btnSubmit;
    TextView tvDriverName;
    FloatingActionButton fabMenu, fabHelp, fabSafety, fabAbout;
    View fabMenuLayout;
    boolean isOpen = false;

    FirebaseAuth auth;
    FirebaseFirestore firestore;
    String driverId;
    String driverName;
    String bookingId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rate_driver);

        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // الحصول على بيانات السائق من Intent
        Intent intent = getIntent();
        if (intent != null) {
            driverId = intent.getStringExtra("driverId");
            driverName = intent.getStringExtra("driverName");
            bookingId = intent.getStringExtra("bookingId");
        }

        ratingBar = findViewById(R.id.ratingBar);
        etComment = findViewById(R.id.etComment);
        btnSubmit = findViewById(R.id.btnSubmitRating);
        tvDriverName = findViewById(R.id.tvDriverName);
        
        // زر الرجوع
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        // عرض اسم السائق
        if (driverName != null && tvDriverName != null) {
            tvDriverName.setText("Rating: " + driverName);
        }

        // التحقق من وجود driverId
        if (driverId == null) {
            Toast.makeText(this, "Driver not selected. Please select a driver first.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        btnSubmit.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            String comment = etComment.getText().toString().trim();

            if (rating == 0) {
                Toast.makeText(this, "Please select a rating", Toast.LENGTH_SHORT).show();
                return;
            }

            if (auth.getCurrentUser() == null) {
                Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
                return;
            }

            String userId = auth.getCurrentUser().getUid();

            // حفظ التقييم في Firestore
            HashMap<String, Object> ratingData = new HashMap<>();
            ratingData.put("userId", userId);
            ratingData.put("driverId", driverId);
            ratingData.put("driverName", driverName);
            ratingData.put("rating", rating);
            ratingData.put("comment", comment.isEmpty() ? "" : comment);
            ratingData.put("createdAt", Timestamp.now());
            
            // ربط التقييم بالطلب إذا كان موجود
            if (bookingId != null && !bookingId.isEmpty()) {
                ratingData.put("bookingId", bookingId);
            }

            // حفظ في collection "ratings"
            firestore.collection("ratings")
                    .add(ratingData)
                    .addOnSuccessListener(documentReference -> {
                        // تحديث حالة الطلب إلى completed إذا كان مربوط
                        if (bookingId != null && !bookingId.isEmpty()) {
                            firestore.collection("bookings").document(bookingId)
                                    .update("status", "completed")
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(this, "Thank you for rating!", Toast.LENGTH_SHORT).show();
                                        finish();
                                    });
                        } else {
                            Toast.makeText(this, "Thank you for rating!", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error submitting rating: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });

        // القائمة العائمة
        fabMenu = findViewById(R.id.fabMenu);
        fabHelp = findViewById(R.id.fabHelp);
        fabSafety = findViewById(R.id.fabSafety);
        fabAbout = findViewById(R.id.fabAbout);
        fabMenuLayout = findViewById(R.id.fabMenuLayout);

        // فتح / إغلاق القائمة
        fabMenu.setOnClickListener(v -> {
            if (isOpen) {
                fabMenuLayout.setVisibility(View.GONE);
            } else {
                fabMenuLayout.setVisibility(View.VISIBLE);
            }
            isOpen = !isOpen;
        });

        // انتقال بين الصفحات
        fabHelp.setOnClickListener(v -> {
            startActivity(new Intent(this, HelpActivity.class));
            fabMenuLayout.setVisibility(View.GONE);
            isOpen = false;
        });

        fabSafety.setOnClickListener(v -> {
            startActivity(new Intent(this, SafetyActivity.class));
            fabMenuLayout.setVisibility(View.GONE);
            isOpen = false;
        });

        fabAbout.setOnClickListener(v -> {
            startActivity(new Intent(this, AboutApp.class));
            fabMenuLayout.setVisibility(View.GONE);
            isOpen = false;
        });
    }
}
