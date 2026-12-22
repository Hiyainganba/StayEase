package com.hiyai.stayease.ui.auth;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.hiyai.stayease.R;
import com.hiyai.stayease.core.ErrorHandler;
import com.hiyai.stayease.core.RoleGuard;
import com.hiyai.stayease.data.AuthRepository;
import com.hiyai.stayease.data.UserFirestoreDataSource;
import com.hiyai.stayease.model.AccountStatus;
import com.hiyai.stayease.model.UserModel;

public class SplashActivity extends AppCompatActivity {
    private AuthRepository authRepository;
    private UserFirestoreDataSource firestoreDataSource;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        authRepository = new AuthRepository(this);
        firestoreDataSource = new UserFirestoreDataSource();

        getWindow().getDecorView().postDelayed(this::checkSessionAndRoute, 1000);
    }

    private void checkSessionAndRoute() {
        if (isFinishing() || isDestroyed()) return;

        if (!authRepository.isSignedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String uid = authRepository.getCurrentUserId();
        if (uid == null) {
            authRepository.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        firestoreDataSource.getUserProfile(uid, new UserFirestoreDataSource.ProfileCallback() {
            @Override
            public void onSuccess(UserModel user) {
                if (isFinishing() || isDestroyed()) return;
                if (user.getStatus() == AccountStatus.DISABLED) {
                    authRepository.logout();
                    Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                    intent.putExtra("EXTRA_NOTICE", "Your account has been disabled.");
                    startActivity(intent);
                    finish();
                    return;
                }
                RoleGuard.routeForUser(SplashActivity.this, user);
                finish();
            }

            @Override
            public void onError(Exception e) {
                if (isFinishing() || isDestroyed()) return;
                UserModel localUser = authRepository.getCurrentUser();
                if (localUser != null && localUser.getStatus() != AccountStatus.DISABLED) {
                    RoleGuard.routeForUser(SplashActivity.this, localUser);
                    finish();
                } else {
                    Snackbar.make(findViewById(android.R.id.content), ErrorHandler.getFriendlyMessage(e), Snackbar.LENGTH_INDEFINITE)
                            .setAction("Retry", v -> checkSessionAndRoute())
                            .show();
                }
            }
        });
    }
}
