package com.example.alaapp.adapters;

import android.content.Context;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.alaapp.R;
import com.example.alaapp.models.ManageAdminModel;
import com.example.alaapp.utils.Constants;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class AdminApprovalAdapter extends RecyclerView.Adapter<AdminApprovalAdapter.ViewHolder> {

    private List<ManageAdminModel> userList;
    private Context context;
    private DatabaseReference usersRef;

    public AdminApprovalAdapter(List<ManageAdminModel> userList, Context context) {
        this.userList = userList;
        this.context = context;
        this.usersRef = FirebaseDatabase.getInstance().getReference(Constants.USERS_DB);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.admin_approval_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ManageAdminModel user = userList.get(position);
        holder.userNameTextView.setText("Name: " + user.getUsername());
        holder.userEmailTextView.setText("Email: " + user.getEmail());
        holder.userRoleTextView.setText("Role: " + user.getRole());

        holder.approveButton.setOnClickListener(v -> {
            showApproveConfirmationDialog(user.getUserId(), position, user.getUsername());
        });

        holder.declineButton.setOnClickListener(v -> {
            showDeclineConfirmationDialog(user.getUserId(), position, user.getUsername());
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView userNameTextView;
        TextView userEmailTextView;
        TextView userRoleTextView;
        Button approveButton;
        Button declineButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            userNameTextView = itemView.findViewById(R.id.userNameTextView);
            userEmailTextView = itemView.findViewById(R.id.userEmailTextView);
            userRoleTextView = itemView.findViewById(R.id.userRoleTextView);
            approveButton = itemView.findViewById(R.id.approveButton);
            declineButton = itemView.findViewById(R.id.declineButton);
        }
    }

    private void showApproveConfirmationDialog(String userId, int position, String username) {
        new AlertDialog.Builder(context)
                .setTitle("Approve Admin")
                .setMessage("Are you sure you want to approve " + username + " as an admin?")
                .setPositiveButton("Yes, Approve", (dialog, which) -> approveAdmin(userId, position))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void approveAdmin(String userId, int position) {
        usersRef.child(userId).child("isApproved").setValue(true)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Admin approved successfully!", Toast.LENGTH_SHORT).show();
                    removeItem(position);
                })
                .addOnFailureListener(e -> Toast.makeText(context, "Failed to approve admin.", Toast.LENGTH_SHORT).show());
    }

    private void showDeclineConfirmationDialog(String userId, int position, String username) {
        new AlertDialog.Builder(context)
                .setTitle("Decline Admin")
                .setMessage("Are you sure you want to decline " + username + "'s admin request?")
                .setPositiveButton("Yes, Decline", (dialog, which) -> declineAdmin(userId, position))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void declineAdmin(String userId, int position) {
        // Option 1: Change role back to "user" and set isApproved to false
        usersRef.child(userId).child("role").setValue("user")
                .addOnSuccessListener(aVoid -> {
                    usersRef.child(userId).child("isApproved").setValue(false)
                            .addOnSuccessListener(aVoid2 -> {
                                Toast.makeText(context, "Admin declined successfully!", Toast.LENGTH_SHORT).show();
                                removeItem(position);
                            })
                            .addOnFailureListener(e2 -> Toast.makeText(context, "Failed to update approval status after decline.", Toast.LENGTH_SHORT).show());
                })
                .addOnFailureListener(e -> Toast.makeText(context, "Failed to decline admin role.", Toast.LENGTH_SHORT).show());

        // Option 2: Delete the user entirely (uncomment if needed)
        // usersRef.child(userId).removeValue()
        //         .addOnSuccessListener(aVoid -> {
        //             Toast.makeText(context, "Admin declined and user removed.", Toast.LENGTH_SHORT).show();
        //             removeItem(position);
        //         })
        //         .addOnFailureListener(e -> Toast.makeText(context, "Failed to decline and remove admin.", Toast.LENGTH_SHORT).show());
    }

    private void removeItem(int position) {
        if (position >= 0 && position < userList.size()) {
            userList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, getItemCount());
        }
    }
}