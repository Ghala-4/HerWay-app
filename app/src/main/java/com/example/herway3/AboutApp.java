package com.example.herway3;

import androidx.appcompat.app.AppCompatActivity;
import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.widget.ImageButton;
import android.widget.TextView;

public class AboutApp extends AppCompatActivity {

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about_app);

        TextView appName = findViewById(R.id.app_name);
        TextView appDesc = findViewById(R.id.app_desc);
        TextView version = findViewById(R.id.app_version);
        TextView contact = findViewById(R.id.app_contact);

        // زر الرجوع
        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());


        appName.setText("HerWay");
        appDesc.setText("HerWay is a safe and comfortable transportation service designed exclusively for women. "
                + "With flexible monthly or yearly subscriptions, it ensures reliable daily rides with professional female and male drivers.\n\n"
                + "HerWay — Your daily ride with safety and confidence 💕");
        version.setText("Version: 1.0");
        contact.setText("Contact: support@herway.com");
        contact.setMovementMethod(LinkMovementMethod.getInstance());

    }

}
