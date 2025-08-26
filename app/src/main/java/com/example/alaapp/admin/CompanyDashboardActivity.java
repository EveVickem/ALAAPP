package com.example.alaapp.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.alaapp.LoginActivity;
import com.example.alaapp.R;
import com.example.alaapp.adapters.ApplicationAdapter;
import com.example.alaapp.models.ApplicationModel;
import com.example.alaapp.superadmin.ManageUsersActivity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CompanyDashboardActivity extends AppCompatActivity {

    private RecyclerView recyclerViewApplications;
    private ApplicationAdapter applicationAdapter;
    private List<ApplicationModel> applicationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_company_dashboard);

        // Initialize Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Initialize RecyclerView
        recyclerViewApplications = findViewById(R.id.recycler_view_applications);
        recyclerViewApplications.setLayoutManager(new LinearLayoutManager(this));

        // Load dummy data
        applicationList = getDummyApplications();
        applicationAdapter = new ApplicationAdapter(this, applicationList);
        recyclerViewApplications.setAdapter(applicationAdapter);
    }

    // Inflate menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_company_dashboard, menu);
        return true;
    }

    // Handle menu item clicks
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_post_attachment) {
            startActivity(new Intent(this, PostAttachmentActivity.class));
            return true;
        } else if (id == R.id.action_add_admin) {
            startActivity(new Intent(this, AddAdminActivity.class));
            return true;
        } else if (id == R.id.action_manage_users) {
            startActivity(new Intent(this, ManageUsersActivity.class));
            return true;
        } else if (id == R.id.action_manage_applications) {
            startActivity(new Intent(this, ManageApplicationsActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // Dummy data for RecyclerView - Changed to return ApplicationModel
    private List<ApplicationModel> getDummyApplications() {
        List<ApplicationModel> list = new ArrayList<>();
        // You need to provide all the parameters expected by the ApplicationModel constructor
        // ApplicationModel(String applicationId, String userId, String attachmentId, String fullName, String email, String phone, Map<String, String> uploadedFiles, long timestamp)
        Map<String, String> files1 = new HashMap<>();
        files1.put("Resume", "url_to_resume1");
        list.add(new ApplicationModel("appId1", "user1", "attach1", "John Doe", "john.doe@example.com", "123-456-7890", files1, System.currentTimeMillis()));

        Map<String, String> files2 = new HashMap<>();
        files2.put("Transcript", "url_to_transcript2");
        list.add(new ApplicationModel("appId2", "user2", "attach2", "Jane Smith", "jane.smith@example.com", "987-654-3210", files2, System.currentTimeMillis() - 1000));

        Map<String, String> files3 = new HashMap<>();
        files3.put("Cover Letter", "url_to_coverletter3");
        list.add(new ApplicationModel("appId3", "user3", "attach3", "Peter Jones", "peter.jones@example.com", "555-123-4567", files3, System.currentTimeMillis() - 2000));
        return list;
    }
}