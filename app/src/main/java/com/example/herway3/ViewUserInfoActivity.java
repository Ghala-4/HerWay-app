package com.example.herway3;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ViewUserInfoActivity extends AppCompatActivity {

    ListView listUsers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_users);

        listUsers = findViewById(R.id.listUsers);

        // بيانات مؤقتة (بدون قاعدة بيانات)
        ArrayList<String> users = new ArrayList<>();
        users.add("User 1 - user1@gmail.com");
        users.add("User 2 - user2@gmail.com");
        users.add("User 3 - user3@gmail.com");

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, users);

        listUsers.setAdapter(adapter);
    }
}
