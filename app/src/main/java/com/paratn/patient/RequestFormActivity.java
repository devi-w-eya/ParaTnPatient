package com.paratn.patient;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.paratn.patient.data.AuthRepository;
import com.paratn.patient.data.RepositoryCallback;
import com.paratn.patient.data.RequestRepository;
import com.paratn.patient.models.AppointmentType;
import com.paratn.patient.models.PreferredPeriod;
import com.paratn.patient.utils.Constants;

import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Formulaire de création d'une demande de rendez-vous pour un professionnel donné.
 * Le patient (même anonyme) saisit lui-même ses coordonnées : il n'existe pas de
 * profil patient stocké côté Firestore, tout est dénormalisé dans le document de
 * la demande (voir RequestRepository / firestore.rules côté pro).
 */
public class RequestFormActivity extends AppCompatActivity {

    private AuthRepository authRepository;
    private RequestRepository requestRepository;

    private EditText nameInput;
    private EditText phoneInput;
    private EditText emailInput;
    private EditText addressInput;
    private EditText serviceInput;
    private TextView selectedDateText;
    private Spinner periodSpinner;
    private RadioGroup appointmentTypeGroup;
    private EditText messageInput;
    private TextView errorText;
    private Button submitButton;
    private ProgressBar loadingSpinner;

    private String professionalId;
    private Date selectedDate;

    private static final PreferredPeriod[] PERIODS = {
            PreferredPeriod.MORNING, PreferredPeriod.AFTERNOON, PreferredPeriod.EVENING
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_form);

        authRepository = new AuthRepository();
        requestRepository = new RequestRepository();

        professionalId = getIntent().getStringExtra(Constants.EXTRA_PROFESSIONAL_ID);

        nameInput = findViewById(R.id.nameInput);
        phoneInput = findViewById(R.id.phoneInput);
        emailInput = findViewById(R.id.emailInput);
        addressInput = findViewById(R.id.addressInput);
        serviceInput = findViewById(R.id.serviceInput);
        selectedDateText = findViewById(R.id.selectedDateText);
        periodSpinner = findViewById(R.id.periodSpinner);
        appointmentTypeGroup = findViewById(R.id.appointmentTypeGroup);
        messageInput = findViewById(R.id.messageInput);
        errorText = findViewById(R.id.errorText);
        submitButton = findViewById(R.id.submitButton);
        loadingSpinner = findViewById(R.id.loadingSpinner);

        String[] periodLabels = new String[PERIODS.length];
        for (int i = 0; i < PERIODS.length; i++) {
            periodLabels[i] = PERIODS[i].getLabel();
        }
        ArrayAdapter<String> periodAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, periodLabels);
        periodSpinner.setAdapter(periodAdapter);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        findViewById(R.id.pickDateButton).setOnClickListener(v -> showDatePicker());
        submitButton.setOnClickListener(v -> submitRequest());
    }

    private void showDatePicker() {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            Calendar chosen = Calendar.getInstance();
            chosen.set(year, month, dayOfMonth, 0, 0, 0);
            selectedDate = chosen.getTime();
            selectedDateText.setText(String.format(Locale.FRENCH, "%02d/%02d/%04d", dayOfMonth, month + 1, year));
        }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(System.currentTimeMillis());
        dialog.show();
    }

    private void submitRequest() {
        String name = text(nameInput);
        String phone = text(phoneInput);
        String email = text(emailInput);
        String address = text(addressInput);
        String service = text(serviceInput);
        String message = text(messageInput);

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone) || selectedDate == null
                || professionalId == null) {
            showError(getString(R.string.request_form_error_required_fields));
            return;
        }

        PreferredPeriod period = PERIODS[periodSpinner.getSelectedItemPosition()];
        AppointmentType type = appointmentTypeGroup.getCheckedRadioButtonId() == R.id.radioHome
                ? AppointmentType.HOME
                : AppointmentType.CABINET;

        String patientId = authRepository.getCurrentUid();
        if (patientId == null) {
            showError(getString(R.string.request_form_error_generic));
            return;
        }

        hideError();
        setLoading(true);

        requestRepository.createRequest(patientId, professionalId, name, phone, email, address,
                service, selectedDate, period, type, message, new RepositoryCallback<String>() {
                    @Override
                    public void onSuccess(String requestId) {
                        setLoading(false);
                        Toast.makeText(RequestFormActivity.this, R.string.request_form_success, Toast.LENGTH_SHORT).show();
                        finish();
                    }

                    @Override
                    public void onError(String errorMessage) {
                        setLoading(false);
                        showError(errorMessage != null ? errorMessage : getString(R.string.request_form_error_generic));
                    }
                });
    }

    private String text(EditText input) {
        return input.getText() != null ? input.getText().toString().trim() : "";
    }

    private void showError(String message) {
        errorText.setText(message);
        errorText.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        errorText.setVisibility(View.GONE);
    }

    private void setLoading(boolean loading) {
        loadingSpinner.setVisibility(loading ? View.VISIBLE : View.GONE);
        submitButton.setEnabled(!loading);
    }
}