package com.hiyai.stayease.ui.auth;

import android.os.Bundle;
import com.hiyai.stayease.ui.common.ToastUtil;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.hiyai.stayease.R;
import com.hiyai.stayease.core.Validators;
import com.hiyai.stayease.data.AuthRepository;
import com.hiyai.stayease.ui.common.LabeledInputView;
import com.hiyai.stayease.ui.common.PrimaryActionButton;

public class ForgotPasswordActivity extends AppCompatActivity {
    private LabeledInputView inputEmail;
    private PrimaryActionButton btnReset;
    private MaterialButton btnBackToLogin;
    private AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        authRepository = new AuthRepository(this);

        inputEmail = findViewById(R.id.inputEmail);
        btnReset = findViewById(R.id.btnReset);
        btnBackToLogin = findViewById(R.id.btnBackToLogin);

        btnReset.setOnClickListener(v -> attemptReset());
        btnBackToLogin.setOnClickListener(v -> finish());
    }

    private void attemptReset() {
        String email = inputEmail.getText();
        String emailError = Validators.email(email);
        if (emailError != null) {
            inputEmail.setError(emailError);
            return;
        }

        btnReset.setLoading(true);
        authRepository.sendPasswordReset(email, new AuthRepository.AuthCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (isFinishing()) return;
                btnReset.setLoading(false);
                ToastUtil.showSuccess(ForgotPasswordActivity.this, "Password reset instructions sent to your email.");
                finish();
            }

            @Override
            public void onError(String error) {
                if (isFinishing()) return;
                btnReset.setLoading(false);
                ToastUtil.showError(ForgotPasswordActivity.this, error);
            }
        });
    }
}
