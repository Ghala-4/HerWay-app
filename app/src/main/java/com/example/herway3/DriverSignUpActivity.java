package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.Timestamp;

import java.util.HashMap;

public class DriverSignUpActivity extends AppCompatActivity {

    EditText etDriverName, etDriverEmail, etDriverPhone, etDriverPassword,
            etCarModel, etPlateNumber, etPassengers, etDriverArea;
    View btnCreateDriverAccount;
    TextView tvCreateDriverAccountText;
    ImageButton btnBackDriver, btnToggleDriverPassword;
    ProgressBar progressCreateDriverAccount;
    boolean isPasswordVisible = false;

    FirebaseAuth auth;
    FirebaseFirestore firestore;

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
        tvCreateDriverAccountText = findViewById(R.id.tvCreateDriverAccountText);
        btnBackDriver          = findViewById(R.id.btnBackDriver);
        progressCreateDriverAccount = findViewById(R.id.progressCreateDriverAccount);
        btnToggleDriverPassword = findViewById(R.id.btnToggleDriverPassword);

        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // رجوع
        btnBackDriver.setOnClickListener(v -> finish());

        // إظهار/إخفاء كلمة المرور
        btnToggleDriverPassword.setOnClickListener(v -> togglePasswordVisibility());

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

        // إنشاء الحساب مباشرة (التحقق من اسم السائق سيحدث بعد المصادقة)
        createDriverAccount(name, email, phone, password, carModel, plate, passengers, area);
    }

    private void createDriverAccount(String name, String email, String phone, String password, 
                                     String carModel, String plate, int passengers, String area) {
        // 1️⃣ تسجيل السائق في Firebase Authentication
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {

                    String uid = auth.getCurrentUser().getUid();

                    // التحقق من أن اسم السائق فريد بعد المصادقة
                    firestore.collection("users")
                            .whereEqualTo("name", name)
                            .limit(1)
                            .get()
                            .addOnSuccessListener(queryDocumentSnapshots -> {
                                if (!queryDocumentSnapshots.isEmpty()) {
                                    // اسم السائق مستخدم، حذف الحساب وإظهار رسالة خطأ
                                    auth.getCurrentUser().delete()
                                            .addOnCompleteListener(deleteTask -> {
                                                showLoading(false);
                                                auth.signOut();
                                                Toast.makeText(this, "This driver name is already taken. Please choose another one.", Toast.LENGTH_LONG).show();
                                            });
                                } else {
                                    // اسم السائق متاح، حفظ البيانات
                                    saveDriverData(uid, name, email, phone, carModel, plate, passengers, area);
                                }
                            })
                            .addOnFailureListener(e -> {
                                // في حالة فشل التحقق، نتابع حفظ البيانات (لتجنب حذف الحساب)
                                saveDriverData(uid, name, email, phone, carModel, plate, passengers, area);
                            });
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

    private void saveDriverData(String uid, String name, String email, String phone, 
                                String carModel, String plate, int passengers, String area) {
        // 2️⃣ تخزين بيانات السائق في Firestore collection "users" مع role = "driver"
        HashMap<String, Object> driverData = new HashMap<>();
        driverData.put("uid", uid);
        driverData.put("username", name); // استخدام username للتوافق مع بنية users
        driverData.put("name", name); // حفظ name للتحقق من التفرد
        driverData.put("email", email);
        driverData.put("phone", phone);
        driverData.put("carModel", carModel);
        driverData.put("plateNumber", plate);
        driverData.put("passengers", passengers);
        driverData.put("area", area);
        driverData.put("neighborhood", area); // حفظ neighborhood أيضاً للتوافق
        driverData.put("role", "driver");
        driverData.put("status", "active");
        driverData.put("lat", 0);
        driverData.put("lng", 0);
        driverData.put("createdAt", Timestamp.now());

        // حفظ البيانات في Firestore collection "users"
        firestore.collection("users").document(uid)
                .set(driverData)
                .addOnSuccessListener(aVoid -> {
                    // الانتقال إلى صفحة السائق مباشرة بعد إنشاء الحساب
                    showLoading(false);
                    Toast.makeText(this, "Driver account created successfully!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(DriverSignUpActivity.this, DriverDashboardActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Toast.makeText(this, "Account created but error saving driver data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            tvCreateDriverAccountText.setText("");
            btnCreateDriverAccount.setEnabled(false);
            progressCreateDriverAccount.setVisibility(View.VISIBLE);
        } else {
            tvCreateDriverAccountText.setText("Create Driver Account");
            btnCreateDriverAccount.setEnabled(true);
            progressCreateDriverAccount.setVisibility(View.GONE);
        }
    }

    private void togglePasswordVisibility() {
        if (isPasswordVisible) {
            // إخفاء كلمة المرور
            etDriverPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            btnToggleDriverPassword.setImageResource(android.R.drawable.ic_menu_view);
            isPasswordVisible = false;
        } else {
            // إظهار كلمة المرور
            etDriverPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            btnToggleDriverPassword.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
            isPasswordVisible = true;
        }
        // نقل المؤشر إلى نهاية النص
        etDriverPassword.setSelection(etDriverPassword.getText().length());
    }
}
