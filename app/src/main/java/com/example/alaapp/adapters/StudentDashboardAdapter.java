package com.example.alaapp.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.alaapp.R;
import com.example.alaapp.user.ApplicationActivity;
import com.example.alaapp.models.StudentDashboardModel;

import java.util.ArrayList;
import java.util.List;

public class StudentDashboardAdapter extends RecyclerView.Adapter<StudentDashboardAdapter.ViewHolder> {
    private Context context;
    private List<StudentDashboardModel> attachments;

    public StudentDashboardAdapter(Context context, List<StudentDashboardModel> attachments) {
        this.context = context;
        this.attachments = attachments;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_attachment_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StudentDashboardModel item = attachments.get(position);
        holder.titleTextView.setText(item.getTitle());
        holder.companyTextView.setText(item.getCompany());
        holder.locationTextView.setText(item.getLocation());

        holder.applyButton.setOnClickListener(v -> {
            Intent intent = new Intent(context, ApplicationActivity.class);
            intent.putExtra("attachmentTitle", item.getTitle());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return attachments.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView, companyTextView, locationTextView;
        Button applyButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.attachmentTitle);
            companyTextView = itemView.findViewById(R.id.attachmentCompany);
            locationTextView = itemView.findViewById(R.id.attachmentLocation);
            applyButton = itemView.findViewById(R.id.applyNowButton);
        }
    }
}
