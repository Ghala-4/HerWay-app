package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class SplashActivity extends AppCompatActivity {

    FirebaseAuth auth;
    private static final int SPLASH_DELAY = 2000; // 2 ثانية

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        auth = FirebaseAuth.getInstance();

        // الانتظار 2 ثانية ثم التحقق من تسجيل الدخول
        new Handler().postDelayed(() -> {
            if (auth.getCurrentUser() != null) {
                // المستخدم مسجل دخول - اذهب مباشرة للـ UserDashboard
                // الـ UserDashboard نفسه سيتحقق من نوع المستخدم إذا لزم الأمر
                startActivity(new Intent(SplashActivity.this, UserDashboardActivity.class));
            } else {
                // المستخدم غير مسجل دخول - الانتقال لصفحة Main
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            }
            finish();
        }, SPLASH_DELAY);
    }
}
