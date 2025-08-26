package com.example.alaapp.user;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.alaapp.R;
import com.example.alaapp.adapters.NotificationAdapter;
import com.example.alaapp.models.NotificationModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class NotificationActivity extends AppCompatActivity implements BottomNavigationView.OnNavigationItemSelectedListener {

    private RecyclerView recyclerView;
    private NotificationAdapter notificationAdapter;
    private List<NotificationModel> notificationList;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        // Initialize RecyclerView
        recyclerView = findViewById(R.id.recyclerViewNotifications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Sample Notifications
        notificationList = new ArrayList<>();
        notificationList.add(new NotificationModel("Application Approved", "Your application has been approved!", "Just now"));
        notificationList.add(new NotificationModel("New Attachment Opportunity", "A new attachment position is available!", "2 hours ago"));
        notificationList.add(new NotificationModel("Application Rejected", "Your application has been rejected.", "1 day ago"));

        // Set Adapter
        notificationAdapter = new NotificationAdapter(notificationList);
        recyclerView.setAdapter(notificationAdapter);

        // Initialize Bottom Navigation
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setOnNavigationItemSelectedListener(this);

        // Set selected item (since we're in Notifications)
        bottomNavigationView.setSelectedItemId(R.id.nav_notifications);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_home) {
            startActivity(new Intent(this, StudentDashboardActivity.class));
            return true;
        } else if (id == R.id.nav_applications) {
            startActivity(new Intent(this, ApplicationActivity.class));
            return true;
        } else if (id == R.id.nav_notifications) {
            return true;
        } else if (id == R.id.nav_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        }
        return false;
    }
}
