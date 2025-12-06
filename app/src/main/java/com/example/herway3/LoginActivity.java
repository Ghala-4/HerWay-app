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

public class LoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    View btnLogin;
    TextView tvLoginText;
    ProgressBar progressLogin;
    ImageButton btnTogglePassword, btnBack;
    boolean isPasswordVisible = false;

    FirebaseAuth auth;

    // 🔐 حساب الأدمن الثابت
    private static final String ADMIN_EMAIL = "admin@herway.com";
    private static final String ADMIN_PASS  = "1234";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvLoginText = findViewById(R.id.tvLoginText);
        progressLogin = findViewById(R.id.progressLogin);
        btnTogglePassword = findViewById(R.id.btnTogglePassword);
        btnBack = findViewById(R.id.btnBack);

        // زر الرجوع
        btnBack.setOnClickListener(v -> finish());

        auth = FirebaseAuth.getInstance();

        // إظهار/إخفاء كلمة المرور
        btnTogglePassword.setOnClickListener(v -> togglePasswordVisibility());

        // التحقق من تسجيل الدخول السابق
        if (auth.getCurrentUser() != null) {
            startActivity(new Intent(LoginActivity.this, UserDashboardActivity.class));
            finish();
            return;
        }

        btnLogin.setOnClickListener(v -> loginUser());
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String pass  = etPassword.getText().toString().trim();

        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Please enter your email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        // إظهار دائرة التحميل وإخفاء النص
        showLoading(true);

        // ✅ 1) دخول الأدمن فقط (ثابت)
        if (email.equals(ADMIN_EMAIL) && pass.equals(ADMIN_PASS)) {
            Toast.makeText(this, "Welcome Admin!", Toast.LENGTH_SHORT).show();
            showLoading(false);
            startActivity(new Intent(LoginActivity.this, AdminDashboardActivity.class));
            finish();
            return;
        }

        // ✅ 2) دخول المستخدم من Firebase
        auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener(authResult -> {
                    showLoading(false);
                    Intent intent = new Intent(LoginActivity.this, UserDashboardActivity.class);
                    intent.putExtra("showLoginSuccess", true); // Flag لإظهار Snackbar
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    String errorMessage = "Login Failed";
                    if (e.getMessage() != null) {
                        if (e.getMessage().contains("INVALID_LOGIN_CREDENTIALS") || 
                            e.getMessage().contains("wrong-password") ||
                            e.getMessage().contains("user-not-found")) {
                            errorMessage = "Invalid email or password";
                        } else if (e.getMessage().contains("network")) {
                            errorMessage = "Network error. Please check your connection";
                        } else {
                            errorMessage = "Error: " + e.getMessage();
                        }
                    }
                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
                });
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            tvLoginText.setText("");
            btnLogin.setEnabled(false);
            progressLogin.setVisibility(View.VISIBLE);
        } else {
            tvLoginText.setText("Login");
            btnLogin.setEnabled(true);
            progressLogin.setVisibility(View.GONE);
        }
    }

    private void togglePasswordVisibility() {
        if (isPasswordVisible) {
            // إخفاء كلمة المرور
            etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            btnTogglePassword.setImageResource(android.R.drawable.ic_menu_view);
            isPasswordVisible = false;
        } else {
            // إظهار كلمة المرور
            etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            btnTogglePassword.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
            isPasswordVisible = true;
        }
        // نقل المؤشر إلى نهاية النص
        etPassword.setSelection(etPassword.getText().length());
    }
}
