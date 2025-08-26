package com.example.alaapp.user;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.alaapp.LoginActivity;
import com.example.alaapp.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.android.material.bottomnavigation.BottomNavigationView;


public class ProfileActivity extends AppCompatActivity {

    private TextView profileName, profileEmail, profilePhone;
    private ImageView profileImage, profileMenu;
    private FirebaseAuth mAuth;
    private DatabaseReference userRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();

        // Initialize UI Components
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        profileImage = findViewById(R.id.profileImage);
        profileName = findViewById(R.id.profileName);
        profileEmail = findViewById(R.id.profileEmail);
        profilePhone = findViewById(R.id.profilePhone);
        profileMenu = findViewById(R.id.profileMenu);

        // Initialize Bottom Navigation
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();

                if (id == R.id.nav_home) {
                    startActivity(new Intent(ProfileActivity.this, StudentDashboardActivity.class));
                    return true;
                } else if (id == R.id.nav_applications) {
                    startActivity(new Intent(ProfileActivity.this, ApplicationActivity.class));
                    return true;
                } else if (id == R.id.nav_notifications) {
                    startActivity(new Intent(ProfileActivity.this, NotificationActivity.class));
                    return true;
                } else if (id == R.id.nav_profile) {
                    return true; // Already in ProfileActivity
                }

                return false;
            }
        });

        // Set selected item
        bottomNavigationView.setSelectedItemId(R.id.nav_profile);


        // Check if user is logged in
        if (user != null) {
            String userId = user.getUid();
            userRef = FirebaseDatabase.getInstance().getReference("Users").child(userId);

            // Fetch user details from Firebase Database
            userRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        String name = snapshot.child("name").getValue(String.class);
                        String email = snapshot.child("email").getValue(String.class);
                        String phone = snapshot.child("phone").getValue(String.class);

                        // Set retrieved data to Textviews
                        profileName.setText(name != null ? name : "No Name");
                        profileEmail.setText(email != null ? email : "No Email");
                        profilePhone.setText(phone != null ? phone : "No Phone Number");
                    } else {
                        Toast.makeText(ProfileActivity.this, "User data not found!", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(ProfileActivity.this, "Failed to load profile", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            // Redirect to login screen if no user is logged in
            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
            finish();
        }

        // Handle profile menu click
        profileMenu.setOnClickListener(view -> showPopupMenu(view));
    }



    // Show dropdown menu when clicking on profile menu icon
    private void showPopupMenu(View view) {
        PopupMenu popupMenu = new PopupMenu(this, view);
        popupMenu.getMenuInflater().inflate(R.menu.profile_menu, popupMenu.getMenu());

        popupMenu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();

            if (id == R.id.menu_edit_profile) {
                startActivity(new Intent(ProfileActivity.this, EditProfileActivity.class));
                return true;
            } else if (id == R.id.menu_change_password) {
                startActivity(new Intent(ProfileActivity.this, ChangePasswordActivity.class));
                return true;
            } else if (id == R.id.menu_delete_account) {
                startActivity(new Intent(ProfileActivity.this, DeleteAccountActivity.class));
                return true;
            } else if (id == R.id.menu_logout) {
                logoutUser();
                return true;
            }

            return false;
        });

        popupMenu.show();
    }

    // Handle toolbar back button
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Logout Function
    private void logoutUser() {
        mAuth.signOut();

        // Clear SharedPreferences
        SharedPreferences preferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        preferences.edit().clear().apply();

        // Redirect to Login
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();


    }
}
