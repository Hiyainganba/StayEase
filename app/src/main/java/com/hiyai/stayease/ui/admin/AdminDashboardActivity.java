package com.hiyai.stayease.ui.admin;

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
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.ListenerRegistration;
import com.hiyai.stayease.R;
import com.hiyai.stayease.core.RoleGuard;
import com.hiyai.stayease.core.Routes;
import com.hiyai.stayease.data.AuthRepository;
import com.hiyai.stayease.data.UserAdminDataSource;
import com.hiyai.stayease.model.UserModel;
import com.hiyai.stayease.model.UserRole;
import com.hiyai.stayease.model.AccountStatus;
import com.hiyai.stayease.data.UserFirestoreDataSource;
import com.hiyai.stayease.ui.common.DashboardStatCardView;
import com.hiyai.stayease.ui.common.EmptyStateView;

import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity {
    private AuthRepository authRepository;
    private UserAdminDataSource adminDataSource;
    private UserFirestoreDataSource firestoreDataSource;
    private ListenerRegistration usersListener;
    private ListenerRegistration userProfileListener;
    private FrameLayout contentContainer;

    private DashboardStatCardView cardTotalUsers;
    private DashboardStatCardView cardGuests;
    private DashboardStatCardView cardStaff;
    private DashboardStatCardView cardDisabled;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        authRepository = new AuthRepository(this);
        firestoreDataSource = new UserFirestoreDataSource();
        UserModel currentUser = authRepository.getCurrentUser();

        if (!RoleGuard.enforceRole(this, currentUser, UserRole.ADMIN)) {
            return;
        }

        adminDataSource = new UserAdminDataSource();

        setContentView(R.layout.activity_admin_dashboard);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        contentContainer = findViewById(R.id.fragmentContainer);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_overview) {
                showOverviewTab();
                return true;
            } else if (id == R.id.nav_users) {
                showUsersTab();
                return true;
            } else if (id == R.id.nav_setup) {
                showSetupTab();
                return true;
            }
            return false;
        });

        showOverviewTab();
    }

    @Override
    protected void onStart() {
        super.onStart();
        UserModel currentUser = authRepository.getCurrentUser();
        if (currentUser != null && currentUser.getUid() != null) {
            userProfileListener = firestoreDataSource.listenToUserProfile(currentUser.getUid(), new UserFirestoreDataSource.ProfileCallback() {
                @Override
                public void onSuccess(UserModel user) {
                    if (isFinishing() || isDestroyed()) return;
                    if (user != null && user.getStatus() == AccountStatus.DISABLED) {
                        authRepository.logout();
                        Intent intent = Routes.login(AdminDashboardActivity.this);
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

        usersListener = adminDataSource.listenAllUsers(new UserAdminDataSource.UsersCallback() {
            @Override
            public void onUsersLoaded(List<UserModel> users) {
                if (isFinishing() || isDestroyed()) return;
                UserAdminDataSource.UserCounts counts = adminDataSource.computeUserCounts(users);
                updateStats(counts);
            }

            @Override
            public void onError(String error) {
                // Silently handle stat updates or show toast if needed
            }
        });
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (usersListener != null) {
            usersListener.remove();
            usersListener = null;
        }
        if (userProfileListener != null) {
            userProfileListener.remove();
            userProfileListener = null;
        }
    }

    private void updateStats(UserAdminDataSource.UserCounts counts) {
        if (cardTotalUsers != null) cardTotalUsers.setValue(String.valueOf(counts.total));
        if (cardGuests != null) cardGuests.setValue(String.valueOf(counts.guests));
        if (cardStaff != null) cardStaff.setValue(String.valueOf(counts.staff));
        if (cardDisabled != null) cardDisabled.setValue(String.valueOf(counts.disabled));
    }

    private void showOverviewTab() {
        contentContainer.removeAllViews();
        View view = getLayoutInflater().inflate(R.layout.tab_admin_overview, contentContainer, false);

        cardTotalUsers = view.findViewById(R.id.cardTotalUsers);
        cardGuests = view.findViewById(R.id.cardGuests);
        cardStaff = view.findViewById(R.id.cardStaff);
        cardDisabled = view.findViewById(R.id.cardDisabled);
        MaterialButton btnOpenUsers = view.findViewById(R.id.btnOpenUsers);

        cardTotalUsers.setTitle("Total Users");
        cardTotalUsers.setValue("--");
        cardGuests.setTitle("Guests");
        cardGuests.setValue("--");
        cardStaff.setTitle("Staff");
        cardStaff.setValue("--");
        cardDisabled.setTitle("Disabled Accounts");
        cardDisabled.setValue("--");

        btnOpenUsers.setOnClickListener(v -> startActivity(Routes.userManagement(this)));

        contentContainer.addView(view);
    }

    private void showUsersTab() {
        contentContainer.removeAllViews();
        View view = getLayoutInflater().inflate(R.layout.tab_admin_users_entry, contentContainer, false);
        MaterialButton btnManageUsers = view.findViewById(R.id.btnManageUsers);
        btnManageUsers.setOnClickListener(v -> startActivity(Routes.userManagement(this)));
        contentContainer.addView(view);
    }

    private void showSetupTab() {
        contentContainer.removeAllViews();
        View view = getLayoutInflater().inflate(R.layout.tab_admin_setup, contentContainer, false);
        
        MaterialButton btnManageRooms = view.findViewById(R.id.btnManageRooms);
        MaterialButton btnManageBookings = view.findViewById(R.id.btnManageBookings);
        
        btnManageRooms.setOnClickListener(v -> startActivity(new Intent(this, RoomManagementActivity.class)));
        btnManageBookings.setOnClickListener(v -> startActivity(new Intent(this, BookingManagementActivity.class)));
        
        contentContainer.addView(view);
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
