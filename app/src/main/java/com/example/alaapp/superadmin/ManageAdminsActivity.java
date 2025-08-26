package com.example.alaapp.superadmin;

import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.alaapp.R;
import com.example.alaapp.adapters.AdminApprovalAdapter;
import com.example.alaapp.models.ManageAdminModel;
import com.example.alaapp.utils.Constants;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ManageAdminsActivity extends AppCompatActivity {

    private RecyclerView adminsRecyclerView;
    private AdminApprovalAdapter adminApprovalAdapter;
    private List<ManageAdminModel> pendingAdminList;
    private DatabaseReference usersRef;
    private TextView emptyTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_admins);

        Toolbar toolbar = findViewById(R.id.topAppBar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        adminsRecyclerView = findViewById(R.id.adminsRecyclerView);
        emptyTextView = findViewById(R.id.emptyTextView);

        adminsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        pendingAdminList = new ArrayList<>();
        adminApprovalAdapter = new AdminApprovalAdapter(pendingAdminList, this);
        adminsRecyclerView.setAdapter(adminApprovalAdapter);

        usersRef = FirebaseDatabase.getInstance().getReference(Constants.USERS_DB);

        loadPendingAdmins();
    }

    private void loadPendingAdmins() {
        Query query = usersRef.orderByChild("role").equalTo("admin");
        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                pendingAdminList.clear();
                if (dataSnapshot.exists()) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        String userId = snapshot.getKey();
                        String username = snapshot.child("username").getValue(String.class);
                        String email = snapshot.child("email").getValue(String.class);
                        String role = snapshot.child("role").getValue(String.class);
                        Boolean isApproved = snapshot.child("isApproved").getValue(Boolean.class);

                        // Check if the admin role is requested but not yet approved
                        if (role != null && role.equals("admin") && (isApproved == null || !isApproved)) {
                            ManageAdminModel admin = new ManageAdminModel(userId, username, email, role);
                            pendingAdminList.add(admin);
                        }
                    }
                    adminApprovalAdapter.notifyDataSetChanged();
                    updateEmptyTextViewVisibility();
                } else {
                    updateEmptyTextViewVisibility();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("ManageAdmins", "Error loading pending admins: " + databaseError.getMessage());
                Toast.makeText(ManageAdminsActivity.this, "Failed to load pending admins.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateEmptyTextViewVisibility() {
        if (pendingAdminList.isEmpty()) {
            adminsRecyclerView.setVisibility(View.GONE);
            emptyTextView.setVisibility(View.VISIBLE);
        } else {
            adminsRecyclerView.setVisibility(View.VISIBLE);
            emptyTextView.setVisibility(View.GONE);
        }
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