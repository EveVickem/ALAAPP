package com.example.alaapp.user;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.alaapp.R;
import com.example.alaapp.adapters.StudentDashboardAdapter;
import com.example.alaapp.models.StudentDashboardModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class SearchAttachmentActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private StudentDashboardAdapter studentDashboardAdapter; // Replace with your actual adapter class
    private List<StudentDashboardModel> attachmentList = new ArrayList<>();
    private List<StudentDashboardModel> filteredEventList = new ArrayList<>();

    private DatabaseReference eventsRef;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_attachment);

        // 🔹 Initialize Firebase Realtime Database
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        eventsRef = database.getReference("events"); // Assuming "events" is the root node

        // 🔹 Initialize RecyclerView
        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        studentDashboardAdapter = new StudentDashboardAdapter(this, filteredEventList); // Pass filtered list to adapter
        recyclerView.setAdapter(studentDashboardAdapter);
        // 🔹 Fetch Events from Firebase
        fetchEvents();

        // 🔹 Set Up Search EditText
        EditText searchEditText = findViewById(R.id.search_edit_text); // Ensure this ID matches your XML
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterEvents(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void fetchEvents() {
        // Listen for data changes in the "attachments" node
        eventsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                attachmentList.clear();
                filteredEventList.clear();

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    StudentDashboardModel event = snapshot.getValue(StudentDashboardModel.class);
                    if (event != null) {
                        attachmentList.add(event);
                        filteredEventList.add(event); // Initially, add all attachments to the filtered list
                    }
                }

                // Notify adapter of data change
                studentDashboardAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle possible errors
                System.out.println("Database error: " + databaseError.getMessage());
            }
        });
    }

    private void filterEvents(String query) {
        filteredEventList.clear();

        if (query.isEmpty()) {
            // If the search query is empty, show all attachments
            filteredEventList.addAll(attachmentList);
        } else {
            // Filter attachments based on the query
            for (StudentDashboardModel attachment : attachmentList) {
                if (attachment.getTitle().toLowerCase().contains(query.toLowerCase())) {
                    filteredEventList.add(attachment);
                }
            }
        }

        // Notify adapter of data change
        studentDashboardAdapter.notifyDataSetChanged();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Remove listener to prevent memory leaks
        if (eventsRef != null) {
            eventsRef.removeEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                }
            });
        }
    }
}
