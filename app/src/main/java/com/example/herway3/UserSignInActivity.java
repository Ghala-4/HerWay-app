package com.example.herway3;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class UserSignInActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_sign_in);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // ✅ شرط الأدمن
            if (username.equals("admin") && password.equals("1234")) {
                Intent adminIntent = new Intent(UserSignInActivity.this, AdminDashboardActivity.class);
                startActivity(adminIntent);
                finish();
            } else {
                // ✅ المستخدم العادي
                Intent userIntent = new Intent(UserSignInActivity.this, UserDashboardActivity.class);
                startActivity(userIntent);
                finish();
            }
        });
    }
}
