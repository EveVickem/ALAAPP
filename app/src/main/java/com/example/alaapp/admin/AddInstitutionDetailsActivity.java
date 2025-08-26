package com.example.alaapp.admin;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.alaapp.LoginActivity;
import com.example.alaapp.R;
import com.example.alaapp.models.CompanyDetails;
import com.example.alaapp.utils.Constants;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddInstitutionDetailsActivity extends AppCompatActivity {

    private TextInputEditText editTextCompanyName, editTextCompanyEmail, editTextCompanyPhone, editTextCompanyAddress, editTextCompanyWebsite;
    private MaterialButton buttonSaveDetails;
    private FirebaseAuth mAuth;
    private DatabaseReference companyDetailsRef;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_institution_details);

        Toolbar toolbar = findViewById(R.id.topAppBar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        editTextCompanyName = findViewById(R.id.editTextCompanyName);
        editTextCompanyEmail = findViewById(R.id.editTextCompanyEmail);
        editTextCompanyPhone = findViewById(R.id.editTextCompanyPhone);
        editTextCompanyAddress = findViewById(R.id.editTextCompanyAddress);
        editTextCompanyWebsite = findViewById(R.id.editTextCompanyWebsite);
        buttonSaveDetails = findViewById(R.id.buttonSaveDetails);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            companyDetailsRef = FirebaseDatabase.getInstance().getReference(Constants.COMPANY_DETAILS_DB);
            progressDialog = new ProgressDialog(this);
            progressDialog.setMessage("Saving details...");
            progressDialog.setCancelable(false);

            final String adminUserId = currentUser.getUid();

            buttonSaveDetails.setOnClickListener(v -> saveCompanyDetails(adminUserId));
        } else {
            // Handle case where user is not logged in (shouldn't happen for admin access)
            Toast.makeText(this, "Not authenticated.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void saveCompanyDetails(final String adminUserId) {
        String companyName = editTextCompanyName.getText().toString().trim();
        String companyEmail = editTextCompanyEmail.getText().toString().trim();
        String companyPhone = editTextCompanyPhone.getText().toString().trim();
        String companyAddress = editTextCompanyAddress.getText().toString().trim();
        String companyWebsite = editTextCompanyWebsite.getText().toString().trim();

        if (TextUtils.isEmpty(companyName)) {
            editTextCompanyName.setError("Company name is required");
            editTextCompanyName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(companyEmail)) {
            editTextCompanyEmail.setError("Email is required");
            editTextCompanyEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(companyEmail).matches()) {
            editTextCompanyEmail.setError("Enter a valid email address");
            editTextCompanyEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(companyPhone)) {
            editTextCompanyPhone.setError("Phone number is required");
            editTextCompanyPhone.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(companyAddress)) {
            editTextCompanyAddress.setError("Address is required");
            editTextCompanyAddress.requestFocus();
            return;
        }

        progressDialog.show();

        CompanyDetails companyDetails = new CompanyDetails(
                companyName,
                companyEmail,
                companyPhone,
                companyAddress,
                companyWebsite,
                adminUserId // Store the adminUserId within the details
        );

        // Get a unique key for the company details
        DatabaseReference newCompanyDetailsRef = companyDetailsRef.push();
        final String companyDetailsId = newCompanyDetailsRef.getKey();

        // Save the company details under the new unique key
        newCompanyDetailsRef.setValue(companyDetails)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Now, create the link under the 'institution_admin' node
                        DatabaseReference institutionAdminRef = FirebaseDatabase.getInstance().getReference(Constants.INSTITUTION_ADMIN_DB);
                        institutionAdminRef.child(adminUserId).setValue(companyDetailsId)
                                .addOnCompleteListener(linkTask -> {
                                    progressDialog.dismiss();
                                    if (linkTask.isSuccessful()) {
                                        Toast.makeText(AddInstitutionDetailsActivity.this, "Institution details saved successfully.", Toast.LENGTH_SHORT).show();
                                        finish(); // Navigate back to LoginActivity
                                    } else {
                                        // If linking fails, you might want to handle the case (e.g., remove the saved company details)
                                        Toast.makeText(AddInstitutionDetailsActivity.this, "Failed to link admin to institution.", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    } else {
                        progressDialog.dismiss();
                        Toast.makeText(AddInstitutionDetailsActivity.this, "Failed to save institution details: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}