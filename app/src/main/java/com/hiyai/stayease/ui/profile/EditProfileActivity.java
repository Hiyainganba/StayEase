package com.hiyai.stayease.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import com.hiyai.stayease.ui.common.ToastUtil;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.hiyai.stayease.R;
import com.hiyai.stayease.core.Validators;
import com.hiyai.stayease.data.AuthRepository;
import com.hiyai.stayease.model.UserModel;
import com.hiyai.stayease.ui.auth.LoginActivity;
import com.hiyai.stayease.ui.common.LabeledInputView;
import com.hiyai.stayease.ui.common.PrimaryActionButton;
import com.hiyai.stayease.ui.common.RoleBadgeView;
import com.hiyai.stayease.ui.common.StatusChipView;

import java.util.Locale;

public class EditProfileActivity extends AppCompatActivity {
    private MaterialToolbar toolbar;
    private TextView tvAvatarInitials;
    private RoleBadgeView roleBadgeView;
    private StatusChipView statusChipView;
    private LabeledInputView inputFullName;
    private LabeledInputView inputEmail;
    private LabeledInputView inputPhone;
    private PrimaryActionButton btnSave;
    private MaterialButton btnLogout;
    private AuthRepository authRepository;
    private UserModel currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        authRepository = new AuthRepository(this);
        currentUser = authRepository.getCurrentUser();

        toolbar = findViewById(R.id.toolbar);
        tvAvatarInitials = findViewById(R.id.tvAvatarInitials);
        roleBadgeView = findViewById(R.id.roleBadgeView);
        statusChipView = findViewById(R.id.statusChipView);
        inputFullName = findViewById(R.id.inputFullName);
        inputEmail = findViewById(R.id.inputEmail);
        inputPhone = findViewById(R.id.inputPhone);
        btnSave = findViewById(R.id.btnSave);
        btnLogout = findViewById(R.id.btnLogout);

        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        if (currentUser != null) {
            inputFullName.setText(currentUser.getFullName());
            inputEmail.setText(currentUser.getEmail());
            inputEmail.getEditText().setEnabled(false);
            inputPhone.setText(currentUser.getPhone());
            roleBadgeView.setRole(currentUser.getRole());
            statusChipView.setStatus(currentUser.getStatus());

            String initials = "U";
            if (currentUser.getFullName() != null && !currentUser.getFullName().isEmpty()) {
                String[] parts = currentUser.getFullName().trim().split("\\s+");
                if (parts.length >= 2) {
                    initials = (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase(Locale.US);
                } else if (parts.length == 1 && !parts[0].isEmpty()) {
                    initials = parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.US);
                }
            }
            tvAvatarInitials.setText(initials);
        }

        btnSave.setOnClickListener(v -> attemptSave());
        btnLogout.setOnClickListener(v -> showLogoutConfirmation());
    }

    private void attemptSave() {
        String fullName = inputFullName.getText();
        String phone = inputPhone.getText();

        String nameErr = Validators.fullName(fullName);
        if (nameErr != null) {
            inputFullName.setError(nameErr);
            return;
        }

        String phoneErr = Validators.phone(phone);
        if (phoneErr != null) {
            inputPhone.setError(phoneErr);
            return;
        }

        btnSave.setLoading(true);
        authRepository.updateProfile(fullName, phone, new AuthRepository.AuthCallback<UserModel>() {
            @Override
            public void onSuccess(UserModel user) {
                if (isFinishing()) return;
                btnSave.setLoading(false);
                ToastUtil.showSuccess(EditProfileActivity.this, "Profile updated successfully");
                finish();
            }

            @Override
            public void onError(String error) {
                if (isFinishing()) return;
                btnSave.setLoading(false);
                ToastUtil.showError(EditProfileActivity.this, error);
            }
        });
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out of StayEase?")
                .setPositiveButton("Log Out", (dialog, which) -> {
                    authRepository.logout();
                    Intent intent = new Intent(EditProfileActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
