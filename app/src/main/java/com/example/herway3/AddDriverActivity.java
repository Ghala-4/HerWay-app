package com.example.herway3;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class AddDriverActivity extends AppCompatActivity {

    EditText etDriverName, etCarNumber, etPhone, etCarModel, etPlateNumber, etPassengers, etArea;
    Button btnSaveDriver;

    DatabaseReference driversRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_driver);

        // ربط EditTexts بـ XML
        etDriverName = findViewById(R.id.etDriverName);
        etCarNumber = findViewById(R.id.etCarNumber);
        etPhone = findViewById(R.id.etPhone);
        etCarModel = findViewById(R.id.etCarModel);
        etPlateNumber = findViewById(R.id.etPlateNumber);
        etPassengers = findViewById(R.id.etPassengers);
        etArea = findViewById(R.id.etArea);

        btnSaveDriver = findViewById(R.id.btnSaveDriver);

        // 🔥 Firebase Reference
        driversRef = FirebaseDatabase.getInstance().getReference("drivers");

        btnSaveDriver.setOnClickListener(v -> {

            String name = etDriverName.getText().toString().trim();
            String carNum = etCarNumber.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String model = etCarModel.getText().toString().trim();
            String plate = etPlateNumber.getText().toString().trim();
            String passengers = etPassengers.getText().toString().trim();
            String area = etArea.getText().toString().trim();

            // التحقق من الحقول
            if (name.isEmpty() || carNum.isEmpty() || phone.isEmpty() ||
                    model.isEmpty() || plate.isEmpty() || passengers.isEmpty() || area.isEmpty()) {

                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // 🔥 Generate Driver ID
            String driverId = driversRef.push().getKey();

            if (driverId == null) {
                Toast.makeText(this, "Error generating ID!", Toast.LENGTH_SHORT).show();
                return;
            }

            // 🔥 Save Driver Data
            HashMap<String, Object> driverData = new HashMap<>();
            driverData.put("driverId", driverId);
            driverData.put("name", name);
            driverData.put("carNumber", carNum);
            driverData.put("phone", phone);
            driverData.put("carModel", model);
            driverData.put("plateNumber", plate);
            driverData.put("passengers", Integer.parseInt(passengers));
            driverData.put("area", area);
            driverData.put("status", "active");

            // Optional: موقع السائق (مستقبلاً)
            driverData.put("lat", 0);
            driverData.put("lng", 0);

            driversRef.child(driverId).setValue(driverData)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Driver added successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show()
                    );
        });
    }
}
