package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

public class ChooseActivity extends AppCompatActivity {

    View btnLoginUser, btnLoginDriver, btnLoginAdmin;
    ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choose);

        btnLoginUser = findViewById(R.id.btnLoginUser);
        btnLoginDriver = findViewById(R.id.btnLoginDriver);
        btnLoginAdmin = findViewById(R.id.btnLoginAdmin);
        btnBack = findViewById(R.id.btnBack);

        // زر الرجوع
        btnBack.setOnClickListener(v -> finish());

        // ✅ زر المستخدم يفتح صفحة تسجيل الدخول العادية
        btnLoginUser.setOnClickListener(v ->
                startActivity(new Intent(ChooseActivity.this, LoginActivity.class))
        );

        // ✅ زر السائق يفتح صفحة تسجيل دخول السائق
        btnLoginDriver.setOnClickListener(v ->
                startActivity(new Intent(ChooseActivity.this, DriverSignInActivity.class))
        );

        // ✅ زر الأدمن يفتح صفحة تسجيل دخول الأدمن
        btnLoginAdmin.setOnClickListener(v ->
                startActivity(new Intent(ChooseActivity.this, AdminLoginActivity.class))
        );
    }
}
