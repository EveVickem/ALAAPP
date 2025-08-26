package com.example.alaapp.superadmin;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.alaapp.R;
import com.example.alaapp.adapters.InstitutionAdapter;
import com.example.alaapp.models.InstitutionModel;
import com.example.alaapp.utils.Constants;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class ViewInstitutionsActivity extends AppCompatActivity implements InstitutionAdapter.OnInstitutionClickListener {

    private RecyclerView recyclerView;
    private InstitutionAdapter adapter;
    private List<InstitutionModel> institutionList;
    private DatabaseReference dbRef;
    private View emptyView;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_institutions);

        initializeViews();
        setupRecyclerView();
        fetchInstitutions();
    }

    private void initializeViews() {
        recyclerView = findViewById(R.id.institutionsRecyclerView);
        emptyView = findViewById(R.id.emptyStateLayout);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupRecyclerView() {
        institutionList = new ArrayList<>();
        adapter = new InstitutionAdapter(this, institutionList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void fetchInstitutions() {
        showProgress(true);
        dbRef = FirebaseDatabase.getInstance().getReference(Constants.COMPANY_DETAILS_DB);

        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                showProgress(false);
                institutionList.clear();

                if (!snapshot.exists()) {
                    updateEmptyState();
                    return;
                }

                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    try {
                        InstitutionModel institution = dataSnapshot.getValue(InstitutionModel.class);
                        if (institution != null) {
                            institution.setId(dataSnapshot.getKey());
                            Log.d("FirebaseData", "Loaded: " + institution.getCompanyName());
                            institutionList.add(institution);
                        }
                    } catch (Exception e) {
                        Log.e("FirebaseError", "Error parsing: " + e.getMessage());
                    }
                }

                adapter.updateInstitutions(institutionList);
                updateEmptyState();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                showProgress(false);
                Log.e("FirebaseError", "Error: " + error.getMessage());
                Toast.makeText(ViewInstitutionsActivity.this,
                        "Error loading data: " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
                updateEmptyState();
            }
        });
    }

    private void showProgress(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
        emptyView.setVisibility(View.GONE);
    }

    private void updateEmptyState() {
        if (institutionList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
        }
    }

    @Override
    public void onInstitutionClick(InstitutionModel institution) {
        Toast.makeText(this, institution.getCompanyName(), Toast.LENGTH_SHORT).show();
        // Add detailed view intent here if needed
    }
}