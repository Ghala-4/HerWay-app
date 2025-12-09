package com.example.herway3;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;

public class AddDriverActivity extends AppCompatActivity {

    EditText etDriverName, etCarNumber, etPhone, etCarModel, etPlateNumber, etPassengers, etArea;
    View btnSaveDriver;
    TextView tvSaveText;
    ProgressBar progressSave;
    TextView tvTitle;

    FirebaseFirestore firestore;

    boolean isEdit = false;
    String editDriverId = null;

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
        tvSaveText = findViewById(R.id.tvSaveText);
        progressSave = findViewById(R.id.progressSave);
        tvTitle = findViewById(R.id.tvTitle);

        firestore = FirebaseFirestore.getInstance();

        // check edit mode
        if (getIntent() != null && getIntent().getBooleanExtra("isEdit", false)) {
            isEdit = true;
            editDriverId = getIntent().getStringExtra("driverId");
            String name = getIntent().getStringExtra("name");
            String carModel = getIntent().getStringExtra("carModel");
            int passengers = getIntent().getIntExtra("passengers", 0);
            String area = getIntent().getStringExtra("area");
            String phone = getIntent().getStringExtra("phone");
            String carNumber = getIntent().getStringExtra("carNumber");
            String plateNumber = getIntent().getStringExtra("plateNumber");

            if (tvTitle != null) tvTitle.setText("Edit Driver");
            if (tvSaveText != null) tvSaveText.setText("Update Driver");

            if (name != null) etDriverName.setText(name);
            if (carModel != null) etCarModel.setText(carModel);
            if (area != null) etArea.setText(area);
            if (phone != null) etPhone.setText(phone);
            if (carNumber != null) etCarNumber.setText(carNumber);
            if (plateNumber != null) etPlateNumber.setText(plateNumber);
            if (passengers > 0) etPassengers.setText(String.valueOf(passengers));
        }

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

            setLoading(true);

            // تحقق من تكرار carNumber
            firestore.collection("users")
                    .whereEqualTo("carNumber", carNum)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        boolean duplicated = false;
                        if (!queryDocumentSnapshots.isEmpty()) {
                            for (com.google.firebase.firestore.QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                                String docId = doc.getId();
                                if (isEdit) {
                                    if (!docId.equals(editDriverId)) {
                                        duplicated = true;
                                        break;
                                    }
                                } else {
                                    duplicated = true;
                                    break;
                                }
                            }
                        }

                        if (duplicated) {
                            Toast.makeText(this, "Car number already exists", Toast.LENGTH_LONG).show();
                            setLoading(false);
                            return;
                        }

                        HashMap<String, Object> driverData = new HashMap<>();
                        driverData.put("name", name);
                        driverData.put("username", name);
                        driverData.put("carNumber", carNum);
                        driverData.put("carModel", model);
                        driverData.put("plateNumber", plate);
                        driverData.put("passengers", Integer.parseInt(passengers));
                        driverData.put("area", area);
                        driverData.put("neighborhood", area);
                        driverData.put("phone", phone);
                        driverData.put("status", "active");
                        driverData.put("lat", 0);
                        driverData.put("lng", 0);
                        driverData.put("role", "driver");

                        if (isEdit && editDriverId != null) {
                            firestore.collection("users").document(editDriverId)
                                    .update(driverData)
                                    .addOnSuccessListener(unused -> {
                                        Toast.makeText(this, "Driver updated successfully!", Toast.LENGTH_SHORT).show();
                                        finish();
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                        setLoading(false);
                                    });
                        } else {
                            // إنشاء وثيقة جديدة في Firestore collection "users"
                            String driverId = firestore.collection("users").document().getId();
                            driverData.put("uid", driverId);
                            driverData.put("driverId", driverId);
                            driverData.put("createdAt", Timestamp.now());

                            firestore.collection("users").document(driverId)
                                    .set(driverData)
                                    .addOnSuccessListener(unused -> {
                                        Toast.makeText(this, "Driver added successfully!", Toast.LENGTH_SHORT).show();
                                        finish();
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                        setLoading(false);
                                    });
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error checking car number: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        setLoading(false);
                    });
        });
    }

    private void setLoading(boolean loading) {
        if (loading) {
            btnSaveDriver.setEnabled(false);
            if (tvSaveText != null) tvSaveText.setText("");
            if (progressSave != null) progressSave.setVisibility(View.VISIBLE);
        } else {
            btnSaveDriver.setEnabled(true);
            if (tvSaveText != null) tvSaveText.setText("Save Driver");
            if (progressSave != null) progressSave.setVisibility(View.GONE);
        }
    }
}
