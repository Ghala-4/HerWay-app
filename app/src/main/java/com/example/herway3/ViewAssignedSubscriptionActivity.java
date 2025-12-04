package com.example.herway3;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ViewAssignedSubscriptionActivity extends AppCompatActivity {

    TextView tvUser, tvDestination, tvDate, tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_assigned_subscription);

        tvUser = findViewById(R.id.tvUserName);
        tvDestination = findViewById(R.id.tvDestination);
        tvDate = findViewById(R.id.tvDate);
        tvStatus = findViewById(R.id.tvStatus);

        // بيانات مؤقتة
        tvUser.setText("User: Fatimah");
        tvDestination.setText("Destination: University");
        tvDate.setText("Date: 25/02/2025");
        tvStatus.setText("Status: Approved");
    }
}
