package com.example.firebaseauthapp1;

import android.app.Activity;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class NurseDashboardActivity extends AppCompatActivity {
    // Page Layouts
    private LinearLayout page1, page2, page3, page4;

    // Page 1 Components
    private EditText etPatientName, etPatientAge;
    private Spinner spinnerGender;
    private Button btnNextPage1;

    // Page 2 Components
    private RadioGroup rgDiabetes, rgBloodPressure;
    private Button btnNextPage2;

    // Page 3 Components
    private DatePicker datePicker;
    private RadioGroup rgWardType;
    private EditText etBedNumber, etTemperature;
    private Button btnNextPage3;

    // Page 4 Components
    private EditText etDiagnosis, etAntibioticPrescribed, etPrescriptionFrequency;
    private Button btnSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nurse_dashboard);

        initializeComponents();
        setupGenderSpinner();
        setupNavigationButtons();
    }

    private void initializeComponents() {
        // Initialize Page Layouts
        page1 = findViewById(R.id.page1);
        page2 = findViewById(R.id.page2);
        page3 = findViewById(R.id.page3);
        page4 = findViewById(R.id.page4);

        // Page 1 Components
        etPatientName = findViewById(R.id.etPatientName);
        etPatientAge = findViewById(R.id.etPatientAge);
        spinnerGender = findViewById(R.id.spinnerGender);
        btnNextPage1 = findViewById(R.id.btnNextPage1);

        // Page 2 Components
        rgDiabetes = findViewById(R.id.rgDiabetes);
        rgBloodPressure = findViewById(R.id.rgBloodPressure);
        btnNextPage2 = findViewById(R.id.btnNextPage2);

        // Page 3 Components
        datePicker = findViewById(R.id.datePicker);
        rgWardType = findViewById(R.id.rgWardType);
        etBedNumber = findViewById(R.id.etBedNumber);
        etTemperature = findViewById(R.id.etTemperature);
        btnNextPage3 = findViewById(R.id.btnNextPage3);

        // Page 4 Components
        etDiagnosis = findViewById(R.id.etDiagnosis);
        etAntibioticPrescribed = findViewById(R.id.etAntibioticPrescribed);
        etPrescriptionFrequency = findViewById(R.id.etPrescriptionFrequency);
        btnSubmit = findViewById(R.id.btnSubmit);
    }

    private void setupGenderSpinner() {
        String[] genderOptions = {"Select Gender", "Male", "Female", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, genderOptions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(adapter);
    }

    private void setupNavigationButtons() {
        // Page 1 Next Button
        btnNextPage1.setOnClickListener(v -> {
            if (validatePage1()) {
                page1.setVisibility(View.GONE);
                page2.setVisibility(View.VISIBLE);
            }
        });

        // Page 2 Next Button
        btnNextPage2.setOnClickListener(v -> {
            if (validatePage2()) {
                page2.setVisibility(View.GONE);
                page3.setVisibility(View.VISIBLE);
            }
        });

        // Page 3 Next Button
        btnNextPage3.setOnClickListener(v -> {
            if (validatePage3()) {
                page3.setVisibility(View.GONE);
                page4.setVisibility(View.VISIBLE);
            }
        });

        // Submit Button
        btnSubmit.setOnClickListener(v -> {
            if (validatePage4()) {
                submitPatientData();
            }
        });
    }

    private boolean validatePage1() {
        if (etPatientName.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please enter patient name", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (etPatientAge.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please enter patient age", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (spinnerGender.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private boolean validatePage2() {
        if (rgDiabetes.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select diabetes status", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (rgBloodPressure.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select blood pressure status", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private boolean validatePage3() {
        if (rgWardType.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select ward type", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (etBedNumber.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please enter bed number", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (etTemperature.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please enter temperature", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private boolean validatePage4() {
        if (etDiagnosis.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please enter diagnosis", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (etAntibioticPrescribed.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please enter antibiotic prescribed", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (etPrescriptionFrequency.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please enter prescription frequency", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void submitPatientData() {
        // Here you would typically save the data to a database or send to a server
        Toast.makeText(this, "Patient data submitted successfully!", Toast.LENGTH_LONG).show();
        // You can add code to save data or navigate to another screen
        finish(); // Close the activity after submission
    }
}