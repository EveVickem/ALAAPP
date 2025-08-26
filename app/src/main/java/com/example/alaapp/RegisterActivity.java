package com.example.alaapp;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.alaapp.models.UserModel;
import com.example.alaapp.utils.Constants;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Objects;
import java.util.regex.Pattern;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText emailInput, usernameInput, passwordInput, confirmPasswordInput;
    private TextView loginLink;
    private FirebaseAuth firebaseAuth;
    private DatabaseReference databaseReference;
    private ProgressDialog progressDialog;
    private RadioGroup roleRadioGroup;
    private RadioButton userRadioButton, adminRadioButton;

    private final String SUPER_ADMIN_EMAIL = "everlyneanyango241@gmail.com"; // Default super admin email

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize Firebase
        firebaseAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference(Constants.USERS_DB);

        // Initialize views
        emailInput = findViewById(R.id.emailInput);
        usernameInput = findViewById(R.id.usernameInput);
        passwordInput = findViewById(R.id.passwordInput);
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput);
        loginLink = findViewById(R.id.loginLink);
        roleRadioGroup = findViewById(R.id.roleRadioGroup);
        userRadioButton = findViewById(R.id.userRadioButton);
        adminRadioButton = findViewById(R.id.adminRadioButton);

        // Set click listener for login link
        loginLink.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });

        // Initialize ProgressDialog
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Registering user...");
        progressDialog.setCancelable(false);

        findViewById(R.id.registerButton).setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        final String email = Objects.requireNonNull(emailInput.getText()).toString().trim();
        final String username = Objects.requireNonNull(usernameInput.getText()).toString().trim();
        final String password = Objects.requireNonNull(passwordInput.getText()).toString().trim();
        final String confirmPassword = Objects.requireNonNull(confirmPasswordInput.getText()).toString().trim();
        String role = userRadioButton.isChecked() ? "user" : "admin";
        boolean isApproved = true; // Default for regular users

        // Check if the entered email matches the super admin email
        if (email.equalsIgnoreCase(SUPER_ADMIN_EMAIL)) {
            role = "superadmin";
            isApproved = true; // Super admin is automatically approved
        } else if (role.equals("admin")) {
            isApproved = false; // New admins are initially not approved
        }

        final String finalRole = role;
        final boolean finalIsApproved = isApproved;

        // Validate email
        if (TextUtils.isEmpty(email)) {
            emailInput.setError("Email is required");
            emailInput.requestFocus();
            return;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.setError("Enter a valid email address");
            emailInput.requestFocus();
            return;
        }

        // Validate username
        if (TextUtils.isEmpty(username)) {
            usernameInput.setError("Username is required");
            usernameInput.requestFocus();
            return;
        }

        // Validate password
        if (TextUtils.isEmpty(password)) {
            passwordInput.setError("Password is required");
            passwordInput.requestFocus();
            return;
        }
        if (password.length() < 6) {
            passwordInput.setError("Password must be at least 6 characters");
            passwordInput.requestFocus();
            return;
        }
        if (!Pattern.compile("\\d{6,}").matcher(password).matches()) {
            passwordInput.setError("Password must contain only digits and be at least 6 digits long");
            passwordInput.requestFocus();
            return;
        }

        // Validate confirm password
        if (!password.equals(confirmPassword)) {
            confirmPasswordInput.setError("Passwords do not match");
            confirmPasswordInput.requestFocus();
            return;
        }

        // Show progress dialog
        progressDialog.show();

        // Create user in Firebase Auth
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    progressDialog.dismiss();
                    if (task.isSuccessful()) {
                        final String userId = Objects.requireNonNull(firebaseAuth.getCurrentUser()).getUid();
                        final long createdAt = System.currentTimeMillis();

                        // Create UserModel and save to Firebase Database
                        UserModel userModel = new UserModel(userId, username, email, finalRole, createdAt, finalIsApproved);
                        databaseReference.child(userId).setValue(userModel)
                                .addOnCompleteListener(dbTask -> {
                                    if (dbTask.isSuccessful()) {
                                        Toast.makeText(RegisterActivity.this, "Registration successful!", Toast.LENGTH_SHORT).show();
                                        // Navigate to Login Activity after successful registration
                                        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                                        startActivity(intent);
                                        finish();
                                    } else {
                                        Toast.makeText(RegisterActivity.this, "Failed to save user data: " + dbTask.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                    }
                                });
                    } else {
                        Toast.makeText(RegisterActivity.this, "Registration failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}