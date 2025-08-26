
package com.example.alaapp.user;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.alaapp.LoginActivity;
import com.example.alaapp.R;
import com.example.alaapp.adapters.AttachmentAdapter;
import com.example.alaapp.models.PostAttachmentModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class StudentDashboardActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private TextView welcomeMessage;
    private TextInputEditText searchBar;
    private TextInputLayout searchContainer;
    private RecyclerView attachmentsRecyclerView;
    private BottomNavigationView bottomNavigation;
    private AttachmentAdapter adapter;
    private List<PostAttachmentModel> attachmentList = new ArrayList<>();
    private List<PostAttachmentModel> filteredList = new ArrayList<>();
    private ProgressBar progressBar;
    private LinearLayout emptyState;
    private DatabaseReference attachmentsRef;
    private String userRole = "student"; // Hardcoded for this activity

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        welcomeMessage = findViewById(R.id.welcomeMessage);
        searchContainer = findViewById(R.id.searchContainer);
        searchBar = findViewById(R.id.searchBar);
        attachmentsRecyclerView = findViewById(R.id.attachmentsRecyclerView);
        bottomNavigation = findViewById(R.id.bottomNavigation);
        progressBar = findViewById(R.id.progressBar);
        emptyState = findViewById(R.id.emptyState);

        if (user != null && user.getEmail() != null) {
            String username = user.getEmail().split("@")[0];
            welcomeMessage.setText("Welcome, " + username + "!");
        }

        attachmentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AttachmentAdapter(this, filteredList, userRole); // Initialize adapter with user role
        attachmentsRecyclerView.setAdapter(adapter);

        attachmentsRef = FirebaseDatabase.getInstance().getReference("attachments"); // Corrected reference name

        loadAttachments();
        setupSearch();

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                return true;
            } else if (itemId == R.id.nav_applications) {
                startActivity(new Intent(this, ApplicationActivity.class));
                return true;
            } else if (itemId == R.id.nav_notifications) {
                startActivity(new Intent(this, NotificationActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            return false;
        });
    }

    private void loadAttachments() {
        progressBar.setVisibility(View.VISIBLE);
        attachmentsRecyclerView.setVisibility(View.GONE);
        emptyState.setVisibility(View.GONE);

        attachmentsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                attachmentList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    PostAttachmentModel model = dataSnapshot.getValue(PostAttachmentModel.class);
                    if (model != null && model.isAvailable()) { // Only add if available is true
                        model.setId(dataSnapshot.getKey());
                        attachmentList.add(model);
                    }
                }

                filteredList.clear();
                filteredList.addAll(attachmentList);
                adapter.notifyDataSetChanged();

                progressBar.setVisibility(View.GONE);
                attachmentsRecyclerView.setVisibility(View.VISIBLE);
                checkEmptyState();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(StudentDashboardActivity.this, "Failed to load attachments", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupSearch() {
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterAttachments(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        searchBar.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                filterAttachments(searchBar.getText().toString());
                return true;
            }
            return false;
        });
    }

    private void filterAttachments(String query) {
        filteredList.clear();
        if (query.isEmpty()) {
            filteredList.addAll(attachmentList);
        } else {
            String lowerQuery = query.toLowerCase();
            for (PostAttachmentModel item : attachmentList) {
                if (item.isAvailable() && ( // Ensure it's still available
                        item.getTitle().toLowerCase().contains(lowerQuery) ||
                                item.getCompany().toLowerCase().contains(lowerQuery) ||
                                item.getLocation().toLowerCase().contains(lowerQuery) ||
                                item.getDescription().toLowerCase().contains(lowerQuery) ||
                                item.getRequirements().toLowerCase().contains(lowerQuery) ||
                                item.getDeadline().toLowerCase().contains(lowerQuery))) {
                    filteredList.add(item);
                }
            }
        }
        adapter.notifyDataSetChanged();
        checkEmptyState();
    }

    private void checkEmptyState() {
        if (filteredList.isEmpty() && progressBar.getVisibility() == View.GONE) {
            attachmentsRecyclerView.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        } else {
            attachmentsRecyclerView.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_student_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_help) {
            startActivity(new Intent(this, HelpActivity.class));
            return true;
        } else if (id == R.id.menu_logout) {
            logoutUser();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void logoutUser() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    mAuth.signOut();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();
    }
}