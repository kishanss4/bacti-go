package com.example.firebaseauthapp1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class RoleDashboardActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_dashboard);

        // Initialize Firebase Authentication
        mAuth = FirebaseAuth.getInstance();

        // Get Role Details from Intent
        String role = getIntent().getStringExtra("ROLE");
        String name = getIntent().getStringExtra("NAME");
        String id = getIntent().getStringExtra("ID");

        // Initialize Views
        TextView textWelcome = findViewById(R.id.textWelcome);
        Button btnLogout = findViewById(R.id.btnLogout);

        // Set Welcome Message
        textWelcome.setText(String.format("Hi %s, %s (ID: %s)", role, name, id));

        // Logout Button Click Listener
        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(RoleDashboardActivity.this, Login.class));
            finish();
        });
    }
}