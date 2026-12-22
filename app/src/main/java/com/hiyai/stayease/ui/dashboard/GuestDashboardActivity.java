package com.hiyai.stayease.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import com.hiyai.stayease.ui.common.ToastUtil;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.hiyai.stayease.R;
import com.hiyai.stayease.core.RoleGuard;
import com.hiyai.stayease.core.Routes;
import com.hiyai.stayease.data.AuthRepository;
import com.hiyai.stayease.model.UserModel;
import com.hiyai.stayease.model.UserRole;
import com.hiyai.stayease.model.AccountStatus;
import com.hiyai.stayease.data.UserFirestoreDataSource;
import com.google.firebase.firestore.ListenerRegistration;
import com.hiyai.stayease.ui.common.EmptyStateView;
import com.hiyai.stayease.ui.common.RoleBadgeView;

public class GuestDashboardActivity extends AppCompatActivity {
    private AuthRepository authRepository;
    private UserModel currentUser;
    private FrameLayout contentContainer;
    private UserFirestoreDataSource firestoreDataSource;
    private ListenerRegistration userProfileListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        authRepository = new AuthRepository(this);
        firestoreDataSource = new UserFirestoreDataSource();
        currentUser = authRepository.getCurrentUser();

        if (!RoleGuard.enforceRole(this, currentUser, UserRole.GUEST)) {
            return;
        }

        setContentView(R.layout.activity_guest_dashboard);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        contentContainer = findViewById(R.id.fragmentContainer);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                showHomeTab();
                return true;
            } else if (id == R.id.nav_rooms) {
                showRoomsTab();
                return true;
            } else if (id == R.id.nav_bookings) {
                showBookingsTab();
                return true;
            }
            return false;
        });

        showHomeTab();
    }

    private void showHomeTab() {
        contentContainer.removeAllViews();
        View view = getLayoutInflater().inflate(R.layout.tab_guest_home, contentContainer, false);

        TextView tvWelcome = view.findViewById(R.id.tvWelcome);
        RoleBadgeView roleBadge = view.findViewById(R.id.roleBadge);
        EmptyStateView emptyState = view.findViewById(R.id.emptyState);

        String firstName = currentUser != null && currentUser.getFullName() != null
                ? currentUser.getFullName().split("\\s+")[0] : "Guest";
        tvWelcome.setText("Welcome back, " + firstName + "!");
        if (currentUser != null) {
            roleBadge.setRole(currentUser.getRole());
        }

        emptyState.setTitle("No Upcoming Stays");
        emptyState.setMessage("You have no active or upcoming hotel reservations.");

        contentContainer.addView(view);
    }

    private void showRoomsTab() {
        contentContainer.removeAllViews();
        View view = getLayoutInflater().inflate(R.layout.tab_common_empty, contentContainer, false);
        EmptyStateView emptyState = view.findViewById(R.id.emptyState);
        emptyState.setTitle("Room Catalog");
        emptyState.setMessage("Room catalog arrives in Week 2.");
        emptyState.setAction("Refresh", v -> ToastUtil.showSuccess(this, "Refreshed"));
        contentContainer.addView(view);
    }

    private void showBookingsTab() {
        contentContainer.removeAllViews();
        View view = getLayoutInflater().inflate(R.layout.tab_common_empty, contentContainer, false);
        EmptyStateView emptyState = view.findViewById(R.id.emptyState);
        emptyState.setTitle("No Bookings");
        emptyState.setMessage("You have not made any bookings yet.");
        contentContainer.addView(view);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (currentUser != null && currentUser.getUid() != null) {
            userProfileListener = firestoreDataSource.listenToUserProfile(currentUser.getUid(), new UserFirestoreDataSource.ProfileCallback() {
                @Override
                public void onSuccess(UserModel user) {
                    if (isFinishing() || isDestroyed()) return;
                    if (user != null && user.getStatus() == AccountStatus.DISABLED) {
                        authRepository.logout();
                        Intent intent = Routes.login(GuestDashboardActivity.this);
                        intent.putExtra("EXTRA_NOTICE", "Your account has been disabled.");
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }
                }
                @Override
                public void onError(Exception e) {
                }
            });
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (userProfileListener != null) {
            userProfileListener.remove();
            userProfileListener = null;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_edit_profile) {
            startActivity(Routes.editProfile(this));
            return true;
        } else if (id == R.id.action_logout) {
            showLogoutConfirmation();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showLogoutConfirmation() {
        if (isFinishing() || isDestroyed()) return;
        new AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Log Out", (dialog, which) -> {
                    authRepository.logout();
                    startActivity(Routes.login(this).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
