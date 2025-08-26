package com.example.alaapp.admin;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.example.alaapp.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.HashMap;

public class AddAdminActivity extends AppCompatActivity {

    private EditText etAdminName, etAdminEmail, etAdminPassword;
    private Button btnAddAdmin;
    private FirebaseAuth mAuth;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_admin);

        etAdminName = findViewById(R.id.etAdminName);
        etAdminEmail = findViewById(R.id.etAdminEmail);
        etAdminPassword = findViewById(R.id.etAdminPassword);
        btnAddAdmin = findViewById(R.id.btnAddAdmin);

        mAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("Admins");

        btnAddAdmin.setOnClickListener(view -> registerAdmin());
    }

    private void registerAdmin() {
        String name = etAdminName.getText().toString().trim();
        String email = etAdminEmail.getText().toString().trim();
        String password = etAdminPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etAdminName.setError("Admin Name is required!");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            etAdminEmail.setError("Email is required!");
            return;
        }
        if (TextUtils.isEmpty(password) || password.length() < 6) {
            etAdminPassword.setError("Password must be at least 6 characters!");
            return;
        }

        // Register admin using Firebase Authentication
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            String adminId = user.getUid();
                            saveAdminToDatabase(adminId, name, email);
                        }
                    } else {
                        if (task.getException() instanceof FirebaseAuthUserCollisionException) {
                            Toast.makeText(AddAdminActivity.this, "Admin with this email already exists!", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(AddAdminActivity.this, "Failed to register admin: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void saveAdminToDatabase(String adminId, String name, String email) {
        HashMap<String, Object> adminData = new HashMap<>();
        adminData.put("adminId", adminId);
        adminData.put("name", name);
        adminData.put("email", email);
        adminData.put("role", "admin");

        databaseReference.child(adminId).setValue(adminData)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(AddAdminActivity.this, "Admin added successfully!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(AddAdminActivity.this, "Failed to save admin: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
