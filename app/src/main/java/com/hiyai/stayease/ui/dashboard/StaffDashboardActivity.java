package com.hiyai.stayease.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;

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
import com.hiyai.stayease.ui.common.DashboardStatCardView;
import com.hiyai.stayease.ui.common.EmptyStateView;

public class StaffDashboardActivity extends AppCompatActivity {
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

        if (!RoleGuard.enforceRole(this, currentUser, UserRole.STAFF)) {
            return;
        }

        setContentView(R.layout.activity_staff_dashboard);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        contentContainer = findViewById(R.id.fragmentContainer);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_overview) {
                showOverviewTab();
                return true;
            } else if (id == R.id.nav_rooms) {
                showRoomsTab();
                return true;
            } else if (id == R.id.nav_requests) {
                showRequestsTab();
                return true;
            }
            return false;
        });

        showOverviewTab();
    }

    private void showOverviewTab() {
        contentContainer.removeAllViews();
        View view = getLayoutInflater().inflate(R.layout.tab_staff_overview, contentContainer, false);

        DashboardStatCardView cardCheckIns = view.findViewById(R.id.cardCheckIns);
        DashboardStatCardView cardCheckOuts = view.findViewById(R.id.cardCheckOuts);
        DashboardStatCardView cardRequests = view.findViewById(R.id.cardRequests);
        DashboardStatCardView cardOccupied = view.findViewById(R.id.cardOccupied);

        cardCheckIns.setTitle("Check-ins Today");
        cardCheckIns.setValue("0");
        cardCheckOuts.setTitle("Check-outs Today");
        cardCheckOuts.setValue("0");
        cardRequests.setTitle("Pending Requests");
        cardRequests.setValue("0");
        cardOccupied.setTitle("Occupied Rooms");
        cardOccupied.setValue("--");

        contentContainer.addView(view);
    }

    private void showRoomsTab() {
        contentContainer.removeAllViews();
        View view = getLayoutInflater().inflate(R.layout.tab_common_empty, contentContainer, false);
        EmptyStateView emptyState = view.findViewById(R.id.emptyState);
        emptyState.setTitle("Room Status");
        emptyState.setMessage("No room status records yet.");
        contentContainer.addView(view);
    }

    private void showRequestsTab() {
        contentContainer.removeAllViews();
        View view = getLayoutInflater().inflate(R.layout.tab_common_empty, contentContainer, false);
        EmptyStateView emptyState = view.findViewById(R.id.emptyState);
        emptyState.setTitle("Guest Requests");
        emptyState.setMessage("No guest requests in queue.");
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
                        Intent intent = Routes.login(StaffDashboardActivity.this);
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
