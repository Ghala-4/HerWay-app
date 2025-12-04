/*package com.example.herway3;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class BookCancelActivity extends AppCompatActivity {

    FirebaseFirestore db;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(this); // مهم جداً
        setContentView(R.layout.activity_book_cancel);

        ImageButton btnBack = findViewById(R.id.btnBackBookCancel);
        Button btnBook = findViewById(R.id.btnBook);
        Button btnCancel = findViewById(R.id.btnCancel);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // زر الرجوع
        btnBack.setOnClickListener(v -> onBackPressed());

        // زر الحجز → booked
        btnBook.setOnClickListener(v -> saveStatus("booked"));

        // زر الإلغاء → cancelled
        btnCancel.setOnClickListener(v -> saveStatus("cancelled"));
    }

    private void saveStatus(String status) {

        String uid = auth.getCurrentUser() != null
                ? auth.getCurrentUser().getUid()
                : "defaultUser"; // لو ما فيه تسجيل دخول

        db.collection("bookings")
                .document(uid)  // ثابت + مرتبط بالمستخدم
                .update("status", status)
                .addOnSuccessListener(aVoid ->
                        Toast.makeText(this, "Status: " + status, Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e -> {
                    // لو الوثيقة ما كانت موجودة → يسويها
                    db.collection("bookings")
                            .document(uid)
                            .set(new BookingStatus(status))
                            .addOnSuccessListener(u ->
                                    Toast.makeText(this, "Status saved!", Toast.LENGTH_SHORT).show()
                            )
                            .addOnFailureListener(err ->
                                    Toast.makeText(this, "Error: " + err.getMessage(), Toast.LENGTH_SHORT).show()
                            );
                });
    }

    // موديل بسيط
    public static class BookingStatus {
        public String status;

        public BookingStatus() {}

        public BookingStatus(String status) {
            this.status = status;
        }
    }
}
 */
package com.example.herway3;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class BookCancelActivity extends AppCompatActivity {

    DatabaseReference bookingsRef;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(this);
        setContentView(R.layout.activity_book_cancel);

        ImageButton btnBack = findViewById(R.id.btnBackBookCancel);
        Button btnBook = findViewById(R.id.btnBook);
        Button btnCancel = findViewById(R.id.btnCancel);

        bookingsRef = FirebaseDatabase.getInstance().getReference("bookings");
        auth = FirebaseAuth.getInstance();

        btnBack.setOnClickListener(v -> onBackPressed());

        btnBook.setOnClickListener(v -> saveStatus("booked"));
        btnCancel.setOnClickListener(v -> saveStatus("cancelled"));
    }

    private void saveStatus(String status) {

        String uid = (auth.getCurrentUser() != null)
                ? auth.getCurrentUser().getUid()
                : "defaultUser";

        bookingsRef.child(uid).child("status")
                .setValue(status)
                .addOnSuccessListener(aVoid ->
                        Toast.makeText(this, "Status: " + status, Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}

