package com.paratn.patient.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.paratn.patient.R;
import com.paratn.patient.models.Professional;

import java.util.ArrayList;
import java.util.List;

/** Affiche la liste des professionnels trouvés par la recherche. */
public class ProfessionalAdapter extends RecyclerView.Adapter<ProfessionalAdapter.ViewHolder> {

    /** Appelé quand le patient tape sur un résultat. */
    public interface OnProfessionalClickListener {
        void onProfessionalClick(Professional professional);
    }

    private final List<Professional> items = new ArrayList<>();
    private final OnProfessionalClickListener listener;

    public ProfessionalAdapter(OnProfessionalClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Professional> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_professional, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Professional professional = items.get(position);
        String fullName = professional.getFullName();
        holder.nameText.setText(fullName);
        holder.avatarText.setText(initialsFor(fullName));

        String specialty = professional.getSpecialty();
        Context context = holder.itemView.getContext();
        holder.specialtyText.setText(specialty != null && !specialty.trim().isEmpty()
                ? specialty : context.getString(R.string.item_specialty_not_set));

        holder.cabinetText.setText(professional.getCabinetName());
        holder.addressText.setText(professional.getAddress());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onProfessionalClick(professional);
            }
        });
    }

    /** Initiale(s) affichée(s) dans l'avatar rond, ex. "Amine Trabelsi" -> "A". */
    private static String initialsFor(String fullName) {
        if (fullName == null) {
            return "?";
        }
        String trimmed = fullName.trim();
        if (trimmed.isEmpty()) {
            return "?";
        }
        return trimmed.substring(0, 1).toUpperCase();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView avatarText;
        final TextView nameText;
        final TextView specialtyText;
        final TextView cabinetText;
        final TextView addressText;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            avatarText = itemView.findViewById(R.id.avatarText);
            nameText = itemView.findViewById(R.id.nameText);
            specialtyText = itemView.findViewById(R.id.specialtyText);
            cabinetText = itemView.findViewById(R.id.cabinetText);
            addressText = itemView.findViewById(R.id.addressText);
        }
    }
}
