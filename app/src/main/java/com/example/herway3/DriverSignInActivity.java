package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class DriverSignInActivity extends AppCompatActivity {

    private EditText etDriverEmail, etDriverPassword;
    private Button btnDriverLogin;

    FirebaseAuth auth;
    DatabaseReference driversRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_sign_in);

        etDriverEmail = findViewById(R.id.etDriverUsername);
        etDriverPassword = findViewById(R.id.etDriverPassword);
        btnDriverLogin = findViewById(R.id.btnDriverLogin);

        auth = FirebaseAuth.getInstance();
        driversRef = FirebaseDatabase.getInstance().getReference("drivers");

        // التحقق من تسجيل الدخول السابق
        if (auth.getCurrentUser() != null) {
            // التحقق من أن المستخدم سائق
            String uid = auth.getCurrentUser().getUid();
            driversRef.child(uid).get().addOnSuccessListener(snapshot -> {
                if (snapshot.exists()) {
                    startActivity(new Intent(this, DriverDashboardActivity.class));
                    finish();
                }
            });
        }

        btnDriverLogin.setOnClickListener(v -> loginDriver());
    }

    private void loginDriver() {
        String email = etDriverEmail.getText().toString().trim();
        String password = etDriverPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // تسجيل دخول السائق عبر Firebase
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    String uid = auth.getCurrentUser().getUid();

                    // التحقق من أن الحساب مسجل كسائق
                    driversRef.child(uid).get().addOnSuccessListener(snapshot -> {
                        if (snapshot.exists()) {
                            Toast.makeText(this, "Driver Login Successful!", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(this, DriverDashboardActivity.class));
                            finish();
                        } else {
                            Toast.makeText(this, "This account is not registered as a driver!", Toast.LENGTH_LONG).show();
                            auth.signOut(); // تسجيل الخروج لأن الحساب ليس سائق
                        }
                    }).addOnFailureListener(e -> {
                        Toast.makeText(this, "Error checking driver status", Toast.LENGTH_SHORT).show();
                    });
                })
                .addOnFailureListener(e -> {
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
}
