package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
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

public class SignUpActivity extends AppCompatActivity {

    EditText etUsername, etEmail, etPassword, etNeighborhood;
    View btnCreateAccount;
    TextView tvCreateAccountText;
    ProgressBar progressCreateAccount;
    ImageButton btnTogglePassword, btnBack;
    boolean isPasswordVisible = false;

    FirebaseAuth auth;
    FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etNeighborhood = findViewById(R.id.etNeighborhood);
        btnCreateAccount = findViewById(R.id.btnCreateAccount);
        tvCreateAccountText = findViewById(R.id.tvCreateAccountText);
        progressCreateAccount = findViewById(R.id.progressCreateAccount);
        btnTogglePassword = findViewById(R.id.btnTogglePassword);
        btnBack = findViewById(R.id.btnBack);

        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // زر الرجوع
        btnBack.setOnClickListener(v -> finish());

        // إظهار/إخفاء كلمة المرور
        btnTogglePassword.setOnClickListener(v -> togglePasswordVisibility());

        btnCreateAccount.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String neighborhood = etNeighborhood.getText().toString().trim();

            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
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

            // إظهار دائرة التحميل وإخفاء النص
            showLoading(true);

            // إنشاء الحساب مباشرة (التحقق من اسم المستخدم سيحدث بعد المصادقة)
            createUserAccount(username, email, password, neighborhood);
        });
    }

    private void createUserAccount(String username, String email, String password, String neighborhood) {
        // إنشاء حساب جديد في Firebase Authentication
        auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            String uid = auth.getCurrentUser().getUid();
                            Log.d("SignUp", "User created in Auth with UID: " + uid);

                            // التحقق من أن اسم المستخدم فريد بعد المصادقة
                            firestore.collection("users")
                                    .whereEqualTo("username", username)
                                    .limit(1)
                                    .get()
                                    .addOnSuccessListener(queryDocumentSnapshots -> {
                                        if (!queryDocumentSnapshots.isEmpty()) {
                                            // اسم المستخدم مستخدم، حذف الحساب وإظهار رسالة خطأ
                                            auth.getCurrentUser().delete()
                                                    .addOnCompleteListener(deleteTask -> {
                                                        showLoading(false);
                                                        auth.signOut();
                                                        Toast.makeText(this, "This username is already taken. Please choose another one.", Toast.LENGTH_LONG).show();
                                                    });
                                        } else {
                                            // اسم المستخدم متاح، حفظ البيانات
                                            saveUserData(uid, username, email, neighborhood);
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        // في حالة فشل التحقق، نتابع حفظ البيانات (لتجنب حذف الحساب)
                                        Log.e("SignUp", "Error checking username: " + e.getMessage(), e);
                                        saveUserData(uid, username, email, neighborhood);
                                    });

                        } else {
                            showLoading(false);
                            Exception exception = task.getException();
                            String errorMessage = "Error creating account";
                            
                            if (exception != null && exception.getMessage() != null) {
                                String error = exception.getMessage();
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
                        }
                    });

    }

    private void saveUserData(String uid, String username, String email, String neighborhood) {
        // حفظ بيانات المستخدم في Firestore - collection "users"
        HashMap<String, Object> user = new HashMap<>();
        user.put("uid", uid);
        user.put("username", username);
        user.put("email", email);
        user.put("neighborhood", neighborhood);
        user.put("role", "user");
        user.put("createdAt", Timestamp.now());

        Log.d("SignUp", "Attempting to save user data to Firestore...");
        Log.d("SignUp", "User data: " + user.toString());

        // إضافة المستخدم إلى collection "users" في Firestore
        firestore.collection("users").document(uid)
                .set(user)
                .addOnSuccessListener(aVoid -> {
                    Log.d("SignUp", "User data saved successfully to Firestore!");
                    showLoading(false);
                    Toast.makeText(this, "Account Created Successfully!", Toast.LENGTH_SHORT).show();
                    // الانتقال إلى صفحة Home (UserDashboard)
                    Intent intent = new Intent(SignUpActivity.this, UserDashboardActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    showLoading(false);
                    Log.e("SignUp", "Error saving user data to Firestore: " + e.getMessage(), e);
                    Toast.makeText(this, "Error saving user data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            tvCreateAccountText.setText("");
            btnCreateAccount.setEnabled(false);
            progressCreateAccount.setVisibility(View.VISIBLE);
        } else {
            tvCreateAccountText.setText("Create Account");
            btnCreateAccount.setEnabled(true);
            progressCreateAccount.setVisibility(View.GONE);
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
