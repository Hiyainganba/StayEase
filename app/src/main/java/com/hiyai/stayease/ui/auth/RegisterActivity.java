package com.hiyai.stayease.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import com.hiyai.stayease.ui.common.ToastUtil;

import androidx.appcompat.app.AppCompatActivity;

import com.hiyai.stayease.R;
import com.hiyai.stayease.core.Validators;
import com.hiyai.stayease.data.AuthRepository;
import com.hiyai.stayease.model.UserModel;
import com.hiyai.stayease.ui.common.LabeledInputView;
import com.hiyai.stayease.ui.common.PrimaryActionButton;
import com.hiyai.stayease.ui.dashboard.GuestDashboardActivity;

public class RegisterActivity extends AppCompatActivity {
    private LabeledInputView inputFullName;
    private LabeledInputView inputEmail;
    private LabeledInputView inputPhone;
    private LabeledInputView inputPassword;
    private LabeledInputView inputConfirmPassword;
    private PrimaryActionButton btnRegister;
    private AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        authRepository = new AuthRepository(this);

        inputFullName = findViewById(R.id.inputFullName);
        inputEmail = findViewById(R.id.inputEmail);
        inputPhone = findViewById(R.id.inputPhone);
        inputPassword = findViewById(R.id.inputPassword);
        inputConfirmPassword = findViewById(R.id.inputConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);

        inputPassword.setPasswordToggleEnabled(true);
        inputConfirmPassword.setPasswordToggleEnabled(true);

        btnRegister.setOnClickListener(v -> attemptRegister());
    }

    private void attemptRegister() {
        String fullName = inputFullName.getText();
        String email = inputEmail.getText();
        String phone = inputPhone.getText();
        String password = inputPassword.getText();
        String confirmPassword = inputConfirmPassword.getText();

        String nameErr = Validators.fullName(fullName);
        if (nameErr != null) {
            inputFullName.setError(nameErr);
            return;
        }

        String emailErr = Validators.email(email);
        if (emailErr != null) {
            inputEmail.setError(emailErr);
            return;
        }

        String phoneErr = Validators.phone(phone);
        if (phoneErr != null) {
            inputPhone.setError(phoneErr);
            return;
        }

        String pwdErr = Validators.password(password);
        if (pwdErr != null) {
            inputPassword.setError(pwdErr);
            return;
        }

        String confirmErr = Validators.confirmPassword(confirmPassword, password);
        if (confirmErr != null) {
            inputConfirmPassword.setError(confirmErr);
            return;
        }

        btnRegister.setLoading(true);
        authRepository.registerGuest(fullName, email, phone, password, new AuthRepository.AuthCallback<UserModel>() {
            @Override
            public void onSuccess(UserModel user) {
                if (isFinishing()) return;
                btnRegister.setLoading(false);
                ToastUtil.showSuccess(RegisterActivity.this, "Account created successfully");
                Intent intent = new Intent(RegisterActivity.this, GuestDashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String error) {
                if (isFinishing()) return;
                btnRegister.setLoading(false);
                ToastUtil.showError(RegisterActivity.this, error);
            }
        });
    }
}
