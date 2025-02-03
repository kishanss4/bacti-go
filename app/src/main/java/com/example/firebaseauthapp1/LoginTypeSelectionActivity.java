package com.example.firebaseauthapp1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class LoginTypeSelectionActivity extends AppCompatActivity {
    private Button btnPatient, btnNurse, btnDoctor, btnLogout;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_type_selection);

        // Initialize Firebase Authentication
        mAuth = FirebaseAuth.getInstance();

        // Initialize Views
        btnPatient = findViewById(R.id.btnPatient);
        btnNurse = findViewById(R.id.btnNurse);
        btnDoctor = findViewById(R.id.btnDoctor);
        btnLogout = findViewById(R.id.btnLogout);

        // Set Click Listeners
        setupClickListeners();
    }

    private void setupClickListeners() {
        // Patient Option
        btnPatient.setOnClickListener(v -> {
            Intent intent = new Intent(LoginTypeSelectionActivity.this, RoleAuthActivity.class);
            intent.putExtra("ROLE", "Patient");
            startActivity(intent);
            finish();
        });

        // Nurse Option
        btnNurse.setOnClickListener(v -> {
            Intent intent = new Intent(LoginTypeSelectionActivity.this, RoleAuthActivity.class);
            intent.putExtra("ROLE", "Nurse");
            startActivity(intent);
            finish();
        });

        // Doctor Option
        btnDoctor.setOnClickListener(v -> {
            Intent intent = new Intent(LoginTypeSelectionActivity.this, RoleAuthActivity.class);
            intent.putExtra("ROLE", "Doctor");
            startActivity(intent);
            finish();
        });

        // Logout Option
        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(LoginTypeSelectionActivity.this, Login.class));
            finish();
        });
    }
}