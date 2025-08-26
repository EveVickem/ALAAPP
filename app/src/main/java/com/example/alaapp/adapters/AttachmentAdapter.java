
package com.example.alaapp.adapters;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.alaapp.R;
import com.example.alaapp.models.PostAttachmentModel;
import com.example.alaapp.user.ApplicationActivity;

import java.util.List;

public class AttachmentAdapter extends RecyclerView.Adapter<AttachmentAdapter.ViewHolder> {

    private Context context;
    private String userRole;
    private List<PostAttachmentModel> attachmentList;

    public AttachmentAdapter(Context context, List<PostAttachmentModel> attachmentList, String userRole) {
        this.context = context;
        this.attachmentList = attachmentList;
        this.userRole = userRole;
        Log.d("AttachmentAdapter", "User Role received in Adapter: " + userRole);
    }

    @NonNull
    @Override
    public AttachmentAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_attachment, parent, false);
        return new ViewHolder(view); // ✅ this refers to the static inner class below
    }


    @Override
    public void onBindViewHolder(@NonNull AttachmentAdapter.ViewHolder holder, int position) {
        PostAttachmentModel attachment = attachmentList.get(position);

        holder.title.setText(attachment.getTitle());
        holder.company.setText("Company: " + attachment.getCompany());
        holder.location.setText("Location: " + attachment.getLocation());
        holder.description.setText("Description: " + attachment.getDescription());
        holder.requirements.setText("Requirements: " + attachment.getRequirements());
        holder.deadline.setText("Deadline: " + attachment.getDeadline());
        holder.available.setText(attachment.isAvailable() ? "Available" : "Not Available");

        // Show/hide buttons based on role
        if ("admin".equalsIgnoreCase(userRole)) {
            holder.postAttachmentBtn.setVisibility(View.VISIBLE);
            holder.applyNowBtn.setVisibility(View.GONE);
        } else if ("student".equalsIgnoreCase(userRole)) {
            holder.applyNowBtn.setVisibility(View.VISIBLE);
            holder.postAttachmentBtn.setVisibility(View.GONE);
        } else {
            // Hide both if role is unknown
            holder.applyNowBtn.setVisibility(View.GONE);
            holder.postAttachmentBtn.setVisibility(View.GONE);
        }

        holder.applyNowBtn.setOnClickListener(v -> {
            Log.d("AttachmentAdapter", "Apply Now clicked by user with role: " + userRole);
            Intent intent = new Intent(context, ApplicationActivity.class);
            intent.putExtra("attachmentTitle", attachment.getTitle());
            intent.putExtra("company", attachment.getCompany());
            intent.putExtra("location", attachment.getLocation());
            intent.putExtra("attachmentId", attachment.getId()); // Ensure you are passing the attachment ID
            intent.putExtra("userRole", userRole); // Pass the user role
            intent.putExtra("requirements", attachment.getRequirements()); // Pass the requirements text
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return attachmentList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, company, location, description, requirements, deadline, available;
        Button applyNowBtn, postAttachmentBtn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.attachmentTitle);
            company = itemView.findViewById(R.id.attachmentCompany);
            location = itemView.findViewById(R.id.attachmentLocation);
            description = itemView.findViewById(R.id.attachmentDescription);
            requirements = itemView.findViewById(R.id.attachmentRequirements);
            deadline = itemView.findViewById(R.id.attachmentDeadline);
            available = itemView.findViewById(R.id.attachmentAvailability);
            applyNowBtn = itemView.findViewById(R.id.applyNowBtn);
            postAttachmentBtn = itemView.findViewById(R.id.postAttachmentBtn);
        }
    }
}