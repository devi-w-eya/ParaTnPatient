package com.paratn.patient;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.Group;

import com.paratn.patient.data.ProfessionalRepository;
import com.paratn.patient.data.RepositoryCallback;
import com.paratn.patient.models.Professional;
import com.paratn.patient.utils.Constants;

/**
 * Détail d'un professionnel (lecture seule). Reçoit l'id via
 * Constants.EXTRA_PROFESSIONAL_ID et recharge le document depuis Firestore
 * (pas de passage d'objet complet par Intent, pour toujours avoir la donnée à jour).
 */
public class ProfessionalProfileActivity extends AppCompatActivity {

    private ProfessionalRepository professionalRepository;

    private View loadingSpinner;
    private TextView errorText;
    private Group contentGroup;
    private TextView nameText;
    private TextView specialtyText;
    private TextView cabinetText;
    private TextView addressText;

    private String professionalId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_professional_profile);

        professionalRepository = new ProfessionalRepository();

        loadingSpinner = findViewById(R.id.loadingSpinner);
        errorText = findViewById(R.id.errorText);
        contentGroup = findViewById(R.id.contentGroup);
        nameText = findViewById(R.id.nameText);
        specialtyText = findViewById(R.id.specialtyText);
        cabinetText = findViewById(R.id.cabinetText);
        addressText = findViewById(R.id.addressText);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        professionalId = getIntent().getStringExtra(Constants.EXTRA_PROFESSIONAL_ID);

        if (professionalId == null || professionalId.isEmpty()) {
            showError(getString(R.string.profile_error_not_found));
            return;
        }

        loadProfessional();

        findViewById(R.id.requestButton).setOnClickListener(v -> openRequestForm());
    }

    private void loadProfessional() {
        setLoading(true);
        professionalRepository.getById(professionalId, new RepositoryCallback<Professional>() {
            @Override
            public void onSuccess(Professional professional) {
                setLoading(false);
                bind(professional);
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                showError(message != null ? message : getString(R.string.profile_error_generic));
            }
        });
    }

    private void bind(Professional professional) {
        nameText.setText(professional.getFullName());

        String specialty = professional.getSpecialty();
        specialtyText.setText(specialty != null && !specialty.isEmpty()
                ? specialty : getString(R.string.profile_specialty_not_set));

        String cabinet = professional.getCabinetName();
        cabinetText.setText(cabinet != null && !cabinet.isEmpty()
                ? cabinet : getString(R.string.profile_cabinet_not_set));

        String address = professional.getAddress();
        addressText.setText(address != null && !address.isEmpty()
                ? address : getString(R.string.profile_address_not_set));

        contentGroup.setVisibility(View.VISIBLE);
    }

    private void openRequestForm() {
        Intent intent = new Intent(this, RequestFormActivity.class);
        intent.putExtra(Constants.EXTRA_PROFESSIONAL_ID, professionalId);
        startActivity(intent);
    }

    private void showError(String message) {
        errorText.setText(message);
        errorText.setVisibility(View.VISIBLE);
    }

    private void setLoading(boolean loading) {
        loadingSpinner.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}