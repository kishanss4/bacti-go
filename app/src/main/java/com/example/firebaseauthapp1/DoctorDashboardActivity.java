package com.example.firebaseauthapp1;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;

public class DoctorDashboardActivity extends AppCompatActivity {
    private EditText etPatientId, etJustification;
    private Button btnSearch, btnSubmitJustification;
    private TextView tvPatientName, tvDiagnosis, tvAntibioticPrescribed, tvPrescriptionFrequency;
    private LinearLayout patientDetailsSection, alertsSection;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_dashboard);

        // Initialize Firebase Firestore with offline persistence
        db = FirebaseFirestore.getInstance();
        FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)
                .build();
        db.setFirestoreSettings(settings);

        // Retrieve Doctor's name and ID from Intent
        String doctorId = getIntent().getStringExtra("USER_ID");
        String doctorName = getIntent().getStringExtra("FULL_NAME");

        // Initialize Views
        etPatientId = findViewById(R.id.etPatientId);
        btnSearch = findViewById(R.id.btnSearch);
        patientDetailsSection = findViewById(R.id.patientDetailsSection);

        // Patient Details Views
        tvPatientName = findViewById(R.id.tvPatientName);
        tvDiagnosis = findViewById(R.id.tvDiagnosis);
        tvAntibioticPrescribed = findViewById(R.id.tvAntibioticPrescribed);
        tvPrescriptionFrequency = findViewById(R.id.tvPrescriptionFrequency);

        // Alerts Section
        alertsSection = findViewById(R.id.alertsSection);

        // Justification Section
        etJustification = findViewById(R.id.etJustification);
        btnSubmitJustification = findViewById(R.id.btnSubmitJustification);

        // Set Doctor's name and ID in the respective TextViews
        TextView textViewDoctorId = findViewById(R.id.textDoctorId);
        TextView textViewDoctorName = findViewById(R.id.textDoctorName);
        textViewDoctorId.setText(doctorId);
        textViewDoctorName.setText(doctorName);

        // Set up click listeners
        setupClickListeners();
    }

    private void setupClickListeners() {
        btnSearch.setOnClickListener(v -> searchPatient());
        btnSubmitJustification.setOnClickListener(v -> submitJustification());
    }

    private void searchPatient() {
        String patientId = etPatientId.getText().toString().trim();
        if (patientId.isEmpty()) {
            Toast.makeText(this, "Please enter a patient ID", Toast.LENGTH_SHORT).show();
            return;
        }

        // Fetch patient details from Firestore with improved error handling
        db.collection("PatientDetails")
                .document(patientId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Populate patient details
                        tvPatientName.setText(documentSnapshot.getString("patientName") != null
                                ? documentSnapshot.getString("patientName")
                                : "N/A");

                        tvDiagnosis.setText(documentSnapshot.getString("diagnosis") != null
                                ? documentSnapshot.getString("diagnosis")
                                : "N/A");

                        tvAntibioticPrescribed.setText(documentSnapshot.getString("antibioticPrescribed") != null
                                ? documentSnapshot.getString("antibioticPrescribed")
                                : "N/A");

                        tvPrescriptionFrequency.setText(documentSnapshot.getString("prescriptionFrequency") != null
                                ? documentSnapshot.getString("prescriptionFrequency")
                                : "N/A");

                        patientDetailsSection.setVisibility(View.VISIBLE);
                    } else {
                        Toast.makeText(DoctorDashboardActivity.this,
                                "Patient not found. Check the Patient ID.",
                                Toast.LENGTH_SHORT).show();
                        clearPatientDetails();
                    }
                })
                .addOnFailureListener(e -> {
                    // Comprehensive error handling
                    String errorMessage = "Error fetching patient data: ";
                    if (e.getMessage() != null) {
                        errorMessage += e.getMessage();
                    } else {
                        errorMessage += "Unknown error occurred";
                    }

                    Toast.makeText(DoctorDashboardActivity.this,
                            errorMessage,
                            Toast.LENGTH_LONG).show();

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
}