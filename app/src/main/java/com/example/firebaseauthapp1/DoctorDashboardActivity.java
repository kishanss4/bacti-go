package com.example.firebaseauthapp1;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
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

    private String doctorId, doctorName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_dashboard);

        // Initialize Firebase Firestore with offline persistence
        initializeFirebase();

        // Initialize Views
        initializeViews();

        // Retrieve Doctor's name and ID from Intent
        retrieveDoctorDetails();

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

    private void retrieveDoctorDetails() {
        doctorId = getIntent().getStringExtra("USER_ID");
        doctorName = getIntent().getStringExtra("FULL_NAME");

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
        btnLogout.setOnClickListener(v -> showLogoutDialog());

        // Search patient listener
        btnSearch.setOnClickListener(v -> searchPatient());

        // Submit justification listener
        btnSubmitJustification.setOnClickListener(v -> submitJustification());
    }

    private void showLogoutDialog() {
        // Create custom dialog
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_logout);

        // Set dialog background transparent
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        // Set dialog width and position
        Window window = dialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();
        wlp.gravity = Gravity.CENTER;
        window.setAttributes(wlp);

        // Find views in dialog
        TextView tvDialogDoctorName = dialog.findViewById(R.id.tvDialogDoctorName);
        TextView tvDialogDoctorId = dialog.findViewById(R.id.tvDialogDoctorId);

        // Set doctor details in dialog
        tvDialogDoctorName.setText(doctorName != null ? doctorName : "Doctor Name");
        tvDialogDoctorId.setText(doctorId != null ? doctorId : "Doctor ID");

        // Cancel button
        dialog.findViewById(R.id.btnCancelLogout).setOnClickListener(v -> dialog.dismiss());

        // Confirm logout button
        dialog.findViewById(R.id.btnConfirmLogout).setOnClickListener(v -> {
            // Perform logout
            mAuth.signOut();

            // Navigate to login screen
            Intent intent = new Intent(DoctorDashboardActivity.this, Login.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);

            // Show logout toast
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

            // Dismiss dialog and finish activity
            dialog.dismiss();
            finish();
        });

        // Show dialog
        dialog.show();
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