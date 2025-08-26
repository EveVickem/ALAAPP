package com.example.alaapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.alaapp.R;

import java.util.List;

public class UploadedRequirementAdapter extends RecyclerView.Adapter<UploadedRequirementAdapter.ViewHolder> {

    private List<String> uploadedRequirements;

    public UploadedRequirementAdapter(List<String> uploadedRequirements) {
        this.uploadedRequirements = uploadedRequirements;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_uploaded_requirement, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String requirement = uploadedRequirements.get(position);
        holder.uploadedRequirementNameTextView.setText(requirement);
    }

    @Override
    public int getItemCount() {
        return uploadedRequirements.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView uploadedRequirementNameTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            uploadedRequirementNameTextView = itemView.findViewById(R.id.uploadedRequirementNameTextView);
        }
    }
}