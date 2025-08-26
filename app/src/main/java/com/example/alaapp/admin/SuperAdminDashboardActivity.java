package com.example.alaapp.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.alaapp.LoginActivity;
import com.example.alaapp.R;
import com.example.alaapp.superadmin.ManageAdminsActivity;
import com.example.alaapp.superadmin.ManageUsersActivity; // Import the ManageUsersActivity
import com.example.alaapp.superadmin.ViewInstitutionsActivity;
import com.google.firebase.auth.FirebaseAuth;

public class SuperAdminDashboardActivity extends AppCompatActivity {

    private Button manageUsersButton;
    private Button manageAdminsButton;
    private Button viewInstitutionsButton;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_super_admin_dashboard);

        Toolbar toolbar = findViewById(R.id.topAppBar);
        setSupportActionBar(toolbar);

        mAuth = FirebaseAuth.getInstance();

        manageUsersButton = findViewById(R.id.buttonManageUsers);
        manageAdminsButton = findViewById(R.id.buttonManageAdmins);
        viewInstitutionsButton = findViewById(R.id.buttonViewInstitutions);

        manageUsersButton.setOnClickListener(v -> {
            // Intent to activity for managing regular users
            startActivity(new Intent(SuperAdminDashboardActivity.this, ManageUsersActivity.class));

            // Toast.makeText(this, "Manage Users Clicked", Toast.LENGTH_SHORT).show();
        });

        manageAdminsButton.setOnClickListener(v -> {
            // Intent to activity for managing other admin users
            startActivity(new Intent(SuperAdminDashboardActivity.this, ManageAdminsActivity.class));

            //Toast.makeText(this, "Manage Admins Clicked", Toast.LENGTH_SHORT).show();
        });

        viewInstitutionsButton.setOnClickListener(v -> {
            // Intent to activity for viewing all institutions
            startActivity(new Intent(SuperAdminDashboardActivity.this, ViewInstitutionsActivity.class));

            Toast.makeText(this, "View Institutions Clicked", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.super_admin_dashboard_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            mAuth.signOut();
            Intent intent = new Intent(SuperAdminDashboardActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}