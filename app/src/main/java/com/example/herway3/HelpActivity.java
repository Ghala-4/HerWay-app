package com.example.herway3;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.ImageButton;

public class HelpActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);

        // زر الرجوع
        ImageButton btnBack = findViewById(R.id.btnBackHelp);
        btnBack.setOnClickListener(v -> finish());

        // نص المساعدة
        TextView helpText = findViewById(R.id.helpText);
        helpText.setText("If you need help, contact support at support@herway.com\n\n" +
                "You can also visit our FAQ page or call 800-123-456.\n\n" +
                "We’re here to make your ride safe and comfortable 💕");
    }
}
