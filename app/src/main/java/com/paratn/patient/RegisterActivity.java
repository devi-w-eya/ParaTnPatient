package com.paratn.patient;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseUser;
import com.paratn.patient.data.AuthRepository;
import com.paratn.patient.data.RepositoryCallback;

/**
 * Écran d'inscription, séparé de LoginActivity. Crée un vrai compte e-mail/mot de
 * passe (AuthRepository.register) ; si le patient naviguait déjà en anonyme, le
 * même uid est conservé donc ses demandes déjà envoyées restent liées à lui.
 */
public class RegisterActivity extends AppCompatActivity {

    private AuthRepository authRepository;

    private EditText emailInput;
    private EditText passwordInput;
    private TextView errorText;
    private Button registerButton;
    private ProgressBar loadingSpinner;
    private TextView alreadyAccountText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        authRepository = new AuthRepository();

        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        errorText = findViewById(R.id.errorText);
        registerButton = findViewById(R.id.registerButton);
        loadingSpinner = findViewById(R.id.loadingSpinner);
        alreadyAccountText = findViewById(R.id.alreadyAccountText);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        registerButton.setOnClickListener(v -> attemptRegister());
        alreadyAccountText.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        String email = emailInput.getText() != null ? emailInput.getText().toString().trim() : "";
        String password = passwordInput.getText() != null ? passwordInput.getText().toString() : "";

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            showError(getString(R.string.register_error_required_fields));
            return;
        }

        hideError();
        setLoading(true);

        authRepository.register(email, password, new RepositoryCallback<FirebaseUser>() {
            @Override
            public void onSuccess(FirebaseUser user) {
                setLoading(false);
                startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                finish();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                showError(message != null ? message : getString(R.string.register_error_generic));
            }
        });
    }

    private void setLoading(boolean loading) {
        loadingSpinner.setVisibility(loading ? View.VISIBLE : View.GONE);
        registerButton.setEnabled(!loading);
    }

    private void showError(String message) {
        errorText.setText(message);
        errorText.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        errorText.setVisibility(View.GONE);
    }
}