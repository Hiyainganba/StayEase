package com.hiyai.stayease.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hiyai.stayease.data.BookingDataSource;
import com.hiyai.stayease.data.RoomDataSource;
import com.hiyai.stayease.model.Booking;
import com.hiyai.stayease.model.Room;
import com.hiyai.stayease.ui.common.BookingAdapter;
import com.hiyai.stayease.ui.common.RoomAdapter;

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
    private RoomDataSource roomDataSource;
    private BookingDataSource bookingDataSource;
    private ListenerRegistration userProfileListener;
    private ListenerRegistration roomsListener;
    private ListenerRegistration bookingsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        authRepository = new AuthRepository(this);
        firestoreDataSource = new UserFirestoreDataSource();
        roomDataSource = new RoomDataSource();
        bookingDataSource = new BookingDataSource();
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
        View view = getLayoutInflater().inflate(R.layout.tab_guest_rooms, contentContainer, false);
        
        RecyclerView recycler = view.findViewById(R.id.recyclerViewRooms);
        EmptyStateView emptyState = view.findViewById(R.id.emptyStateView);
        
        recycler.setLayoutManager(new LinearLayoutManager(this));
        RoomAdapter adapter = new RoomAdapter(room -> {
            String[] options = {Room.STATUS_AVAILABLE, Room.STATUS_OCCUPIED, Room.STATUS_MAINTENANCE};
            String[] displayOptions = {"Available", "Occupied", "Maintenance"};
            new AlertDialog.Builder(this)
                .setTitle("Update Room Status")
                .setItems(displayOptions, (dialog, which) -> {
                    String newStatus = options[which];
                    if (!newStatus.equals(room.getStatus())) {
                        roomDataSource.updateRoomStatus(room.getRoomId(), newStatus, new RoomDataSource.ActionCallback() {
                            @Override
                            public void onSuccess() {
                                if (isFinishing() || isDestroyed()) return;
                                com.hiyai.stayease.ui.common.ToastUtil.showSuccess(StaffDashboardActivity.this, "Status updated");
                            }
                            @Override
                            public void onError(String error) {
                                if (isFinishing() || isDestroyed()) return;
                                com.hiyai.stayease.ui.common.ToastUtil.showError(StaffDashboardActivity.this, error);
                            }
                        });
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
        });
        recycler.setAdapter(adapter);

        if (roomsListener != null) {
            roomsListener.remove();
        }
        roomsListener = roomDataSource.listenToRooms(false, new RoomDataSource.RoomsCallback() {
            @Override
            public void onRoomsLoaded(java.util.List<Room> rooms) {
                if (isFinishing() || isDestroyed()) return;
                adapter.setRooms(rooms);
                if (rooms.isEmpty()) {
                    recycler.setVisibility(View.GONE);
                    emptyState.setVisibility(View.VISIBLE);
                    emptyState.setTitle("No Rooms");
                    emptyState.setMessage("No active rooms found.");
                } else {
                    recycler.setVisibility(View.VISIBLE);
                    emptyState.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(String error) {
                if (isFinishing() || isDestroyed()) return;
                com.hiyai.stayease.ui.common.ToastUtil.showError(StaffDashboardActivity.this, error);
            }
        });
        contentContainer.addView(view);
    }

    private void showRequestsTab() {
        contentContainer.removeAllViews();
        View view = getLayoutInflater().inflate(R.layout.tab_guest_bookings, contentContainer, false);
        
        RecyclerView recycler = view.findViewById(R.id.recyclerViewBookings);
        EmptyStateView emptyState = view.findViewById(R.id.emptyStateView);
        
        recycler.setLayoutManager(new LinearLayoutManager(this));
        BookingAdapter adapter = new BookingAdapter(booking -> {
            String[] options = {Booking.STATUS_APPROVED, Booking.STATUS_CHECKED_IN, Booking.STATUS_CHECKED_OUT, Booking.STATUS_CANCELLED};
            String[] displayOptions = {"Approve", "Check In", "Check Out", "Cancel"};
            new AlertDialog.Builder(this)
                .setTitle("Update Booking Status")
                .setItems(displayOptions, (dialog, which) -> {
                    String newStatus = options[which];
                    if (!newStatus.equals(booking.getStatus())) {
                        bookingDataSource.updateBookingStatus(booking.getBookingId(), booking.getRoomId(), newStatus, new BookingDataSource.ActionCallback() {
                            @Override
                            public void onSuccess() {
                                if (isFinishing() || isDestroyed()) return;
                                com.hiyai.stayease.ui.common.ToastUtil.showSuccess(StaffDashboardActivity.this, "Booking updated");
                            }
                            @Override
                            public void onError(String error) {
                                if (isFinishing() || isDestroyed()) return;
                                com.hiyai.stayease.ui.common.ToastUtil.showError(StaffDashboardActivity.this, error);
                            }
                        });
                    }
                })
                .setNegativeButton("Close", null)
                .show();
        });
        recycler.setAdapter(adapter);

        if (bookingsListener != null) {
            bookingsListener.remove();
        }
        bookingsListener = bookingDataSource.listenAllBookings(new BookingDataSource.BookingsCallback() {
            @Override
            public void onBookingsLoaded(java.util.List<Booking> bookings) {
                if (isFinishing() || isDestroyed()) return;
                java.util.List<Booking> activeBookings = new java.util.ArrayList<>();
                for (Booking b : bookings) {
                    if (Booking.STATUS_PENDING.equals(b.getStatus()) || Booking.STATUS_APPROVED.equals(b.getStatus()) || Booking.STATUS_CHECKED_IN.equals(b.getStatus())) {
                        activeBookings.add(b);
                    }
                }
                adapter.setBookings(activeBookings);
                if (activeBookings.isEmpty()) {
                    recycler.setVisibility(View.GONE);
                    emptyState.setVisibility(View.VISIBLE);
                    emptyState.setTitle("No Active Requests");
                    emptyState.setMessage("There are no pending or active bookings to process.");
                } else {
                    recycler.setVisibility(View.VISIBLE);
                    emptyState.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(String error) {
                if (isFinishing() || isDestroyed()) return;
                com.hiyai.stayease.ui.common.ToastUtil.showError(StaffDashboardActivity.this, error);
            }
        });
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
        if (roomsListener != null) {
            roomsListener.remove();
            roomsListener = null;
        }
        if (bookingsListener != null) {
            bookingsListener.remove();
            bookingsListener = null;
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
