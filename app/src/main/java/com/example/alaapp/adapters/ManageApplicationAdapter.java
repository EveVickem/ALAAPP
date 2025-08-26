package com.example.alaapp.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.alaapp.R;
import com.example.alaapp.models.ManageApplicationModel;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.List;

public class ManageApplicationAdapter extends RecyclerView.Adapter<ManageApplicationAdapter.ViewHolder> {

    private List<ManageApplicationModel> applicationList;
    private Context context;

    public ManageApplicationAdapter(List<ManageApplicationModel> applicationList, Context context) {
        this.applicationList = applicationList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_application, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ManageApplicationModel application = applicationList.get(position);
        holder.tvStudentName.setText(application.getStudentName());
        holder.tvCompanyName.setText(application.getCompanyName());
        holder.tvStatus.setText(application.getStatus());

        holder.btnApprove.setOnClickListener(v -> updateApplicationStatus(application, "Approved"));
        holder.btnReject.setOnClickListener(v -> updateApplicationStatus(application, "Rejected"));
    }

    @Override
    public int getItemCount() {
        return applicationList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvStudentName, tvCompanyName, tvStatus;
        Button btnApprove, btnReject;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStudentName = itemView.findViewById(R.id.tvStudentName);
            tvCompanyName = itemView.findViewById(R.id.tvCompanyName);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }

    private void updateApplicationStatus(ManageApplicationModel application, String newStatus) {
        DatabaseReference applicationRef = FirebaseDatabase.getInstance().getReference("Applications").child(application.getApplicationId());
        applicationRef.child("status").setValue(newStatus)
                .addOnSuccessListener(aVoid -> Toast.makeText(context, "Application " + newStatus, Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(context, "Failed to update status!", Toast.LENGTH_SHORT).show());
    }
}
