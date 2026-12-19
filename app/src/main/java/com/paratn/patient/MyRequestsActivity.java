package com.paratn.patient;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.ListenerRegistration;
import com.paratn.patient.adapters.RequestAdapter;
import com.paratn.patient.data.AuthRepository;
import com.paratn.patient.data.ProfessionalRepository;
import com.paratn.patient.data.RepositoryCallback;
import com.paratn.patient.data.RequestListener;
import com.paratn.patient.data.RequestRepository;
import com.paratn.patient.models.AppointmentRequest;
import com.paratn.patient.models.Professional;
import com.paratn.patient.utils.Constants;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Liste en temps réel des demandes du patient connecté. Le document d'une demande
 * ne contient que professionalId (pas le nom), donc on résout le nom/la spécialité
 * du professionnel à part pour l'affichage, avec un petit cache pour éviter de
 * retélécharger le même profil à chaque mise à jour de la liste.
 */
public class MyRequestsActivity extends AppCompatActivity {

    private AuthRepository authRepository;
    private RequestRepository requestRepository;
    private ProfessionalRepository professionalRepository;

    private RequestAdapter adapter;
    private TextView emptyStateText;
    private RecyclerView requestsList;

    private ListenerRegistration listenerRegistration;
    private final Map<String, Professional> professionalCache = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_requests);

        authRepository = new AuthRepository();
        requestRepository = new RequestRepository();
        professionalRepository = new ProfessionalRepository();

        emptyStateText = findViewById(R.id.emptyStateText);
        requestsList = findViewById(R.id.requestsList);

        adapter = new RequestAdapter(this::onRequestClicked);
        requestsList.setLayoutManager(new LinearLayoutManager(this));
        requestsList.setAdapter(adapter);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());
    }

    @Override
    protected void onStart() {
        super.onStart();
        String patientId = authRepository.getCurrentUid();
        if (patientId == null) {
            showEmpty(getString(R.string.my_requests_error_generic));
            return;
        }
        listenerRegistration = requestRepository.listenForPatient(patientId, new RequestListener() {
            @Override
            public void onChanged(List<AppointmentRequest> requests) {
                resolveProfessionalNames(requests);
            }

            @Override
            public void onError(String message) {
                showEmpty(message != null ? message : getString(R.string.my_requests_error_generic));
            }
        });
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (listenerRegistration != null) {
            listenerRegistration.remove();
            listenerRegistration = null;
        }
    }

    /** Remplit professionalFullName/professionalSpecialty pour chaque demande avant affichage. */
    private void resolveProfessionalNames(List<AppointmentRequest> requests) {
        if (requests.isEmpty()) {
            adapter.submitList(requests);
            showEmpty(getString(R.string.my_requests_empty_state));
            return;
        }
        requestsList.setVisibility(View.VISIBLE);
        emptyStateText.setVisibility(View.GONE);

        for (AppointmentRequest request : requests) {
            Professional cached = professionalCache.get(request.getProfessionalId());
            if (cached != null) {
                applyProfessional(request, cached);
            } else {
                professionalRepository.getById(request.getProfessionalId(), new RepositoryCallback<Professional>() {
                    @Override
                    public void onSuccess(Professional professional) {
                        professionalCache.put(request.getProfessionalId(), professional);
                        applyProfessional(request, professional);
                        adapter.submitList(requests);
                    }

                    @Override
                    public void onError(String message) {
                        // Le nom reste vide (adapter affiche "..."), pas bloquant pour le reste.
                    }
                });
            }
        }
        adapter.submitList(requests);
    }

    private void applyProfessional(AppointmentRequest request, Professional professional) {
        request.setProfessionalFullName(professional.getFullName());
        request.setProfessionalSpecialty(professional.getSpecialty());
    }

    private void onRequestClicked(AppointmentRequest request) {
        Intent intent = new Intent(this, RequestDetailActivity.class);
        intent.putExtra(Constants.EXTRA_REQUEST_ID, request.getId());
        startActivity(intent);
    }

    private void showEmpty(String message) {
        requestsList.setVisibility(View.GONE);
        emptyStateText.setText(message);
        emptyStateText.setVisibility(View.VISIBLE);
    }
}