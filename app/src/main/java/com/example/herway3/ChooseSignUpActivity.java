package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ChooseSignUpActivity extends AppCompatActivity {

    Button btnSignUpUser, btnSignUpDriver;
    ImageButton btnBack;
    TextView tvChoose;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_choose_signup);

        // ربط العناصر بالـ XML
        btnSignUpUser = findViewById(R.id.btnSignUpUser);
        btnSignUpDriver = findViewById(R.id.btnSignUpDriver);
        btnBack = findViewById(R.id.btnBack);

        // ✔ العودة للصفحة السابقة
        btnBack.setOnClickListener(v -> finish());

        // ✔ المستخدم → صفحة إنشاء حساب User
        btnSignUpUser.setOnClickListener(v ->
                startActivity(new Intent(ChooseSignUpActivity.this, SignUpActivity.class))
        );

        // ✔ السائق → صفحة إنشاء حساب Driver
        btnSignUpDriver.setOnClickListener(v ->
                startActivity(new Intent(ChooseSignUpActivity.this, DriverSignUpActivity.class))
        );
    }
}
