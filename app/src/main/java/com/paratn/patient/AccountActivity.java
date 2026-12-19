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

public class AccountActivity extends AppCompatActivity {

    private AuthRepository authRepository;

    private TextView statusText;
    private View emailLayout;
    private View passwordLayout;
    private EditText emailInput;
    private EditText passwordInput;
    private TextView errorText;
    private Button registerButton;
    private Button logoutButton;
    private ProgressBar loadingSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);

        authRepository = new AuthRepository();

        statusText = findViewById(R.id.statusText);
        emailLayout = findViewById(R.id.emailLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        errorText = findViewById(R.id.errorText);
        registerButton = findViewById(R.id.registerButton);
        logoutButton = findViewById(R.id.logoutButton);
        loadingSpinner = findViewById(R.id.loadingSpinner);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        registerButton.setOnClickListener(v -> attemptRegister());
        logoutButton.setOnClickListener(v -> logout());

        refreshState();
    }

    private void refreshState() {
        boolean anonymous = authRepository.isAnonymous();

        if (anonymous) {
            statusText.setText(R.string.account_status_anonymous);
            emailLayout.setVisibility(View.VISIBLE);
            passwordLayout.setVisibility(View.VISIBLE);
            registerButton.setVisibility(View.VISIBLE);
            logoutButton.setVisibility(View.GONE);
        } else {
            String email = authRepository.getCurrentEmail();
            statusText.setText(getString(R.string.account_status_registered, email != null ? email : ""));
            emailLayout.setVisibility(View.GONE);
            passwordLayout.setVisibility(View.GONE);
            registerButton.setVisibility(View.GONE);
            logoutButton.setVisibility(View.VISIBLE);
        }
    }

    private void attemptRegister() {
        String email = emailInput.getText() != null ? emailInput.getText().toString().trim() : "";
        String password = passwordInput.getText() != null ? passwordInput.getText().toString() : "";

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            showError(getString(R.string.account_error_required_fields));
            return;
        }

        hideError();
        setLoading(true);

        authRepository.register(email, password, new RepositoryCallback<FirebaseUser>() {            @Override
            public void onSuccess(FirebaseUser user) {
                setLoading(false);
                android.widget.Toast.makeText(AccountActivity.this,
                        R.string.account_register_success, android.widget.Toast.LENGTH_SHORT).show();
                refreshState();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                showError(message != null ? message : getString(R.string.account_error_generic));
            }
        });
    }

    private void logout() {
        authRepository.signOut();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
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
        registerButton.setEnabled(!loading);
    }
}