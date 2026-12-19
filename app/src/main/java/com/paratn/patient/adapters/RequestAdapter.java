package com.paratn.patient.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.paratn.patient.R;
import com.paratn.patient.models.AppointmentRequest;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Affiche la liste des demandes du patient (écran "Mes demandes"). */
public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.ViewHolder> {

    public interface OnRequestClickListener {
        void onRequestClick(AppointmentRequest request);
    }

    private final List<AppointmentRequest> items = new ArrayList<>();
    private final OnRequestClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH);

    public RequestAdapter(OnRequestClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<AppointmentRequest> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AppointmentRequest request = items.get(position);

        String professionalName = request.getProfessionalFullName();
        holder.professionalNameText.setText(
                professionalName != null ? professionalName : "...");

        holder.serviceText.setText(request.getRequestedService());

        if (request.getRequestedDate() != null) {
            holder.dateText.setText(holder.itemView.getContext()
                    .getString(R.string.my_requests_date_prefix, dateFormat.format(request.getRequestedDate())));
        } else {
            holder.dateText.setText("");
        }

        if (request.getStatus() != null) {
            holder.statusText.setText(request.getStatus().getLabel());
        }

        holder.proposalBadge.setVisibility(request.hasPendingProposal() ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRequestClick(request);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView professionalNameText;
        final TextView serviceText;
        final TextView dateText;
        final TextView statusText;
        final TextView proposalBadge;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            professionalNameText = itemView.findViewById(R.id.professionalNameText);
            serviceText = itemView.findViewById(R.id.serviceText);
            dateText = itemView.findViewById(R.id.dateText);
            statusText = itemView.findViewById(R.id.statusText);
            proposalBadge = itemView.findViewById(R.id.proposalBadge);
        }
    }
}