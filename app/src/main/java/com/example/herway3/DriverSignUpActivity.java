package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class DriverSignUpActivity extends AppCompatActivity {

    EditText etDriverName, etDriverEmail, etDriverPhone, etDriverPassword,
            etCarModel, etPlateNumber, etPassengers, etDriverArea;
    Button btnCreateDriverAccount;
    ImageButton btnBackDriver;
    ProgressBar progressCreateDriverAccount;

    FirebaseAuth auth;
    DatabaseReference driversRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_signup);

        // ربط العناصر
        etDriverName     = findViewById(R.id.etDriverName);
        etDriverEmail    = findViewById(R.id.etDriverEmail);
        etDriverPhone    = findViewById(R.id.etDriverPhone);
        etDriverPassword = findViewById(R.id.etDriverPassword);
        etCarModel       = findViewById(R.id.etCarModel);
        etPlateNumber    = findViewById(R.id.etPlateNumber);
        etPassengers     = findViewById(R.id.etPassengers);
        etDriverArea     = findViewById(R.id.etDriverArea);

        btnCreateDriverAccount = findViewById(R.id.btnCreateDriverAccount);
        btnBackDriver          = findViewById(R.id.btnBackDriver);
        progressCreateDriverAccount = findViewById(R.id.progressCreateDriverAccount);

        auth = FirebaseAuth.getInstance();
        driversRef = FirebaseDatabase.getInstance().getReference("drivers");

        // رجوع
        btnBackDriver.setOnClickListener(v -> finish());

        // إنشاء حساب درايفر
        btnCreateDriverAccount.setOnClickListener(v -> createDriver());
    }

    private void createDriver() {

        String name        = etDriverName.getText().toString().trim();
        String email       = etDriverEmail.getText().toString().trim();
        String phone       = etDriverPhone.getText().toString().trim();
        String password    = etDriverPassword.getText().toString().trim();
        String carModel    = etCarModel.getText().toString().trim();
        String plate       = etPlateNumber.getText().toString().trim();
        String passengersStr = etPassengers.getText().toString().trim();
        String area        = etDriverArea.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() ||
                password.isEmpty() || carModel.isEmpty() || plate.isEmpty()
                || passengersStr.isEmpty() || area.isEmpty()) {

            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Invalid email format", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        int passengers;
        try {
            passengers = Integer.parseInt(passengersStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Number of passengers must be a number", Toast.LENGTH_SHORT).show();
            return;
        }

        // إظهار دائرة التحميل وإخفاء النص
        showLoading(true);

        // 1️⃣ تسجيل السائق في Firebase Authentication
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {

                    String uid = auth.getCurrentUser().getUid();

                    // 2️⃣ تخزين بيانات السائق في Realtime Database
                    HashMap<String, Object> driverData = new HashMap<>();
                    driverData.put("driverId", uid);
                    driverData.put("name", name);
                    driverData.put("email", email);
                    driverData.put("phone", phone);
                    driverData.put("carModel", carModel);
                    driverData.put("plateNumber", plate);
                    driverData.put("passengers", passengers);
                    driverData.put("area", area);
                    driverData.put("status", "active");
                    driverData.put("lat", 0);
                    driverData.put("lng", 0);

                    // حفظ البيانات في Database (بدون انتظار)
                    driversRef.child(uid).setValue(driverData)
                            .addOnFailureListener(e -> {
                                // في حالة فشل حفظ البيانات، نعرض رسالة تحذيرية فقط
                                Toast.makeText(this, "Account created but error saving driver data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            });

                    // الانتقال إلى صفحة تسجيل الدخول مباشرة بعد إنشاء الحساب
                    showLoading(false);
                    Toast.makeText(this, "Driver account created successfully!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(DriverSignUpActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    String error = e.getMessage();
                    String errorMessage = "Error creating driver account";
                    
                    if (error != null) {
                        if (error.contains("EMAIL_EXISTS") || error.contains("email-already-in-use")) {
                            errorMessage = "This email is already registered";
                        } else if (error.contains("WEAK_PASSWORD") || error.contains("weak-password")) {
                            errorMessage = "Password is too weak (min 6 characters)";
                        } else if (error.contains("INVALID_EMAIL") || error.contains("invalid-email")) {
                            errorMessage = "Invalid email format";
                        } else if (error.contains("network")) {
                            errorMessage = "Network error. Please check your connection";
                        } else {
                            errorMessage = "Error: " + error;
                        }
                    }
                    
                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
                });
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            btnCreateDriverAccount.setText("");
            btnCreateDriverAccount.setEnabled(false);
            progressCreateDriverAccount.setVisibility(View.VISIBLE);
        } else {
            btnCreateDriverAccount.setText("Create Driver Account");
            btnCreateDriverAccount.setEnabled(true);
            progressCreateDriverAccount.setVisibility(View.GONE);
        }
    }
}
