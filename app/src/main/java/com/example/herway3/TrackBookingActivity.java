package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

public class TrackBookingActivity extends AppCompatActivity {

    TextView tvStatus, tvDriverInfo, tvApprovalStatus;
    ProgressBar progressBar;
    View btnEndSubscription;
    FloatingActionButton fabMenu, fabHelp, fabSafety, fabAbout;
    View fabMenuLayout;
    boolean isOpen = false;

    FirebaseFirestore firestore;
    FirebaseAuth auth;
    String bookingId;
    ListenerRegistration bookingListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_track_booking);

        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // استلام bookingId من Intent
        bookingId = getIntent().getStringExtra("bookingId");

        tvStatus = findViewById(R.id.tvBookingStatus);
        tvDriverInfo = findViewById(R.id.tvDriverInfo);
        tvApprovalStatus = findViewById(R.id.tvApprovalStatus);
        progressBar = findViewById(R.id.progressBar);
        btnEndSubscription = findViewById(R.id.btnEndSubscription);

        // زر الرجوع
        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // FAB Menu
        fabMenu = findViewById(R.id.fabMenu);
        fabHelp = findViewById(R.id.fabHelp);
        fabSafety = findViewById(R.id.fabSafety);
        fabAbout = findViewById(R.id.fabAbout);
        fabMenuLayout = findViewById(R.id.fabMenuLayout);

        if (fabMenu != null && fabMenuLayout != null) {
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

        // تحميل بيانات الطلب
        if (bookingId != null && !bookingId.isEmpty()) {
            loadBookingDetails();
        } else {
            tvStatus.setText("Booking ID not provided!");
            if (progressBar != null) {
                progressBar.setVisibility(View.GONE);
            }
        }
    }

    private void loadBookingDetails() {
        if (bookingId == null || bookingId.isEmpty()) {
            return;
        }

        if (progressBar != null) {
            progressBar.setVisibility(View.VISIBLE);
        }

        // الاستماع للتغييرات في الطلب في الوقت الفعلي
        bookingListener = firestore.collection("bookings").document(bookingId)
                .addSnapshotListener(this, (documentSnapshot, e) -> {
                    if (progressBar != null) {
                        progressBar.setVisibility(View.GONE);
                    }

                    if (e != null) {
                        Toast.makeText(this, "Error loading booking: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

                    if (documentSnapshot != null && documentSnapshot.exists()) {
                        updateBookingInfo(documentSnapshot);
                    } else {
                        tvStatus.setText("Booking not found");
                        tvDriverInfo.setText("Driver: Not Assigned");
                        if (tvApprovalStatus != null) {
                            tvApprovalStatus.setVisibility(View.GONE);
                        }
                    }
                });
    }

    private void updateBookingInfo(DocumentSnapshot document) {
        String status = document.getString("status");
        String driverId = document.getString("driverId");
        String selectedDriverId = document.getString("selectedDriverId");
        Boolean driverAccepted = document.getBoolean("driverAccepted");
        Boolean userAccepted = document.getBoolean("userAccepted");
        String userId = document.getString("userId");
        String destination = document.getString("destination");
        String date = document.getString("date");

        // عرض حالة الطلب
        if (tvStatus != null) {
            String statusText = "Status: ";
            if (status != null) {
                switch (status) {
                    case "pending_driver":
                        statusText += "Waiting for driver";
                        break;
                    case "pending_user":
                        statusText += "Waiting for user approval";
                        break;
                    case "accepted":
                        statusText += "✅ Contract Confirmed";
                        break;
                    case "rejected":
                        statusText += "❌ Rejected";
                        break;
                    case "completed":
                        statusText += "✅ Completed";
                        break;
                    case "cancelled_by_user":
                        statusText += "❌ Cancelled by user";
                        break;
                    case "cancelled":
                        statusText += "❌ Cancelled";
                        break;
                    default:
                        statusText += status;
                }
            }
            tvStatus.setText(statusText);
        }

        boolean canEnd = false;
        if (auth.getCurrentUser() != null &&
                userId != null &&
                userId.equals(auth.getCurrentUser().getUid())) {
            if (status != null && (status.equals("pending_driver")
                    || status.equals("pending_user")
                    || status.equals("accepted"))) {
                canEnd = true;
            }
        }

        if (btnEndSubscription != null) {
            btnEndSubscription.setVisibility(canEnd ? View.VISIBLE : View.GONE);
            if (canEnd) {
                btnEndSubscription.setOnClickListener(v -> confirmEndSubscription());
            }
        }

        // عرض حالة الموافقة
        if (tvApprovalStatus != null) {
            StringBuilder approvalText = new StringBuilder();
            
            if (driverAccepted != null && driverAccepted) {
                approvalText.append("✅ Driver Approved\n");
            } else {
                approvalText.append("⏳ Waiting for Driver Approval\n");
            }

            if (userAccepted != null && userAccepted) {
                approvalText.append("✅ User Approved");
            } else {
                approvalText.append("⏳ Waiting for User Approval");
            }

            tvApprovalStatus.setText(approvalText.toString());
            tvApprovalStatus.setVisibility(View.VISIBLE);
        }

        // عرض معلومات السائق
        String actualDriverId = (driverId != null && !driverId.isEmpty()) ? driverId : selectedDriverId;
        
        if (actualDriverId != null && !actualDriverId.isEmpty()) {
            // تحميل معلومات السائق
            firestore.collection("users").document(actualDriverId).get()
                    .addOnSuccessListener(driverSnapshot -> {
                        if (driverSnapshot.exists() && tvDriverInfo != null) {
                            String driverName = driverSnapshot.getString("name");
                            String driverEmail = driverSnapshot.getString("email");
                            String driverPhone = driverSnapshot.getString("phone");
                            String carModel = driverSnapshot.getString("carModel");
                            
                            String driverInfo = "Driver: " + (driverName != null ? driverName : "N/A") + "\n" +
                                    "Email: " + (driverEmail != null ? driverEmail : "N/A") + "\n" +
                                    "Phone: " + (driverPhone != null ? driverPhone : "N/A") + "\n" +
                                    "Car: " + (carModel != null ? carModel : "N/A");
                            
                            if (destination != null && !destination.isEmpty()) {
                                driverInfo += "\n\nDestination: " + destination;
                            }
                            if (date != null && !date.isEmpty()) {
                                driverInfo += "\nDate: " + date;
                            }
                            
                            tvDriverInfo.setText(driverInfo);
                        } else if (tvDriverInfo != null) {
                            tvDriverInfo.setText("Driver information not available");
                        }
                    })
                    .addOnFailureListener(e -> {
                        if (tvDriverInfo != null) {
                            tvDriverInfo.setText("Driver: Not Assigned");
                        }
                    });
        } else {
            if (tvDriverInfo != null) {
                String driverInfo = "Driver: Not Assigned";
                if (destination != null && !destination.isEmpty()) {
                    driverInfo += "\n\nDestination: " + destination;
                }
                if (date != null && !date.isEmpty()) {
                    driverInfo += "\nDate: " + date;
                }
                tvDriverInfo.setText(driverInfo);
            }
        }
    }

    private void closeMenu() {
        if (fabMenuLayout != null) {
        fabMenuLayout.setVisibility(View.GONE);
        }
        isOpen = false;
    }

    private void confirmEndSubscription() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("End Subscription")
                .setMessage("Are you sure you want to end this subscription?")
                .setPositiveButton("End", (dialog, which) -> endSubscription())
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void endSubscription() {
        if (bookingId == null) return;
        progressBar.setVisibility(View.VISIBLE);
        firestore.collection("bookings").document(bookingId)
                .update(
                        "status", "cancelled_by_user",
                        "userAccepted", false,
                        "driverAccepted", false,
                        "selectedDriverId", null,
                        "driverId", null,
                        "endedByUser", true
                )
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Subscription ended successfully", Toast.LENGTH_SHORT).show();
                    progressBar.setVisibility(View.GONE);
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed to end subscription: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // إلغاء الاشتراك في الاستماع للتغييرات
        if (bookingListener != null) {
            bookingListener.remove();
        }
    }
}
