package com.example.firebaseauthapp1;

import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PatientDashboardActivity extends AppCompatActivity {
    private static final int PICK_IMAGE_REQUEST = 1;

    private EditText editTextPatientName, editTextPatientDOB, editTextReportName;
    private Button btnSubmitDetails, btnLogout, btnAddDocument;
    private LinearLayout layoutDocuments;
    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private StorageReference storageReference;
    private String patientId;
    private List<Uri> documentUris = new ArrayList<>();
    private Calendar myCalendar = Calendar.getInstance();

    // Arrays for date picker
    private String[] MONTHS = new String[]{"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};
    private String[] DAYS = new String[31];
    private String[] YEARS = new String[100];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_dashboard);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        storageReference = storage.getReference();

        // Get Patient Details from Intent
        String patientName = getIntent().getStringExtra("NAME");
        patientId = getIntent().getStringExtra("ID");

        // Initialize date arrays
        initializeDateArrays();

        // Initialize Views
        initializeViews();

        // Setup Click Listeners
        setupClickListeners();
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

    private void initializeViews() {
        editTextPatientName = findViewById(R.id.editTextPatientName);
        editTextPatientDOB = findViewById(R.id.editTextPatientDOB);
        editTextReportName = findViewById(R.id.editTextReportName);
        btnSubmitDetails = findViewById(R.id.btnSubmitDetails);
        btnLogout = findViewById(R.id.btnLogout);
        btnAddDocument = findViewById(R.id.btnAddDocument);
        layoutDocuments = findViewById(R.id.layoutDocuments);

        editTextPatientDOB.setFocusable(false);
        editTextPatientDOB.setOnClickListener(v -> showDatePickerDialog());
    }

    private void showDatePickerDialog() {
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
            editTextPatientDOB.setText(sdf.format(selectedDate.getTime()));
            dialog.dismiss();
        });

        dialog.show();
    }

    private void setupClickListeners() {
        btnSubmitDetails.setOnClickListener(v -> submitPatientDetails());

        btnLogout.setOnClickListener(v -> {
            startActivity(new Intent(PatientDashboardActivity.this, Login.class));
            finish();
        });

        btnAddDocument.setOnClickListener(v -> openFileChooser());
    }

    private void openFileChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            documentUris.add(imageUri);
            addDocumentToLayout(imageUri);
            uploadDocument(imageUri);
        }
    }

    private void addDocumentToLayout(Uri uri) {
        ImageView imageView = new ImageView(this);
        imageView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                300
        ));
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setImageURI(uri);
        layoutDocuments.addView(imageView);
    }

    private void uploadDocument(Uri fileUri) {
        if (fileUri != null) {
            StorageReference fileReference = storageReference.child("patient_documents/"
                    + patientId + "/" + System.currentTimeMillis() + ".jpg");

            fileReference.putFile(fileUri)
                    .addOnSuccessListener(taskSnapshot -> {
                        // Get the download URL
                        fileReference.getDownloadUrl().addOnSuccessListener(uri -> {
                            // You can store the download URL in Firestore if needed
                            Toast.makeText(this, "Document Uploaded Successfully", Toast.LENGTH_SHORT).show();
                        });
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Upload Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void submitPatientDetails() {
        String patientName = editTextPatientName.getText().toString().trim();
        String patientDOB = editTextPatientDOB.getText().toString().trim();
        String reportName = editTextReportName.getText().toString().trim();

        if (patientName.isEmpty() || patientDOB.isEmpty() || reportName.isEmpty()) {
            Toast.makeText(this, "Please fill all details", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create patient details map
        Map<String, Object> patientDetails = new HashMap<>();
        patientDetails.put("patientId", patientId);
        patientDetails.put("patientName", patientName);
        patientDetails.put("patientDOB", patientDOB);
        patientDetails.put("reportName", reportName);
        patientDetails.put("documentCount", documentUris.size());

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