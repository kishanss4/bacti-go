package com.example.firebaseauthapp1;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Objects;

public class Login extends AppCompatActivity {
    private TextInputEditText editTextUserId, editTextPassword;
    private Button btnLogin;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private ProgressBar progressBar;
    private TextView textCreateAccount, textForgotPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize Firebase Authentication and Firestore
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize Views
        initializeViews();

        // Set Click Listeners
        setupClickListeners();
    }

    private void initializeViews() {
        editTextUserId = findViewById(R.id.editTextUserId);
        editTextPassword = findViewById(R.id.editTextPassword);
        btnLogin = findViewById(R.id.buttonLogin);
        progressBar = findViewById(R.id.progressBar);
        textCreateAccount = findViewById(R.id.buttonCreateAccount);
        textForgotPassword = findViewById(R.id.textForgotPassword);
    }

    private void setupClickListeners() {
        textCreateAccount.setOnClickListener(v -> {
            startActivity(new Intent(Login.this, RegisterActivity.class));
            finish();
        });

        textForgotPassword.setOnClickListener(v -> {
            startActivity(new Intent(Login.this, ForgotPasswordActivity.class));
        });

        btnLogin.setOnClickListener(v -> loginUser());
    }

    private void loginUser() {
        progressBar.setVisibility(View.VISIBLE);

        String userId = Objects.requireNonNull(editTextUserId.getText()).toString().trim();
        String password = Objects.requireNonNull(editTextPassword.getText()).toString().trim();

        if (TextUtils.isEmpty(userId)) {
            Toast.makeText(this, "Enter User ID", Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            return;
        }

        if (TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Enter password", Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            return;
        }

        // Firebase Authentication
        db.collection("users")
                .whereEqualTo("roleId", userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        DocumentSnapshot document = task.getResult().getDocuments().get(0);
                        String email = document.getString("email");
                        String role = document.getString("role");

                        // Authenticate with email and password
                        mAuth.signInWithEmailAndPassword(email, password)
                                .addOnCompleteListener(authTask -> {
                                    progressBar.setVisibility(View.GONE);
                                    if (authTask.isSuccessful()) {
                                        // Redirect to respective dashboard based on role
                                        redirectToDashboard(role);
                                    } else {
                                        Toast.makeText(Login.this,
                                                "Authentication failed: " + Objects.requireNonNull(authTask.getException()).getMessage(),
                                                Toast.LENGTH_SHORT).show();
                                    }
                                });
                    } else {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(Login.this, "Invalid User ID", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void redirectToDashboard(String role) {
        Intent intent;
        switch (role) {
            case "Doctor":
                intent = new Intent(Login.this, DoctorDashboardActivity.class);
                break;
            case "Nurse":
                intent = new Intent(Login.this, NurseDashboardActivity.class);
                break;
            case "Patient":
                intent = new Intent(Login.this, PatientDashboardActivity.class);
                break;
            default:
                Toast.makeText(this, "Invalid role", Toast.LENGTH_SHORT).show();
                return;
        }
        startActivity(intent);
        finish();
    }
}