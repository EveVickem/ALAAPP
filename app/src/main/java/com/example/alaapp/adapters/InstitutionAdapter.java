package com.example.alaapp.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.alaapp.R;
import com.example.alaapp.models.InstitutionModel;
import java.util.List;

public class InstitutionAdapter extends RecyclerView.Adapter<InstitutionAdapter.InstitutionViewHolder> {

    private final Context context;
    private List<InstitutionModel> institutionList;
    private final OnInstitutionClickListener listener;

    public interface OnInstitutionClickListener {
        void onInstitutionClick(InstitutionModel institution);
    }

    public InstitutionAdapter(Context context, List<InstitutionModel> institutionList, OnInstitutionClickListener listener) {
        this.context = context;
        this.institutionList = institutionList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public InstitutionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_institution, parent, false);
        return new InstitutionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InstitutionViewHolder holder, int position) {
        InstitutionModel institution = institutionList.get(position);
        holder.bind(institution);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null && holder.getAdapterPosition() != RecyclerView.NO_POSITION) {
                listener.onInstitutionClick(institutionList.get(holder.getAdapterPosition()));
            }
        });
    }

    @Override
    public int getItemCount() {
        return institutionList.size();
    }

    public void updateInstitutions(List<InstitutionModel> newList) {
        institutionList = newList;
        notifyDataSetChanged();
    }

    static class InstitutionViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName, tvEmail, tvPhone, tvAddress, tvWebsite;

        InstitutionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.institutionNameTextView);
            tvEmail = itemView.findViewById(R.id.institutionEmailTextView);
            tvPhone = itemView.findViewById(R.id.institutionPhoneTextView);
            tvAddress = itemView.findViewById(R.id.institutionAddressTextView);
            tvWebsite = itemView.findViewById(R.id.institutionWebsiteTextView);
        }

        void bind(InstitutionModel institution) {
            tvName.setText(institution.getCompanyName());
            tvEmail.setText(institution.getCompanyEmail());
            tvPhone.setText(institution.getFormattedPhone());
            tvAddress.setText(institution.getCompanyAddress());

            if (institution.getCompanyWebsite() != null && !institution.getCompanyWebsite().isEmpty()) {
                tvWebsite.setVisibility(View.VISIBLE);
                tvWebsite.setText(institution.getCompanyWebsite());
                tvWebsite.setOnClickListener(v -> {
                    String url = institution.getCompanyWebsite();
                    if (!url.startsWith("http://") && !url.startsWith("https://")) {
                        url = "http://" + url;
                    }
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    itemView.getContext().startActivity(browserIntent);
                });
            } else {
                tvWebsite.setVisibility(View.GONE);
            }


        }
    }
}