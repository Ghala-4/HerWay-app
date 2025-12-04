package com.example.herway3;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SubscriptionActivity extends AppCompatActivity {

    EditText etDestination, etDate;
    Button btnConfirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        etDestination = findViewById(R.id.etDestination);
        etDate = findViewById(R.id.etDate);
        btnConfirm = findViewById(R.id.btnConfirmBooking);

        btnConfirm.setOnClickListener(v -> {
            String dest = etDestination.getText().toString().trim();
            String date = etDate.getText().toString().trim();

            if (dest.isEmpty() || date.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Booking sent successfully!", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}

