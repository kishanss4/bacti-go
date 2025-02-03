package com.example.firebaseauthapp1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {
    private TextView textUserEmail;
    private Button btnLogout;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Firebase Authentication
        mAuth = FirebaseAuth.getInstance();

        // Initialize Views
        textUserEmail = findViewById(R.id.textUserEmail);
        btnLogout = findViewById(R.id.btnLogout);

        // Get Current User
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            textUserEmail.setText("Welcome: " + currentUser.getEmail());
        }

        // Logout Button Click Listener
        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(MainActivity.this, Login.class));
            finish();
        });
    }
}