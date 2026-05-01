// ════════════════════════════════════════════════════════════
// LoginActivity.java
// ════════════════════════════════════════════════════════════
package com.nexacity.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.gms.auth.api.signin.*;
import com.google.firebase.auth.FirebaseAuth;
import com.nexacity.app.MainActivity;
import com.nexacity.app.R;
import com.nexacity.app.databinding.ActivityLoginBinding;
import com.nexacity.app.viewmodel.AuthViewModel;
import com.nexacity.app.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private static final int RC_GOOGLE = 9001;

    private ActivityLoginBinding b;
    private AuthViewModel vm;
    private GoogleSignInClient googleClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Already logged in → skip to MainActivity
        if (SessionManager.get(this).isLoggedIn()) {
            goMain();
            return;
        }

        // Edge-to-edge (iOS 26 style)
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);

        b = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        vm = new ViewModelProvider(this).get(AuthViewModel.class);
        setupGoogle();
        setupClicks();
        observe();
    }

    private void setupGoogle() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(
            GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build();
        googleClient = GoogleSignIn.getClient(this, gso);
    }

    private void setupClicks() {
        b.btnLogin.setOnClickListener(v -> {
            String email = b.etEmail.getText().toString().trim();
            String pass  = b.etPassword.getText().toString();
            if (TextUtils.isEmpty(email)) { b.tilEmail.setError("Введи email"); return; }
            if (TextUtils.isEmpty(pass))  { b.tilPassword.setError("Введи пароль"); return; }
            b.tilEmail.setError(null); b.tilPassword.setError(null);
            vm.login(email, pass);
        });

        b.btnGoogle.setOnClickListener(v ->
            startActivityForResult(googleClient.getSignInIntent(), RC_GOOGLE));

        b.btnFaceId.setOnClickListener(v -> showBiometric());

        b.tvRegister.setOnClickListener(v ->
            startActivity(new Intent(this, RegisterActivity.class)));

        b.tvForgotPassword.setOnClickListener(v ->
            startActivity(new Intent(this, ForgotPasswordActivity.class)));
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == RC_GOOGLE) {
            GoogleSignIn.getSignedInAccountFromIntent(data)
                .addOnSuccessListener(acc -> vm.loginWithGoogle(acc.getIdToken()))
                .addOnFailureListener(e -> toast("Google: " + e.getMessage()));
        }
    }

    private void observe() {
        vm.getAuthState().observe(this, state -> {
            switch (state.status) {
                case LOADING:
                    b.progressBar.setVisibility(View.VISIBLE);
                    b.btnLogin.setEnabled(false);
                    break;
                case SUCCESS:
                    b.progressBar.setVisibility(View.GONE);
                    goMain();
                    break;
                case ERROR:
                    b.progressBar.setVisibility(View.GONE);
                    b.btnLogin.setEnabled(true);
                    toast(state.message);
                    break;
            }
        });
    }

    private void showBiometric() {
        androidx.biometric.BiometricPrompt bp = new androidx.biometric.BiometricPrompt(
            this, getMainExecutor(),
            new androidx.biometric.BiometricPrompt.AuthenticationCallback() {
                @Override public void onAuthenticationSucceeded(
                        androidx.biometric.BiometricPrompt.AuthenticationResult r) {
                    if (SessionManager.get(LoginActivity.this).isLoggedIn()) goMain();
                    else toast("Сначала войди обычным способом");
                }
                @Override public void onAuthenticationError(int code, CharSequence err) {
                    if (code != androidx.biometric.BiometricPrompt.ERROR_USER_CANCELED)
                        toast(err.toString());
                }
            });
        bp.authenticate(new androidx.biometric.BiometricPrompt.PromptInfo.Builder()
            .setTitle("NexaCity")
            .setSubtitle("Вход по биометрии")
            .setNegativeButtonText("Отмена")
            .build());
    }

    private void goMain() {
        startActivity(new Intent(this, MainActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }
}

// ════════════════════════════════════════════════════════════
