package com.example.firebaseauthapp1;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class RegisterActivity extends AppCompatActivity {
    private static final String TAG = "RegisterActivity";
    private TextInputEditText editTextFullName, editTextEmail, editTextPassword, editTextConfirmPassword, editTextRoleId;
    private RadioGroup radioGroupRole;
    private Button btnRegister;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private ProgressBar progressBar;
    private TextView textLoginNow;
    private boolean isRegistering = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        editTextFullName = findViewById(R.id.editTextFullName);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        editTextConfirmPassword = findViewById(R.id.editTextRetypePassword);
        editTextRoleId = findViewById(R.id.editTextRoleId);
        radioGroupRole = findViewById(R.id.radioGroupRole);
        btnRegister = findViewById(R.id.btn_register);
        progressBar = findViewById(R.id.progressBar);
        textLoginNow = findViewById(R.id.loginNow);

        // Ensure ProgressBar is initially invisible
        progressBar.setVisibility(View.GONE);
    }

    private void setupClickListeners() {
        textLoginNow.setOnClickListener(v -> navigateToLogin());
        btnRegister.setOnClickListener(v -> {
            if (!isRegistering) {
                registerUser();
            }
        });
    }

    private void registerUser() {
        if (isRegistering) return;

        String fullName = Objects.requireNonNull(editTextFullName.getText()).toString().trim();
        String email = Objects.requireNonNull(editTextEmail.getText()).toString().trim();
        String password = Objects.requireNonNull(editTextPassword.getText()).toString().trim();
        String confirmPassword = Objects.requireNonNull(editTextConfirmPassword.getText()).toString().trim();
        String roleId = Objects.requireNonNull(editTextRoleId.getText()).toString().trim();

        if (!validateInputs(fullName, email, password, confirmPassword, roleId)) {
            return;
        }

        int selectedRoleId = radioGroupRole.getCheckedRadioButtonId();
        if (selectedRoleId == -1) {
            showToast("Please select a role");
            return;
        }

        // Start registration process
        isRegistering = true;
        showLoadingState();

        RadioButton selectedRoleButton = findViewById(selectedRoleId);
        String role = selectedRoleButton.getText().toString();

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = authResult.getUser();
                    if (user != null) {
                        saveUserDetails(user.getUid(), fullName, email, role, roleId);
                    } else {
                        hideLoadingState();
                        showToast("Registration failed: User is null");
                    }
                })
                .addOnFailureListener(e -> {
                    hideLoadingState();
                    showToast("Registration failed: " + e.getMessage());
                });
    }

    private void saveUserDetails(String userId, String fullName, String email, String role, String roleId) {
        Map<String, Object> user = new HashMap<>();
        user.put("fullName", fullName);
        user.put("email", email);
        user.put("role", role);
        user.put("roleId", roleId);

        db.collection("users").document(userId)
                .set(user)
                .addOnSuccessListener(aVoid -> {
                    hideLoadingState();
                    showSuccessAndNavigate();
                })
                .addOnFailureListener(e -> {
                    hideLoadingState();
                    showToast("Failed to save user details: " + e.getMessage());
                });
    }

    @SuppressLint("SetTextI18n")
    private void showLoadingState() {
        runOnUiThread(() -> {
            progressBar.setVisibility(View.VISIBLE);
            btnRegister.setEnabled(false);
            btnRegister.setText("Account Created Sucessfully");
        });
    }

    private void hideLoadingState() {
        runOnUiThread(() -> {
            isRegistering = false;
            progressBar.setVisibility(View.GONE);
            btnRegister.setEnabled(true);
            btnRegister.setText("Sign Up");
        });
    }

    private void showSuccessAndNavigate() {
        runOnUiThread(() -> {
            Toast.makeText(RegisterActivity.this, "Account Created Successfully!", Toast.LENGTH_SHORT).show();
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                Intent intent = new Intent(RegisterActivity.this, Login.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }, 1000);
        });
    }

    private void navigateToLogin() {
        Intent intent = new Intent(RegisterActivity.this, Login.class);
        startActivity(intent);
        finish();
    }

    private void showToast(String message) {
        runOnUiThread(() ->
                Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_SHORT).show()
        );
    }

    private boolean validateInputs(String fullName, String email, String password, String confirmPassword, String roleId) {
        if (TextUtils.isEmpty(fullName)) {
            showToast("Please enter full name");
            return false;
        }
        if (TextUtils.isEmpty(email)) {
            showToast("Please enter email");
            return false;
        }
        if (TextUtils.isEmpty(password)) {
            showToast("Please enter password");
            return false;
        }
        if (password.length() < 6) {
            showToast("Password must be at least 6 characters long");
            return false;
        }
        if (!password.equals(confirmPassword)) {
            showToast("Passwords do not match");
            return false;
        }
        if (TextUtils.isEmpty(roleId)) {
            showToast("Please enter role-specific ID");
            return false;
        }
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isRegistering) {
            hideLoadingState();
        }
    }
}