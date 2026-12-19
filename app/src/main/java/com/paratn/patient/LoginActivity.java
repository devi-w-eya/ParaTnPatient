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
 * Entry screen. On create we immediately ensure an anonymous Firebase session exists
 * (so the patient can browse/search without an account, per the product decision).
 * The form here lets a patient who already created a real account sign back in.
 * Creating a new account happens on its own screen, RegisterActivity.
 */
public class LoginActivity extends AppCompatActivity {

    private AuthRepository authRepository;

    private EditText emailInput;
    private EditText passwordInput;
    private TextView errorText;
    private Button loginButton;
    private ProgressBar loadingSpinner;
    private TextView createAccountText;
    private TextView browseWithoutAccountText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authRepository = new AuthRepository();

        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        errorText = findViewById(R.id.errorText);
        loginButton = findViewById(R.id.loginButton);
        loadingSpinner = findViewById(R.id.loadingSpinner);
        createAccountText = findViewById(R.id.createAccountText);
        browseWithoutAccountText = findViewById(R.id.browseWithoutAccountText);

        // Make sure there is always a signed-in user (anonymous at minimum) as soon as the
        // app opens, so security rules relying on request.auth != null are satisfied even
        // before the patient chooses anything on this screen.
        setLoading(true);
        authRepository.ensureSignedIn(new RepositoryCallback<FirebaseUser>() {
            @Override
            public void onSuccess(FirebaseUser user) {
                setLoading(false);
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                showError(message != null ? message : getString(R.string.error_network));
            }
        });

        loginButton.setOnClickListener(v -> attemptLogin());
        createAccountText.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
        browseWithoutAccountText.setOnClickListener(v -> goToMain());
    }

    private void attemptLogin() {
        String email = emailInput.getText() != null ? emailInput.getText().toString().trim() : "";
        String password = passwordInput.getText() != null ? passwordInput.getText().toString() : "";

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            showError(getString(R.string.login_error_generic));
            return;
        }

        hideError();
        setLoading(true);

        authRepository.signIn(email, password, new RepositoryCallback<FirebaseUser>() {
            @Override
            public void onSuccess(FirebaseUser user) {
                setLoading(false);
                goToMain();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                showError(message != null ? message : getString(R.string.login_error_generic));
            }
        });
    }

    private void goToMain() {
        startActivity(new Intent(LoginActivity.this, MainActivity.class));
        finish();
    }

    private void setLoading(boolean loading) {
        loadingSpinner.setVisibility(loading ? View.VISIBLE : View.GONE);
        loginButton.setEnabled(!loading);
    }

    private void showError(String message) {
        errorText.setText(message);
        errorText.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        errorText.setVisibility(View.GONE);
    }
}