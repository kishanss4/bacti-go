package com.example.firebaseauthapp1;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;

public class DoctorDashboardActivity extends AppCompatActivity {
    private static final String TAG = "DoctorDashboardActivity";

    private EditText etPatientId, etJustification;
    private Button btnSearch, btnSubmitJustification;
    private TextView tvPatientName, tvDiagnosis, tvAntibioticPrescribed, tvPrescriptionFrequency;
    private LinearLayout patientDetailsSection, alertsSection;
    private ImageButton btnBack, btnLogout;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_dashboard);

        // Initialize Firebase Firestore with offline persistence
        initializeFirebase();

        // Initialize Views
        initializeViews();

        // Retrieve Doctor's name and ID from Intent
        setDoctorDetails();

        // Set up click listeners
        setupClickListeners();
    }

    private void initializeFirebase() {
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)
                .build();
        db.setFirestoreSettings(settings);
    }

    private void initializeViews() {
        etPatientId = findViewById(R.id.etPatientId);
        btnSearch = findViewById(R.id.btnSearch);
        patientDetailsSection = findViewById(R.id.patientDetailsSection);
        tvPatientName = findViewById(R.id.tvPatientName);
        tvDiagnosis = findViewById(R.id.tvDiagnosis);
        tvAntibioticPrescribed = findViewById(R.id.tvAntibioticPrescribed);
        tvPrescriptionFrequency = findViewById(R.id.tvPrescriptionFrequency);
        alertsSection = findViewById(R.id.alertsSection);
        etJustification = findViewById(R.id.etJustification);
        btnSubmitJustification = findViewById(R.id.btnSubmitJustification);
        btnBack = findViewById(R.id.btnBack);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void setDoctorDetails() {
        String doctorId = getIntent().getStringExtra("USER_ID");
        String doctorName = getIntent().getStringExtra("FULL_NAME");

        TextView textViewDoctorId = findViewById(R.id.textDoctorId);
        TextView textViewDoctorName = findViewById(R.id.textDoctorName);

        if (textViewDoctorId != null) {
            textViewDoctorId.setText(doctorId != null ? doctorId : "Doctor ID");
        }

        if (textViewDoctorName != null) {
            textViewDoctorName.setText(doctorName != null ? doctorName : "Doctor Name");
        }
    }

    private void setupClickListeners() {
        // Back button listener
        btnBack.setOnClickListener(v -> onBackPressed());

        // Logout button listener
        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, Login.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Search patient listener
        btnSearch.setOnClickListener(v -> searchPatient());

        // Submit justification listener
        btnSubmitJustification.setOnClickListener(v -> submitJustification());
    }

    private void searchPatient() {
        String patientId = etPatientId.getText().toString().trim();
        if (patientId.isEmpty()) {
            Toast.makeText(this, "Please enter a patient ID", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("PatientDetails")
                .document(patientId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        tvPatientName.setText(documentSnapshot.getString("patientName"));
                        tvDiagnosis.setText(documentSnapshot.getString("diagnosis"));
                        tvAntibioticPrescribed.setText(documentSnapshot.getString("antibioticPrescribed"));
                        tvPrescriptionFrequency.setText(documentSnapshot.getString("prescriptionFrequency"));
                        patientDetailsSection.setVisibility(View.VISIBLE);
                    } else {
                        Toast.makeText(this, "Patient not found. Check the Patient ID.", Toast.LENGTH_SHORT).show();
                        clearPatientDetails();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching patient data", e);
                    Toast.makeText(this, "Error fetching patient data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    clearPatientDetails();
                });
    }

    private void clearPatientDetails() {
        tvPatientName.setText("N/A");
        tvDiagnosis.setText("N/A");
        tvAntibioticPrescribed.setText("N/A");
        tvPrescriptionFrequency.setText("N/A");
        patientDetailsSection.setVisibility(View.GONE);
    }

    private void submitJustification() {
        String justification = etJustification.getText().toString().trim();
        if (justification.isEmpty()) {
            Toast.makeText(this, "Please provide justification", Toast.LENGTH_SHORT).show();
            return;
        }

        // TODO: Implement actual justification submission logic
        Toast.makeText(this, "Justification submitted successfully", Toast.LENGTH_SHORT).show();
        etJustification.setText(""); // Clear the justification field
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Check if user is signed in
        if (mAuth.getCurrentUser() == null) {
            startActivity(new Intent(this, Login.class));
            finish();
        }
    }
}