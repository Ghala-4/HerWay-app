/*package com.example.herway3;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class ApproveSubscriptionsActivity extends AppCompatActivity {

    ListView listSubscriptions;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(this); // مهم جداً
        setContentView(R.layout.activity_approve_subscriptions);

        listSubscriptions = findViewById(R.id.listSubscriptions);
        db = FirebaseFirestore.getInstance();

        loadPendingSubscriptions();
    }

    private void loadPendingSubscriptions() {
        ArrayList<String> subsList = new ArrayList<>();

        db.collection("bookings")
                .get()
                .addOnSuccessListener(query -> {
                    for (DocumentSnapshot doc : query) {
                        String status = doc.getString("status");

                        if (status != null && status.equals("pending")) {
                            subsList.add("User: " + doc.getId() + " - Pending");
                        }
                    }

                    if (subsList.isEmpty()) {
                        subsList.add("No pending bookings");
                    }

                    ArrayAdapter<String> adapter =
                            new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, subsList);
                    listSubscriptions.setAdapter(adapter);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
 */
package com.example.herway3;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class ApproveSubscriptionsActivity extends AppCompatActivity {

    ListView listSubscriptions;
    DatabaseReference bookingsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(this);

        setContentView(R.layout.activity_approve_subscriptions);

        listSubscriptions = findViewById(R.id.listSubscriptions);
        bookingsRef = FirebaseDatabase.getInstance().getReference("bookings");

        loadPendingSubscriptions();
    }

    private void loadPendingSubscriptions() {
        ArrayList<String> subsList = new ArrayList<>();

        bookingsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {

                for (DataSnapshot doc : snapshot.getChildren()) {
                    String status = doc.child("status").getValue(String.class);

                    if (status != null && status.equals("pending")) {
                        subsList.add("User: " + doc.getKey() + " - Pending");
                    }
                }

                if (subsList.isEmpty()) {
                    subsList.add("No pending bookings");
                }

                ArrayAdapter<String> adapter =
                        new ArrayAdapter<>(ApproveSubscriptionsActivity.this,
                                android.R.layout.simple_list_item_1,
                                subsList);

                listSubscriptions.setAdapter(adapter);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(ApproveSubscriptionsActivity.this,
                        "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}

