package com.example.alaapp.user;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.alaapp.R;
import com.example.alaapp.adapters.UploadedRequirementAdapter;
import com.example.alaapp.models.ApplicationModel;
import com.example.alaapp.utils.Config;
import com.example.alaapp.utils.Constants;
import com.example.alaapp.utils.Utils;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ApplicationActivity extends AppCompatActivity {

    private TextView attachmentTitleTextView, companyTextView, locationTextView;
    private EditText nameInput, emailInput, phoneInput;
    private LinearLayout requirementsLayout;
    private Button submitApplicationButton;
    private ProgressDialog progressDialog;
    private String attachmentId;
    private String requirementsText;
    private String userRole;
    private Map<String, Uri> uploadedFiles = new HashMap<>();


    private ActivityResultLauncher<String[]> requestPermissionLauncher;
    private ActivityResultLauncher<Intent> pickFileLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_application);

        attachmentTitleTextView = findViewById(R.id.applicationTitle);
        companyTextView = findViewById(R.id.applicationCompany);
        locationTextView = findViewById(R.id.applicationLocation);
        nameInput = findViewById(R.id.nameInput);
        emailInput = findViewById(R.id.emailInput);
        phoneInput = findViewById(R.id.phoneInput);
        requirementsLayout = findViewById(R.id.requirementsLayout);
        submitApplicationButton = findViewById(R.id.submitApplicationButton);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation);
        bottomNavigationView.setOnNavigationItemSelectedListener(this::onNavigationItemSelected);

        // Get data passed from AttachmentAdapter
        Intent intent = getIntent();
        String title = intent.getStringExtra("attachmentTitle");
        String company = intent.getStringExtra("company");
        String location = intent.getStringExtra("location");
        requirementsText = intent.getStringExtra("requirements");
        attachmentId = intent.getStringExtra("attachmentId");
        userRole = intent.getStringExtra("userRole"); // Get the user role

        Log.d("ApplicationActivity", "User Role received: " + userRole);
        Log.d("ApplicationActivity", "Requirements Text received: " + requirementsText);
        Log.d("ApplicationActivity", "Attachment ID received: " + attachmentId);

        // Display the retrieved data
        attachmentTitleTextView.setText("Title: " + title);
        companyTextView.setText("Company: " + company);
        locationTextView.setText("Location: " + location);

        // Conditionally show requirements for students
        if ("student".equalsIgnoreCase(userRole)) {
            Log.d("ApplicationActivity", "User is a student, proceeding with requirements.");
            if (requirementsText != null) {
                populateRequirements(); //show the requirements
            } else {
                Log.e("ApplicationActivity", "Requirements text is null!");
                requirementsLayout.setVisibility(View.GONE);
            }
        } else {
            Log.d("ApplicationActivity", "User is NOT a student.");
            requirementsLayout.setVisibility(View.GONE);
            submitApplicationButton.setVisibility(View.GONE);
            Toast.makeText(this, "Admins cannot apply for attachments.", Toast.LENGTH_SHORT).show();
            // Optionally, finish the activity or navigate to a different screen.
            // finish();
        }


        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                permissions -> {
                    boolean allGranted = permissions.values().stream().allMatch(granted -> granted);
                    if (allGranted) {
                        //openFilePicker(null); // We'll set the requirement later - removed this
                    } else {
                        Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        pickFileLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri fileUri = result.getData().getData();
                        String currentRequirement = result.getData().getStringExtra("requirement");
                        if (currentRequirement != null) {
                            String mimeType = getContentResolver().getType(fileUri);
                            if (mimeType != null && mimeType.equals("application/pdf")) {
                                uploadedFiles.put(currentRequirement, fileUri);
                                Toast.makeText(this, currentRequirement + " selected", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(this, "Only PDF files are allowed for " + currentRequirement, Toast.LENGTH_SHORT).show();
                            }
                        }
                    }
                }
        );

        submitApplicationButton.setOnClickListener(v -> validateAndSubmit());
    }

    private boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            startActivity(new Intent(this, StudentDashboardActivity.class));
            return true;
        } else if (id == R.id.nav_applications) {
            return true;
        }  else if (id == R.id.nav_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        }
        return false;
    }

    private void populateRequirements() {
        Log.d("ApplicationActivity", "populateRequirements() called.");
        if (requirementsText != null) {
            List<String> requirementList = Arrays.asList(requirementsText.split("\n"));
            for (String requirement : requirementList) {
                if(requirement != null && !requirement.trim().isEmpty()) {  // added null check
                    TextView requirementTextView = new TextView(this);
                    requirementTextView.setText(requirement);
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );
                    params.setMargins(0, 0, 0, dpToPx(8));
                    requirementTextView.setLayoutParams(params);
                    requirementsLayout.addView(requirementTextView);

                    Button uploadButton = new Button(this);
                    uploadButton.setText("Upload " + requirement);
                    uploadButton.setOnClickListener(v -> {
                        showUploadConfirmationDialog(requirement);
                    });
                    requirementsLayout.addView(uploadButton);
                }
            }
        }
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }

    private void requestPermissionsBasedOnVersion(String requirement) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionLauncher.launch(new String[]{
                    Manifest.permission.READ_MEDIA_IMAGES,
                    Manifest.permission.READ_MEDIA_VIDEO,
                    Manifest.permission.READ_EXTERNAL_STORAGE
            });
        } else {
            requestPermissionLauncher.launch(new String[]{
                    Manifest.permission.READ_EXTERNAL_STORAGE
            });
        }
        // Store the current requirement to be used after permission is granted
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("application/pdf"); // Only allow PDF files
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.putExtra("requirement", requirement);
        pickFileLauncher.launch(intent);
    }



    private void validateAndSubmit() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "All personal details are required", Toast.LENGTH_SHORT).show();
            return;
        }



        uploadFilesAndSubmit(name, email, phone); // Changed to upload directly
    }



    private void uploadFilesAndSubmit(String name, String email, String phone) {
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Submitting application data...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        Map<String, String> uploadedFileUrls = new HashMap<>();
        for (Map.Entry<String, Uri> entry : uploadedFiles.entrySet()) {
            String requirementName = entry.getKey();
            Uri fileUri = entry.getValue();
            uploadedFileUrls.put(requirementName, fileUri.toString());
        }

        sendApplicationDataToDB(name, email, phone, uploadedFileUrls);
    }


    private void sendApplicationDataToDB(String name, String email, String phone, Map<String, String> uploadedFileUrls) {
        progressDialog.setMessage("Submitting application data...");
        String applicationId = UUID.randomUUID().toString();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        String userId = user != null ? user.getUid() : "anonymous";

        ApplicationModel application = new ApplicationModel(
                applicationId,
                userId,
                attachmentId,
                name,
                email,
                phone,
                uploadedFileUrls,
                System.currentTimeMillis()
        );

        Utils.getDatabaseReference(Constants.APPLICATION_DB).child(applicationId).setValue(application)
                .addOnSuccessListener(aVoid -> {
                    progressDialog.dismiss();
                    Toast.makeText(ApplicationActivity.this, "Application submitted successfully", Toast.LENGTH_SHORT).show();
                    // Start the StudentDashboardActivity here
                    Intent intent = new Intent(ApplicationActivity.this, StudentDashboardActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Clear back stack
                    startActivity(intent);
                    finish();

                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(ApplicationActivity.this, "Failed to submit application data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }


    private void showUploadConfirmationDialog(final String requirement) {
        new AlertDialog.Builder(this)
                .setTitle("Upload Confirmation")
                .setMessage("Are you sure you want to upload the document for: " + requirement + "?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    requestPermissionsBasedOnVersion(requirement); // Open file picker after confirmation.
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();
    }
}

