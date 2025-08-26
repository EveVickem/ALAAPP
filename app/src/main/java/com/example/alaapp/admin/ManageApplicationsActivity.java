package com.example.alaapp.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.alaapp.R;
import com.example.alaapp.adapters.ManageApplicationAdapter;
import com.example.alaapp.models.ManageApplicationModel;
import com.example.alaapp.adapters.ManageApplicationAdapter;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;

public class ManageApplicationsActivity extends AppCompatActivity {

    private RecyclerView recyclerViewApplications;
    private ManageApplicationAdapter applicationAdapter;
    private List<ManageApplicationModel> applicationList;
    private DatabaseReference databaseReference;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_applications);

        recyclerViewApplications = findViewById(R.id.recyclerViewApplications);
        progressBar = findViewById(R.id.progressBar);

        recyclerViewApplications.setLayoutManager(new LinearLayoutManager(this));

        applicationList = new ArrayList<>();
        applicationAdapter = new ManageApplicationAdapter(applicationList, this);
        recyclerViewApplications.setAdapter(applicationAdapter);

        databaseReference = FirebaseDatabase.getInstance().getReference("Applications");
        fetchApplications();
    }

    private void fetchApplications() {
        progressBar.setVisibility(View.VISIBLE);

        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                applicationList.clear();
                for (DataSnapshot applicationSnapshot : snapshot.getChildren()) {
                    ManageApplicationModel application = applicationSnapshot.getValue(ManageApplicationModel.class);
                    applicationList.add(application);
                }
                applicationAdapter.notifyDataSetChanged();
                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ManageApplicationsActivity.this, "Failed to load applications!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
