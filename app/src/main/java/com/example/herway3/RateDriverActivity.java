package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class RateDriverActivity extends AppCompatActivity {

    RatingBar ratingBar;
    EditText etComment;
    Button btnSubmit;
    FloatingActionButton fabMenu, fabHelp, fabSafety, fabAbout;
    View fabMenuLayout;
    boolean isOpen = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rate_driver);

        ratingBar = findViewById(R.id.ratingBar);
        etComment = findViewById(R.id.etComment);
        btnSubmit = findViewById(R.id.btnSubmitRating);

        btnSubmit.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            String comment = etComment.getText().toString().trim();
            Toast.makeText(this, "Thank you for rating!", Toast.LENGTH_SHORT).show();
            finish();
        });

        // القائمة العائمة
        fabMenu = findViewById(R.id.fabMenu);
        fabHelp = findViewById(R.id.fabHelp);
        fabSafety = findViewById(R.id.fabSafety);
        fabAbout = findViewById(R.id.fabAbout);
        fabMenuLayout = findViewById(R.id.fabMenuLayout);

        // فتح / إغلاق القائمة
        fabMenu.setOnClickListener(v -> {
            if (isOpen) {
                fabMenuLayout.setVisibility(View.GONE);
            } else {
                fabMenuLayout.setVisibility(View.VISIBLE);
            }
            isOpen = !isOpen;
        });

        // انتقال بين الصفحات
        fabHelp.setOnClickListener(v -> {
            startActivity(new Intent(this, HelpActivity.class));
            fabMenuLayout.setVisibility(View.GONE);
            isOpen = false;
        });

        fabSafety.setOnClickListener(v -> {
            startActivity(new Intent(this, SafetyActivity.class));
            fabMenuLayout.setVisibility(View.GONE);
            isOpen = false;
        });

        fabAbout.setOnClickListener(v -> {
            startActivity(new Intent(this, AboutApp.class));
            fabMenuLayout.setVisibility(View.GONE);
            isOpen = false;
        });
    }
}
