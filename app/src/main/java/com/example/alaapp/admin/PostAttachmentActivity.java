
package com.example.alaapp.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.alaapp.R;
import com.example.alaapp.models.PostAttachmentModel;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class PostAttachmentActivity extends AppCompatActivity {

    private EditText editTitle, editCompany, editLocation, editDescription, editRequirements, editDeadline;
    private Switch switchAvailable;
    private Button btnPost;

    private DatabaseReference attachmentsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_attachment);

        // Initialize Firebase Database
        attachmentsRef = FirebaseDatabase.getInstance().getReference("attachments");

        // Initialize views
        editTitle = findViewById(R.id.editTitle);
        editCompany = findViewById(R.id.editCompany);
        editLocation = findViewById(R.id.editLocation);
        editDescription = findViewById(R.id.editDescription);
        editRequirements = findViewById(R.id.editRequirements);
        editDeadline = findViewById(R.id.editDeadline);
        switchAvailable = findViewById(R.id.switchAvailable);
        btnPost = findViewById(R.id.btnPost);

        // Post button click
        btnPost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                postAttachment();
            }
        });
    }


    private void postAttachment() {
        String title = editTitle.getText().toString().trim();
        String company = editCompany.getText().toString().trim();
        String location = editLocation.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        String requirements = editRequirements.getText().toString().trim();
        String deadline = editDeadline.getText().toString().trim();
        boolean available = switchAvailable.isChecked();

        // Validate input
        if (title.isEmpty() || company.isEmpty() || location.isEmpty() ||
                description.isEmpty() || requirements.isEmpty() || deadline.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create model
        PostAttachmentModel attachment = new PostAttachmentModel(title, company, location, description, requirements, deadline, available);

        // Save to Firebase
        String key = attachmentsRef.push().getKey();
        if (key != null) {
            attachmentsRef.child(key).setValue(attachment)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(PostAttachmentActivity.this, "Attachment posted successfully!", Toast.LENGTH_SHORT).show();
                        clearFields();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(PostAttachmentActivity.this, "Failed to post: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void clearFields() {
        editTitle.setText("");
        editCompany.setText("");
        editLocation.setText("");
        editDescription.setText("");
        editRequirements.setText("");
        editDeadline.setText("");
        switchAvailable.setChecked(false);
    }
}