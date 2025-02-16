package com.example.firebaseauthapp1;

import android.app.Dialog;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class NurseDashboardActivity extends AppCompatActivity {
    // Page Layouts
    private LinearLayout page1, page2, page3, page4;
    private TextView tvWelcomeMessage;

    // Page 1 Components
    private TextInputEditText etPatientName, etPatientAge, etSelectedReportingDate, etSelectedDate, etOthersSpecify, etDiagnosis;
    private Spinner spinnerGender, spinnerReporter, spinnerFeverPostAdmission, spinnerSpecimen, spinnerAntibioticPrescribed;
    private Button btnNextPage1, btnNextPage2, btnNextPage3, btnSubmit;

    // Page 2 Components
    private RadioGroup rgDiabetes, rgBloodPressure;

    // Page 3 Components
    private RadioGroup rgPatientHas, rgCultureSensitivity;

    // Page 4 Components
    private RadioGroup rgAntibioticFrequency, rgAntimicrobialRoute;

    // Arrays for date picker
    private String[] MONTHS = new String[]{"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};
    private String[] DAYS = new String[31];
    private String[] YEARS = new String[100];

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nurse_dashboard);

        // Display welcome message FIRST
        displayWelcomeMessage();

        // Initialize components
        initializeComponents();
        setupSpinners();
        setupDatePickers();
        setupNavigationButtons();
        setupOthersSpecificationVisibility();
    }

    private void displayWelcomeMessage() {
        // Retrieve user ID from Intent
        String userId = getIntent().getStringExtra("USER_ID");

        // Find the welcome message TextView
        tvWelcomeMessage = findViewById(R.id.tvWelcomeMessage);

        if (userId != null && !userId.isEmpty()) {
            String welcomeMessage = "Welcome, " + userId + "!";
            tvWelcomeMessage.setText(welcomeMessage);
        } else {
            tvWelcomeMessage.setText("Welcome!");
        }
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
        spinnerReporter = findViewById(R.id.spinnerReporter);
        etSelectedReportingDate = findViewById(R.id.etSelectedReportingDate);
        btnNextPage1 = findViewById(R.id.btnNextPage1);

        // Page 2 Components
        rgDiabetes = findViewById(R.id.rgDiabetes);
        rgBloodPressure = findViewById(R.id.rgBloodPressure);
        btnNextPage2 = findViewById(R.id.btnNextPage2);

        // Page 3 Components
        etSelectedDate = findViewById(R.id.etSelectedDate);
        spinnerFeverPostAdmission = findViewById(R.id.spinnerFeverPostAdmission);
        rgPatientHas = findViewById(R.id.rgPatientHas);
        etOthersSpecify = findViewById(R.id.etOthersSpecify);
        rgCultureSensitivity = findViewById(R.id.rgCultureSensitivity);
        spinnerSpecimen = findViewById(R.id.spinnerSpecimen);
        btnNextPage3 = findViewById(R.id.btnNextPage3);

        // Page 4 Components
        etDiagnosis = findViewById(R.id.etDiagnosis);
        spinnerAntibioticPrescribed = findViewById(R.id.spinnerAntibioticPrescribed);
        rgAntibioticFrequency = findViewById(R.id.rgAntibioticFrequency);
        rgAntimicrobialRoute = findViewById(R.id.rgAntimicrobialRoute);
        btnSubmit = findViewById(R.id.btnSubmit);

        // Initialize date arrays
        initializeDateArrays();
    }

    private void initializeDateArrays() {
        // Initialize days
        for (int i = 0; i < 31; i++) {
            DAYS[i] = String.valueOf(i + 1);
        }

        // Initialize years (100 years from current year)
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int i = 0; i < 100; i++) {
            YEARS[i] = String.valueOf(currentYear - i);
        }
    }

    private void setupSpinners() {
        // Gender Spinner
        String[] genderOptions = {"Select Gender", "Male", "Female", "Other"};
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, genderOptions);
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(genderAdapter);

        // Reporter Spinner
        String[] reporterOptions = {"Select Reporter", "Nurse", "Doctor"};
        ArrayAdapter<String> reporterAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, reporterOptions);
        reporterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerReporter.setAdapter(reporterAdapter);

        // Fever Post Admission Spinner
        String[] feverOptions = {"Select", "Yes", "No"};
        ArrayAdapter<String> feverAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, feverOptions);
        feverAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFeverPostAdmission.setAdapter(feverAdapter);

        // Specimen Spinner
        String[] specimenOptions = {"Select Specimen", "Blood", "Urine", "Sputum",
                "Catheter Tip", "Tracheal Secretion"};
        ArrayAdapter<String> specimenAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, specimenOptions);
        specimenAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSpecimen.setAdapter(specimenAdapter);

        // Antibiotic Prescribed Spinner
        String[] antibioticOptions = {
                "Select Antibiotic", "Amikacin", "Amoxilin", "Ampicilin", "Cefaclor",
                "Cefdinir", "Dalbavancin", "Lenizoid", "Minocycline", "Oxacillin",
                "Penicillin", "Telavancin"
        };
        ArrayAdapter<String> antibioticAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, antibioticOptions);
        antibioticAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAntibioticPrescribed.setAdapter(antibioticAdapter);
    }

    private void setupDatePickers() {
        // Reporting Date Picker
        etSelectedReportingDate.setOnClickListener(v -> showDatePickerDialog(etSelectedReportingDate));

        // Admission Date Picker
        etSelectedDate.setOnClickListener(v -> showDatePickerDialog(etSelectedDate));
    }

    private void showDatePickerDialog(TextInputEditText editText) {
        final Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.date_picker_dialog);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        NumberPicker monthPicker = dialog.findViewById(R.id.monthPicker);
        NumberPicker dayPicker = dialog.findViewById(R.id.dayPicker);
        NumberPicker yearPicker = dialog.findViewById(R.id.yearPicker);
        Button btnCancel = dialog.findViewById(R.id.btnCancel);
        Button btnDone = dialog.findViewById(R.id.btnDone);

        // Set up month picker
        monthPicker.setMinValue(0);
        monthPicker.setMaxValue(11);
        monthPicker.setDisplayedValues(MONTHS);

        // Set up day picker
        dayPicker.setMinValue(1);
        dayPicker.setMaxValue(31);

        // Set up year picker
        yearPicker.setMinValue(0);
        yearPicker.setMaxValue(YEARS.length - 1);
        yearPicker.setDisplayedValues(YEARS);

        // Set current date as default
        Calendar calendar = Calendar.getInstance();
        monthPicker.setValue(calendar.get(Calendar.MONTH));
        dayPicker.setValue(calendar.get(Calendar.DAY_OF_MONTH));
        yearPicker.setValue(0); // Current year is at index 0

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnDone.setOnClickListener(v -> {
            Calendar selectedDate = Calendar.getInstance();
            selectedDate.set(Calendar.YEAR, Integer.parseInt(YEARS[yearPicker.getValue()]));
            selectedDate.set(Calendar.MONTH, monthPicker.getValue());
            selectedDate.set(Calendar.DAY_OF_MONTH, dayPicker.getValue());

            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy", Locale.US);
            editText.setText(sdf.format(selectedDate.getTime()));
            dialog.dismiss();
        });

        dialog.show();
    }

    private void setupOthersSpecificationVisibility() {
        rgPatientHas.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbOthers) {
                etOthersSpecify.setVisibility(View.VISIBLE);
            } else {
                etOthersSpecify.setVisibility(View.GONE);
            }
        });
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
        if (spinnerReporter.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select reporter", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (etSelectedReportingDate.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please select reporting date", Toast.LENGTH_SHORT).show();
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
        if (etSelectedDate.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please select admission date", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (spinnerFeverPostAdmission.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select fever post admission status", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (rgPatientHas.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select patient's condition", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (rgPatientHas.getCheckedRadioButtonId() == R.id.rbOthers &&
                etOthersSpecify.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please specify other condition", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (rgCultureSensitivity.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select culture and sensitivity status", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (spinnerSpecimen.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select specimen", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private boolean validatePage4() {
        if (etDiagnosis.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please enter diagnosis", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (spinnerAntibioticPrescribed.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select antibiotic", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (rgAntibioticFrequency.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select antibiotic frequency", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (rgAntimicrobialRoute.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select antimicrobial route", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void submitPatientData() {
        // Collect and process all patient data
        String patientName = etPatientName.getText().toString();
        String patientAge = etPatientAge.getText().toString();
        String gender = spinnerGender.getSelectedItem().toString();
        String reporter = spinnerReporter.getSelectedItem().toString();
        String reportingDate = etSelectedReportingDate.getText().toString();

        // Additional data collection
        String admissionDate = etSelectedDate.getText().toString();
        String feverPostAdmission = spinnerFeverPostAdmission.getSelectedItem().toString();
        String patientCondition = getPatientCondition();
        String cultureSensitivity = getCultureSensitivityStatus();
        String specimen = spinnerSpecimen.getSelectedItem().toString();
        String antibioticPrescribed = spinnerAntibioticPrescribed.getSelectedItem().toString();
        String antibioticFrequency = getAntibioticFrequency();
        String antimicrobialRoute = getAntimicrobialRoute();

        // Display collected data (replace with actual data saving logic)
        Toast.makeText(this, "Patient Data Submitted:\n" +
                        "Name: " + patientName + "\n" +
                        "Age: " + patientAge + "\n" +
                        "Gender: " + gender + "\n" +
                        "Reporter: " + reporter + "\n" +
                        "Reporting Date: " + reportingDate + "\n" +
                        "Admission Date: " + admissionDate + "\n" +
                        "Fever Post Admission: " + feverPostAdmission + "\n" +
                        "Patient Condition: " + patientCondition + "\n" +
                        "Culture Sensitivity: " + cultureSensitivity + "\n" +
                        "Specimen: " + specimen + "\n" +
                        "Antibiotic: " + antibioticPrescribed + "\n" +
                        "Frequency: " + antibioticFrequency + "\n" +
                        "Route: " + antimicrobialRoute,
                Toast.LENGTH_LONG).show();

        finish();
    }

    private String getPatientCondition() {
        int selectedId = rgPatientHas.getCheckedRadioButtonId();
        RadioButton selectedRadioButton = findViewById(selectedId);
        if (selectedId == R.id.rbOthers) {
            return "Others: " + etOthersSpecify.getText().toString();
        }
        return selectedRadioButton.getText().toString();
    }

    private String getCultureSensitivityStatus() {
        int selectedId = rgCultureSensitivity.getCheckedRadioButtonId();
        RadioButton selectedRadioButton = findViewById(selectedId);
        return selectedRadioButton.getText().toString();
    }

    private String getAntibioticFrequency() {
        int selectedId = rgAntibioticFrequency.getCheckedRadioButtonId();
        RadioButton selectedRadioButton = findViewById(selectedId);
        return selectedRadioButton.getText().toString();
    }

    private String getAntimicrobialRoute() {
        int selectedId = rgAntimicrobialRoute.getCheckedRadioButtonId();
        RadioButton selectedRadioButton = findViewById(selectedId);
        return selectedRadioButton.getText().toString();
    }
}