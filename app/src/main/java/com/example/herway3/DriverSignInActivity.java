package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class DriverSignInActivity extends AppCompatActivity {

    private EditText etDriverEmail, etDriverPassword;
    private View btnDriverLogin;
    private ImageButton btnToggleDriverPassword, btnBack;
    private boolean isPasswordVisible = false;

    FirebaseAuth auth;
    FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_sign_in);

        etDriverEmail = findViewById(R.id.etDriverUsername);
        etDriverPassword = findViewById(R.id.etDriverPassword);
        btnDriverLogin = findViewById(R.id.btnDriverLogin);
        btnToggleDriverPassword = findViewById(R.id.btnToggleDriverPassword);
        btnBack = findViewById(R.id.btnBack);

        // زر الرجوع
        btnBack.setOnClickListener(v -> finish());

        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // إظهار/إخفاء كلمة المرور
        btnToggleDriverPassword.setOnClickListener(v -> togglePasswordVisibility());

        // التحقق من تسجيل الدخول السابق
        if (auth.getCurrentUser() != null) {
            // التحقق من أن المستخدم سائق
            String uid = auth.getCurrentUser().getUid();
            firestore.collection("users").document(uid).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String role = documentSnapshot.getString("role");
                            if ("driver".equals(role)) {
                                Intent intent = new Intent(this, DriverDashboardActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                finish();
                            }
                        }
                    });
        }

        btnDriverLogin.setOnClickListener(v -> loginDriver());
    }

    private void loginDriver() {
        String input = etDriverEmail.getText().toString().trim();
        String password = etDriverPassword.getText().toString().trim();

        if (input.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // التحقق من أن المدخل بريد إلكتروني صحيح
        boolean isEmail = android.util.Patterns.EMAIL_ADDRESS.matcher(input).matches();
        
        if (isEmail) {
            // إذا كان بريد إلكتروني، استخدمه مباشرة
            signInWithEmail(input, password);
        } else {
            // إذا كان اسم مستخدم، نطلب من المستخدم إدخال البريد الإلكتروني
            Toast.makeText(this, "Please enter your email address to login", Toast.LENGTH_LONG).show();
        }
    }

    private void signInWithEmail(String email, String password) {
        // تسجيل دخول السائق عبر Firebase
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    String uid = auth.getCurrentUser().getUid();

                    // التحقق من أن الحساب مسجل كسائق في Firestore
                    firestore.collection("users").document(uid).get()
                            .addOnSuccessListener(documentSnapshot -> {
                                if (documentSnapshot.exists()) {
                                    String role = documentSnapshot.getString("role");
                                    if ("driver".equals(role)) {
                                        Toast.makeText(this, "Driver Login Successful!", Toast.LENGTH_SHORT).show();
                                        Intent intent = new Intent(this, DriverDashboardActivity.class);
                                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                        startActivity(intent);
                                        finish();
                                    } else {
                                        Toast.makeText(this, "This account is not registered as a driver!", Toast.LENGTH_LONG).show();
                                        auth.signOut(); // تسجيل الخروج لأن الحساب ليس سائق
                                    }
                                } else {
                                    Toast.makeText(this, "This account is not registered as a driver!", Toast.LENGTH_LONG).show();
                                    auth.signOut(); // تسجيل الخروج لأن الحساب غير موجود
                                }
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Error checking driver status: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    String errorMessage = "Login Failed";
                    if (e.getMessage() != null) {
                        if (e.getMessage().contains("INVALID_LOGIN_CREDENTIALS") || 
                            e.getMessage().contains("wrong-password") ||
                            e.getMessage().contains("user-not-found")) {
                            errorMessage = "Invalid email or password";
                        } else if (e.getMessage().contains("badly-formatted") || e.getMessage().contains("invalid-email")) {
                            errorMessage = "Invalid email format";
                        } else if (e.getMessage().contains("network")) {
                            errorMessage = "Network error. Please check your connection";
                        } else {
                            errorMessage = "Error: " + e.getMessage();
                        }
                    }
                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
                });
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
