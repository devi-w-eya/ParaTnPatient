package com.paratn.patient;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.paratn.patient.adapters.ProfessionalAdapter;
import com.paratn.patient.data.ProfessionalRepository;
import com.paratn.patient.data.RepositoryCallback;
import com.paratn.patient.models.Professional;
import com.paratn.patient.utils.Constants;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;

public class MainActivity extends AppCompatActivity {

    private static final String ALL_LABEL = "Toutes les spécialités";

    private static final List<String> SPECIALITES_COURANTES = Arrays.asList(
            "Kinésithérapeute",
            "Infirmier(ère)",
            "Orthophoniste",
            "Psychologue",
            "Ergothérapeute",
            "Diététicien(ne) / Nutritionniste",
            "Sage-femme",
            "Podologue",
            "Orthoptiste",
            "Audioprothésiste",
            "Ostéopathe",
            "Psychomotricien(ne)"
    );

    private ProfessionalRepository professionalRepository;
    private ProfessionalAdapter adapter;

    private AutoCompleteTextView filterInput;
    private ProgressBar loadingSpinner;
    private TextView emptyStateText;
    private TextView resultsCountText;
    private RecyclerView resultsList;

    private final List<Professional> allProfessionals = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        professionalRepository = new ProfessionalRepository();

        filterInput = findViewById(R.id.specialtyInput);
        loadingSpinner = findViewById(R.id.loadingSpinner);
        emptyStateText = findViewById(R.id.emptyStateText);
        resultsCountText = findViewById(R.id.resultsCountText);
        resultsList = findViewById(R.id.resultsList);

        adapter = new ProfessionalAdapter(this::onProfessionalClicked);
        resultsList.setLayoutManager(new LinearLayoutManager(this));
        resultsList.setAdapter(adapter);

        findViewById(R.id.myRequestsButton).setOnClickListener(v ->
                startActivity(new Intent(this, MyRequestsActivity.class)));
        findViewById(R.id.myAccountButton).setOnClickListener(v ->
                startActivity(new Intent(this, AccountActivity.class)));

        filterInput.setThreshold(0);
        filterInput.setOnClickListener(v -> filterInput.showDropDown());
        filterInput.setOnItemClickListener((parent, view, position, id) -> {
            String selected = (String) parent.getItemAtPosition(position);
            applyFilter(selected);
        });

        filterInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        loadAllProfessionals();
    }
    private void loadAllProfessionals() {
        setLoading(true);
        resultsList.setVisibility(View.GONE);
        emptyStateText.setVisibility(View.GONE);
        resultsCountText.setVisibility(View.GONE);

        professionalRepository.getAllVerified(new RepositoryCallback<List<Professional>>() {
            @Override
            public void onSuccess(List<Professional> results) {
                setLoading(false);
                allProfessionals.clear();
                allProfessionals.addAll(results);
                setupSpecialtyDropdown();
                String currentFilter = filterInput.getText() != null
                        ? filterInput.getText().toString()
                        : "";
                applyFilter(currentFilter);
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                showEmptyState(message != null ? message : getString(R.string.search_error_generic));
            }
        });
    }

    private void setupSpecialtyDropdown() {
        TreeSet<String> specialites = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        specialites.addAll(SPECIALITES_COURANTES);
        for (Professional p : allProfessionals) {
            if (p.getSpecialty() != null && !p.getSpecialty().trim().isEmpty()) {
                specialites.add(p.getSpecialty().trim());
            }
        }

        List<String> options = new ArrayList<>();
        options.add(ALL_LABEL);
        options.addAll(specialites);

        ArrayAdapter<String> dropdownAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, options);
        filterInput.setAdapter(dropdownAdapter);
    }

    private void applyFilter(String query) {
        String trimmed = query == null ? "" : query.trim();
        String needle = ALL_LABEL.equalsIgnoreCase(trimmed) ? "" : trimmed.toLowerCase(Locale.getDefault());

        List<Professional> filtered = new ArrayList<>();
        for (Professional p : allProfessionals) {
            boolean matches = needle.isEmpty()
                    || (p.getSpecialty() != null && p.getSpecialty().toLowerCase(Locale.getDefault()).contains(needle))
                    || (p.getFullName() != null && p.getFullName().toLowerCase(Locale.getDefault()).contains(needle));
            if (matches) {
                filtered.add(p);
            }
        }

        adapter.submitList(filtered);

        if (filtered.isEmpty()) {
            // Deux cas bien distincts : aucun professionnel du tout (aucun filtre actif),
            // vs un filtre qui ne correspond à rien — le message affiché doit être différent,
            // sinon on dit à tort "aucun résultat pour ce filtre" alors qu'aucun filtre n'est actif.
            boolean noFilterActive = needle.isEmpty();
            showEmptyState(noFilterActive
                    ? getString(R.string.search_empty_state)
                    : getString(R.string.search_no_results));
        } else {
            emptyStateText.setVisibility(View.GONE);
            resultsList.setVisibility(View.VISIBLE);
            resultsCountText.setVisibility(View.VISIBLE);
            resultsCountText.setText(getResources().getQuantityString(
                    R.plurals.search_results_count, filtered.size(), filtered.size()));
        }
    }

    private void onProfessionalClicked(Professional professional) {
        Intent intent = new Intent(this, ProfessionalProfileActivity.class);
        intent.putExtra(Constants.EXTRA_PROFESSIONAL_ID, professional.getId());
        startActivity(intent);
    }

    private void showEmptyState(String message) {
        resultsList.setVisibility(View.GONE);
        resultsCountText.setVisibility(View.GONE);
        emptyStateText.setText(message);
        emptyStateText.setVisibility(View.VISIBLE);
    }

    private void setLoading(boolean loading) {
        loadingSpinner.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}