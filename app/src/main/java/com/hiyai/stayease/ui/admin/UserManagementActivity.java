package com.hiyai.stayease.ui.admin;

import android.os.Bundle;
import android.view.View;
import com.hiyai.stayease.ui.common.ToastUtil;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.firestore.ListenerRegistration;
import com.hiyai.stayease.R;
import com.hiyai.stayease.core.RoleGuard;
import com.hiyai.stayease.data.AuthRepository;
import com.hiyai.stayease.data.UserAdminDataSource;
import com.hiyai.stayease.model.AccountStatus;
import com.hiyai.stayease.model.UserModel;
import com.hiyai.stayease.model.UserRole;
import com.hiyai.stayease.ui.common.DebouncedSearchView;
import com.hiyai.stayease.ui.common.EmptyStateView;
import com.hiyai.stayease.ui.common.LoadingOverlayView;
import com.hiyai.stayease.ui.common.UserAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class UserManagementActivity extends AppCompatActivity {
    private UserAdminDataSource adminDataSource;
    private ListenerRegistration usersListener;

    private RecyclerView recyclerViewUsers;
    private EmptyStateView emptyStateView;
    private LoadingOverlayView loadingOverlay;
    private DebouncedSearchView searchView;
    private ChipGroup chipGroupRoles;

    private UserAdapter userAdapter;
    private List<UserModel> allUsers = new ArrayList<>();
    private String currentQuery = "";
    private UserRole selectedRoleFilter = null;
    private String currentAdminUid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AuthRepository authRepository = new AuthRepository(this);
        UserModel currentUser = authRepository.getCurrentUser();

        if (!RoleGuard.enforceRole(this, currentUser, UserRole.ADMIN)) {
            return;
        }

        currentAdminUid = currentUser.getUid();
        adminDataSource = new UserAdminDataSource();

        setContentView(R.layout.activity_user_management);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerViewUsers = findViewById(R.id.recyclerViewUsers);
        emptyStateView = findViewById(R.id.emptyStateView);
        loadingOverlay = findViewById(R.id.loadingOverlay);
        searchView = findViewById(R.id.searchView);
        chipGroupRoles = findViewById(R.id.chipGroupRoles);

        recyclerViewUsers.setLayoutManager(new LinearLayoutManager(this));
        userAdapter = new UserAdapter();
        userAdapter.setShowSwitch(true);
        recyclerViewUsers.setAdapter(userAdapter);

        userAdapter.setOnUserActionListener(new UserAdapter.OnUserActionListener() {
            @Override
            public void onUserClick(UserModel user) {}

            @Override
            public void onStatusSwitchChanged(UserModel user, boolean isActive) {
                if (user.getUid() != null && user.getUid().equals(currentAdminUid)) {
                    ToastUtil.showError(UserManagementActivity.this, "You cannot modify your own admin account status.");
                    filterAndDisplayUsers();
                    return;
                }
                AccountStatus newStatus = isActive ? AccountStatus.ACTIVE : AccountStatus.DISABLED;
                showStatusChangeConfirmation(user, newStatus);
            }
        });

        searchView.setOnSearchQueryListener(query -> {
            currentQuery = query != null ? query.toLowerCase(Locale.US) : "";
            filterAndDisplayUsers();
        });

        chipGroupRoles.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipAll) {
                selectedRoleFilter = null;
            } else if (checkedId == R.id.chipGuest) {
                selectedRoleFilter = UserRole.GUEST;
            } else if (checkedId == R.id.chipStaff) {
                selectedRoleFilter = UserRole.STAFF;
            } else if (checkedId == R.id.chipAdmin) {
                selectedRoleFilter = UserRole.ADMIN;
            }
            filterAndDisplayUsers();
        });

        emptyStateView.setTitle("No Users Found");
        emptyStateView.setMessage("No users match the current filter.");
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadingOverlay.show("Loading users...");
        usersListener = adminDataSource.listenAllUsers(new UserAdminDataSource.UsersCallback() {
            @Override
            public void onUsersLoaded(List<UserModel> users) {
                if (isFinishing() || isDestroyed()) return;
                loadingOverlay.hide();
                allUsers = users != null ? users : new ArrayList<>();
                filterAndDisplayUsers();
            }

            @Override
            public void onError(String error) {
                if (isFinishing() || isDestroyed()) return;
                loadingOverlay.hide();
                emptyStateView.setTitle("Error");
                emptyStateView.setMessage(error);
                emptyStateView.setAction("Retry", v -> {
                    emptyStateView.setAction(null, null);
                    loadingOverlay.show("Retrying...");
                    onStart();
                });
                recyclerViewUsers.setVisibility(View.GONE);
                emptyStateView.setVisibility(View.VISIBLE);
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
    }

    private void filterAndDisplayUsers() {
        if (isFinishing() || isDestroyed()) return;
        List<UserModel> filtered = new ArrayList<>();
        for (UserModel user : allUsers) {
            if (selectedRoleFilter != null && user.getRole() != selectedRoleFilter) {
                continue;
            }
            if (!currentQuery.isEmpty()) {
                String name = user.getFullName() != null ? user.getFullName().toLowerCase(Locale.US) : "";
                String email = user.getEmail() != null ? user.getEmail().toLowerCase(Locale.US) : "";
                if (!name.contains(currentQuery) && !email.contains(currentQuery)) {
                    continue;
                }
            }
            filtered.add(user);
        }

        userAdapter.setUsers(filtered);
        if (filtered.isEmpty()) {
            recyclerViewUsers.setVisibility(View.GONE);
            emptyStateView.setVisibility(View.VISIBLE);
        } else {
            recyclerViewUsers.setVisibility(View.VISIBLE);
            emptyStateView.setVisibility(View.GONE);
        }
    }

    private void showStatusChangeConfirmation(UserModel user, AccountStatus newStatus) {
        String actionName = newStatus == AccountStatus.ACTIVE ? "activate" : "disable";
        new AlertDialog.Builder(this)
                .setTitle("Confirm Status Change")
                .setMessage("Are you sure you want to " + actionName + " " + user.getFullName() + "?")
                .setPositiveButton("Confirm", (dialog, which) -> {
                    loadingOverlay.show("Updating user status...");
                    adminDataSource.updateUserStatus(user.getUid(), newStatus, currentAdminUid, new UserAdminDataSource.ActionCallback() {
                        @Override
                        public void onSuccess() {
                            if (isFinishing() || isDestroyed()) return;
                            loadingOverlay.hide();
                            ToastUtil.showSuccess(UserManagementActivity.this, "User status updated");
                        }

                        @Override
                        public void onError(String error) {
                            if (isFinishing() || isDestroyed()) return;
                            loadingOverlay.hide();
                            ToastUtil.showError(UserManagementActivity.this, error);
                            filterAndDisplayUsers();
                        }
                    });
                })
                .setNegativeButton("Cancel", (dialog, which) -> filterAndDisplayUsers())
                .setOnCancelListener(dialog -> filterAndDisplayUsers())
                .show();
    }
}
