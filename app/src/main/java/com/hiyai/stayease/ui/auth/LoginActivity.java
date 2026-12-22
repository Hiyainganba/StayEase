package com.hiyai.stayease.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import com.hiyai.stayease.ui.common.ToastUtil;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.hiyai.stayease.R;
import com.hiyai.stayease.core.Validators;
import com.hiyai.stayease.data.AuthRepository;
import com.hiyai.stayease.model.UserModel;
import com.hiyai.stayease.ui.admin.AdminDashboardActivity;
import com.hiyai.stayease.ui.common.LabeledInputView;
import com.hiyai.stayease.ui.common.PrimaryActionButton;
import com.hiyai.stayease.ui.dashboard.GuestDashboardActivity;
import com.hiyai.stayease.ui.dashboard.StaffDashboardActivity;

public class LoginActivity extends AppCompatActivity {
    private LabeledInputView inputEmail;
    private LabeledInputView inputPassword;
    private PrimaryActionButton btnLogin;
    private TextView tvForgotPassword;
    private TextView tvRegister;
    private AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authRepository = new AuthRepository(this);

        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvRegister = findViewById(R.id.tvRegister);

        inputPassword.setPasswordToggleEnabled(true);

        String notice = getIntent().getStringExtra("EXTRA_NOTICE");
        if (notice != null && !notice.isEmpty()) {
            Snackbar.make(findViewById(android.R.id.content), notice, Snackbar.LENGTH_LONG).show();
        }

        btnLogin.setOnClickListener(v -> attemptLogin());

        tvForgotPassword.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class));
        });

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void attemptLogin() {
        String email = inputEmail.getText();
        String password = inputPassword.getText();

        String emailError = Validators.email(email);
        if (emailError != null) {
            inputEmail.setError(emailError);
            return;
        }

        String passwordError = Validators.password(password);
        if (passwordError != null) {
            inputPassword.setError(passwordError);
            return;
        }

        btnLogin.setLoading(true);
        authRepository.login(email, password, new AuthRepository.AuthCallback<UserModel>() {
            @Override
            public void onSuccess(UserModel user) {
                if (isFinishing()) return;
                btnLogin.setLoading(false);
                routeToDashboard(user);
            }

            @Override
            public void onError(String error) {
                if (isFinishing()) return;
                btnLogin.setLoading(false);
                ToastUtil.showError(LoginActivity.this, error);
            }
        });
    }

    private void routeToDashboard(UserModel user) {
        Intent intent;
        switch (user.getRole()) {
            case ADMIN:
                intent = new Intent(this, AdminDashboardActivity.class);
                break;
            case STAFF:
                intent = new Intent(this, StaffDashboardActivity.class);
                break;
            case GUEST:
            default:
                intent = new Intent(this, GuestDashboardActivity.class);
                break;
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
