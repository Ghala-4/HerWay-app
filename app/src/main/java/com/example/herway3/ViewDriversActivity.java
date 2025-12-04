package com.example.herway3;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;

import java.util.ArrayList;

public class ViewDriversActivity extends AppCompatActivity {

    ListView listDrivers;
    ArrayList<String> driverList;
    ArrayAdapter<String> adapter;

    DatabaseReference driversRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_drivers);

        listDrivers = findViewById(R.id.listDrivers);

        driverList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, driverList);
        listDrivers.setAdapter(adapter);

        // Firebase reference
        driversRef = FirebaseDatabase.getInstance().getReference("drivers");

        driversRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                driverList.clear();

                if (!snapshot.exists()) {
                    driverList.add("No drivers available.");
                    adapter.notifyDataSetChanged();
                    return;
                }

                for (DataSnapshot driverSnap : snapshot.getChildren()) {

                    String name = driverSnap.child("name").getValue(String.class);
                    String carNumber = driverSnap.child("carNumber").getValue(String.class);
                    String status = driverSnap.child("status").getValue(String.class);
                    String area = driverSnap.child("area").getValue(String.class);
                    Long passengers = driverSnap.child("passengers").getValue(Long.class);
                    String carModel = driverSnap.child("carModel").getValue(String.class);

                    String driverInfo =
                            "Name: " + name + "\n" +
                                    "Car: " + carNumber + "\n" +
                                    "Model: " + carModel + "\n" +
                                    "Passengers: " + passengers + "\n" +
                                    "Area: " + area + "\n" +
                                    "Status: " + status;

                    driverList.add(driverInfo);
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ViewDriversActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
