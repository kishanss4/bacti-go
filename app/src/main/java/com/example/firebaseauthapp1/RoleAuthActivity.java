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
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class RoleAuthActivity extends AppCompatActivity {
    private TextInputEditText editTextName, editTextID, editTextPassword;
    private Button btnCreateID, btnLogin;
    private ProgressBar progressBar;
    private String role;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_auth);

        // Get Role from Intent
        role = getIntent().getStringExtra("ROLE");

        // Initialize Firebase
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize Views
        initializeViews();

        // Setup Click Listeners
        setupClickListeners();
    }

    private void initializeViews() {
        editTextName = findViewById(R.id.editTextName);
        editTextID = findViewById(R.id.editTextID);
        editTextPassword = findViewById(R.id.editTextPassword);
        btnCreateID = findViewById(R.id.btnCreateID);
        btnLogin = findViewById(R.id.btnLogin);
        TextView textTitle = findViewById(R.id.textTitle);
        progressBar = findViewById(R.id.progressBar);

        // Set Title
        textTitle.setText(role + " Authentication");
    }

    private void setupClickListeners() {
        // Create New ID
        btnCreateID.setOnClickListener(v -> createNewRoleID());

        // Login with Existing ID
        btnLogin.setOnClickListener(v -> loginWithRoleID());
    }

    private void createNewRoleID() {
        progressBar.setVisibility(View.VISIBLE);

        String name = Objects.requireNonNull(editTextName.getText()).toString().trim();
        String id = Objects.requireNonNull(editTextID.getText()).toString().trim();
        String password = Objects.requireNonNull(editTextPassword.getText()).toString().trim();

        // Validate Input
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(id) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            return;
        }

        // Check if ID already exists
        db.collection(role + "s")
                .whereEqualTo("id", id)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (task.getResult().isEmpty()) {
                            // ID does not exist, create new entry
                            Map<String, Object> userData = new HashMap<>();
                            userData.put("name", name);
                            userData.put("id", id);
                            userData.put("password", password); // In production, hash passwords

                            db.collection(role + "s")
                                    .add(userData)
                                    .addOnSuccessListener(documentReference -> {
                                        progressBar.setVisibility(View.GONE);
                                        navigateToDashboard(name, id);
                                    })
                                    .addOnFailureListener(e -> {
                                        progressBar.setVisibility(View.GONE);
                                        Toast.makeText(this, "Registration Failed", Toast.LENGTH_SHORT).show();
                                    });
                        } else {
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(this, "ID already exists", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void loginWithRoleID() {
        progressBar.setVisibility(View.VISIBLE);

        String id = Objects.requireNonNull(editTextID.getText()).toString().trim();
        String password = Objects.requireNonNull(editTextPassword.getText()).toString().trim();

        // Validate Input
        if (TextUtils.isEmpty(id) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please enter ID and Password", Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            return;
        }

        // Authenticate against Firestore
        db.collection(role + "s")
                .whereEqualTo("id", id)
                .whereEqualTo("password", password)
                .get()
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String name = document.getString("name");
                            navigateToDashboard(name, id);
                            break;
                        }
                    } else {
                        Toast.makeText(this, "Invalid Credentials", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void navigateToDashboard(String name, String id) {
        Intent intent = new Intent(RoleAuthActivity.this, RoleDashboardActivity.class);
        intent.putExtra("ROLE", role);
        intent.putExtra("NAME", name);
        intent.putExtra("ID", id);
        startActivity(intent);
        finish();
    }
}