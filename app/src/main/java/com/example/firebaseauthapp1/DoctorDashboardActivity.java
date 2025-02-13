package com.example.firebaseauthapp1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.google.firebase.auth.FirebaseAuth;

public class DoctorDashboardActivity extends AppCompatActivity {
    private EditText etJustification;
    private Button btnSubmitJustification, btnLogout;
    private CardView alertCard1, alertCard2, alertCard3;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_dashboard);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Initialize views
        initializeViews();

        // Set up click listeners
        setupClickListeners();
    }

    private void initializeViews() {
        etJustification = findViewById(R.id.etJustification);
        btnSubmitJustification = findViewById(R.id.btnSubmitJustification);
        btnLogout = findViewById(R.id.btnLogout);
        alertCard1 = findViewById(R.id.alertCard1);
        alertCard2 = findViewById(R.id.alertCard2);
        alertCard3 = findViewById(R.id.alertCard3);
    }

    private void setupClickListeners() {
        btnSubmitJustification.setOnClickListener(v -> submitJustification());

        btnLogout.setOnClickListener(v -> logoutUser());

        // Add click listeners for alert cards
        alertCard1.setOnClickListener(v -> handleAlertClick("Patient Type Mismatch"));
        alertCard2.setOnClickListener(v -> handleAlertClick("Non-recommended Antibiotic"));
        alertCard3.setOnClickListener(v -> handleAlertClick("Escalation Required"));
    }

    private void submitJustification() {
        String justification = etJustification.getText().toString().trim();
        if (justification.isEmpty()) {
            Toast.makeText(this, "Please provide justification", Toast.LENGTH_SHORT).show();
            return;
        }

        // TODO: Send justification to backend server
        Toast.makeText(this, "Justification submitted successfully", Toast.LENGTH_SHORT).show();
        etJustification.setText("");
    }

    private void handleAlertClick(String alertType) {
        // TODO: Show detailed information about the alert
        Toast.makeText(this, "Viewing details for: " + alertType, Toast.LENGTH_SHORT).show();
    }

    private void logoutUser() {
        mAuth.signOut();
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

        // Redirect user to login screen
        Intent intent = new Intent(DoctorDashboardActivity.this, Login.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
