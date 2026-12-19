package com.paratn.patient;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.paratn.patient.data.ProfessionalRepository;
import com.paratn.patient.data.RepositoryCallback;
import com.paratn.patient.data.RequestRepository;
import com.paratn.patient.models.AppointmentRequest;
import com.paratn.patient.models.Professional;
import com.paratn.patient.models.RequestStatus;
import com.paratn.patient.utils.Constants;

import java.text.SimpleDateFormat;
import java.util.Locale;

/**
 * Détail d'une demande. Si le professionnel a posé une contre-proposition
 * (proposalStatus == PENDING), le patient peut l'accepter ou la refuser —
 * c'est le SEUL champ qu'il peut modifier après création (voir firestore.rules).
 */
public class RequestDetailActivity extends AppCompatActivity {

    private RequestRepository requestRepository;
    private ProfessionalRepository professionalRepository;

    private View loadingSpinner;
    private TextView errorText;
    private View contentLayout;
    private TextView professionalNameText;
    private TextView statusText;
    private TextView serviceText;
    private TextView requestedDateText;
    private TextView typeText;
    private View messageCard;
    private TextView messageLabel;
    private TextView messageText;
    private View proposalLayout;
    private TextView proposedDateText;
    private Button acceptButton;
    private Button declineButton;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH);

    private String requestId;
    private AppointmentRequest currentRequest;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_detail);

        requestRepository = new RequestRepository();
        professionalRepository = new ProfessionalRepository();

        loadingSpinner = findViewById(R.id.loadingSpinner);
        errorText = findViewById(R.id.errorText);
        contentLayout = findViewById(R.id.contentLayout);
        professionalNameText = findViewById(R.id.professionalNameText);
        statusText = findViewById(R.id.statusText);
        serviceText = findViewById(R.id.serviceText);
        requestedDateText = findViewById(R.id.requestedDateText);
        typeText = findViewById(R.id.typeText);
        messageCard = findViewById(R.id.messageCard);
        messageLabel = findViewById(R.id.messageLabel);
        messageText = findViewById(R.id.messageText);
        proposalLayout = findViewById(R.id.proposalLayout);
        proposedDateText = findViewById(R.id.proposedDateText);
        acceptButton = findViewById(R.id.acceptButton);
        declineButton = findViewById(R.id.declineButton);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        requestId = getIntent().getStringExtra(Constants.EXTRA_REQUEST_ID);

        if (requestId == null) {
            showError(getString(R.string.request_detail_error_generic));
            return;
        }

        acceptButton.setOnClickListener(v -> respond(true));
        declineButton.setOnClickListener(v -> respond(false));

        loadRequest();
    }

    private void loadRequest() {
        setLoading(true);
        requestRepository.getById(requestId, new RepositoryCallback<AppointmentRequest>() {
            @Override
            public void onSuccess(AppointmentRequest request) {
                currentRequest = request;
                loadProfessionalThenBind(request);
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                showError(message != null ? message : getString(R.string.request_detail_error_generic));
            }
        });
    }

    private void loadProfessionalThenBind(AppointmentRequest request) {
        professionalRepository.getById(request.getProfessionalId(), new RepositoryCallback<Professional>() {
            @Override
            public void onSuccess(Professional professional) {
                setLoading(false);
                bind(request, professional.getFullName());
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                bind(request, null);
            }
        });
    }

    private void bind(AppointmentRequest request, String professionalName) {
        professionalNameText.setText(professionalName != null ? professionalName : "");

        if (request.getStatus() != null) {
            statusText.setText(request.getStatus().getLabel());
            statusText.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(this, statusColorRes(request.getStatus()))));
        }

        String service = request.getRequestedService();
        serviceText.setText(service != null && !service.isEmpty()
                ? service
                : getString(R.string.request_detail_service_not_set));

        String period = request.getPreferredPeriod() != null ? request.getPreferredPeriod().getLabel() : "";
        String date = request.getRequestedDate() != null ? dateFormat.format(request.getRequestedDate()) : "";
        requestedDateText.setText(date + (period.isEmpty() ? "" : " — " + period));

        typeText.setText(request.getAppointmentType() != null ? request.getAppointmentType().getLabel() : "");

        String message = request.getMessage();
        boolean hasMessage = message != null && !message.isEmpty();
        messageCard.setVisibility(hasMessage ? View.VISIBLE : View.GONE);
        messageText.setText(message);

        if (request.hasPendingProposal()) {
            proposalLayout.setVisibility(View.VISIBLE);
            String proposedPeriod = request.getProposedPeriod() != null ? request.getProposedPeriod().getLabel() : "";
            String proposedDate = request.getProposedDate() != null ? dateFormat.format(request.getProposedDate()) : "";
            proposedDateText.setText(proposedDate + (proposedPeriod.isEmpty() ? "" : " — " + proposedPeriod));
        } else {
            proposalLayout.setVisibility(View.GONE);
        }

        contentLayout.setVisibility(View.VISIBLE);
    }

    private void respond(boolean accepted) {
        acceptButton.setEnabled(false);
        declineButton.setEnabled(false);

        requestRepository.respondToProposal(requestId, accepted, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                int messageRes = accepted
                        ? R.string.request_detail_proposal_accepted
                        : R.string.request_detail_proposal_declined;
                Toast.makeText(RequestDetailActivity.this, messageRes, Toast.LENGTH_SHORT).show();
                proposalLayout.setVisibility(View.GONE);
            }

            @Override
            public void onError(String message) {
                acceptButton.setEnabled(true);
                declineButton.setEnabled(true);
                Toast.makeText(RequestDetailActivity.this,
                        message != null ? message : getString(R.string.request_detail_error_generic),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private int statusColorRes(RequestStatus status) {
        switch (status) {
            case ACCEPTED:
                return R.color.para_success;
            case REFUSED:
                return R.color.para_error;
            case CLOSED:
                return R.color.para_secondary;
            case NEW:
            case VIEWED:
            case CONTACTED:
            default:
                return R.color.para_primary;
        }
    }

    private void showError(String message) {
        errorText.setText(message);
        errorText.setVisibility(View.VISIBLE);
    }

    private void setLoading(boolean loading) {
        loadingSpinner.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}