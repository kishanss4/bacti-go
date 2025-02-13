package com.example.firebaseauthapp1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class PatientDashboardActivity extends AppCompatActivity {
    private EditText editTextPatientName, editTextPatientDOB;
    private Button btnSubmitDetails, btnLogout;
    private FirebaseFirestore db;
    private String patientId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_dashboard);

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Get Patient Details from Intent
        String patientName = getIntent().getStringExtra("NAME");
        patientId = getIntent().getStringExtra("ID");

        // Initialize Views
        initializeViews();

        // Setup Click Listeners
        setupClickListeners();
    }

    private void initializeViews() {
        editTextPatientName = findViewById(R.id.editTextPatientName);
        editTextPatientDOB = findViewById(R.id.editTextPatientDOB);
        btnSubmitDetails = findViewById(R.id.btnSubmitDetails);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void setupClickListeners() {
        btnSubmitDetails.setOnClickListener(v -> submitPatientDetails());

        btnLogout.setOnClickListener(v -> {
            startActivity(new Intent(PatientDashboardActivity.this, Login.class));
            finish();
        });
    }

    private void submitPatientDetails() {
        String patientName = editTextPatientName.getText().toString().trim();
        String patientDOB = editTextPatientDOB.getText().toString().trim();

        if (patientName.isEmpty() || patientDOB.isEmpty()) {
            Toast.makeText(this, "Please fill all details", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create patient details map
        Map<String, Object> patientDetails = new HashMap<>();
        patientDetails.put("patientId", patientId);
        patientDetails.put("patientName", patientName);
        patientDetails.put("patientDOB", patientDOB);

        // Save to Firestore
        db.collection("PatientDetails")
                .document(patientId)
                .set(patientDetails)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Details Submitted Successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to Submit Details", Toast.LENGTH_SHORT).show();
                });
    }
}