package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class SplashActivity extends AppCompatActivity {

    FirebaseAuth auth;
    FirebaseFirestore firestore;
    private static final int SPLASH_DELAY = 2000; // 2 ثانية

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        // الانتظار 2 ثانية ثم التحقق من تسجيل الدخول
        new Handler().postDelayed(() -> {
            if (auth.getCurrentUser() != null) {
                // المستخدم مسجل دخول - التحقق من نوع المستخدم (user أو driver أو admin)
                String email = auth.getCurrentUser().getEmail();
                if (email != null && email.equalsIgnoreCase(AdminLoginActivity.ADMIN_EMAIL)) {
                    startActivity(new Intent(SplashActivity.this, AdminDashboardActivity.class));
                    finish();
                    return;
                }

                String uid = auth.getCurrentUser().getUid();
                firestore.collection("users").document(uid).get()
                        .addOnSuccessListener(documentSnapshot -> {
                            if (documentSnapshot.exists()) {
                                String role = documentSnapshot.getString("role");
                                if ("driver".equals(role)) {
                                    // إذا كان سائق، اذهب إلى Driver Dashboard
                                    startActivity(new Intent(SplashActivity.this, DriverDashboardActivity.class));
                                } else {
                                    // إذا كان مستخدم عادي، اذهب إلى User Dashboard
                                    startActivity(new Intent(SplashActivity.this, UserDashboardActivity.class));
                                }
                            } else {
                                // إذا لم توجد بيانات في Firestore، اذهب إلى Main
                                startActivity(new Intent(SplashActivity.this, MainActivity.class));
                            }
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            // في حالة فشل القراءة، اذهب إلى Main
                            startActivity(new Intent(SplashActivity.this, MainActivity.class));
                            finish();
                        });
            } else {
                // المستخدم غير مسجل دخول - الانتقال لصفحة Main
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
                finish();
            }
        }, SPLASH_DELAY);
    }
}
