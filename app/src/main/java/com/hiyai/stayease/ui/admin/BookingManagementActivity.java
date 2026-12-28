package com.hiyai.stayease.ui.admin;

import android.os.Bundle;
import android.view.View;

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
import com.hiyai.stayease.data.BookingDataSource;
import com.hiyai.stayease.model.Booking;
import com.hiyai.stayease.model.UserModel;
import com.hiyai.stayease.model.UserRole;
import com.hiyai.stayease.ui.common.BookingAdapter;
import com.hiyai.stayease.ui.common.DebouncedSearchView;
import com.hiyai.stayease.ui.common.EmptyStateView;
import com.hiyai.stayease.ui.common.ToastUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BookingManagementActivity extends AppCompatActivity {
    private BookingDataSource bookingDataSource;
    private ListenerRegistration bookingsListener;
    private UserModel currentUser;

    private BookingAdapter bookingAdapter;
    private List<Booking> allBookings = new ArrayList<>();
    private String currentQuery = "";
    private String selectedStatusFilter = null;

    private RecyclerView recyclerViewBookings;
    private EmptyStateView emptyStateView;
    private DebouncedSearchView searchView;
    private ChipGroup chipGroupStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AuthRepository authRepository = new AuthRepository(this);
        currentUser = authRepository.getCurrentUser();
        if (currentUser == null || (currentUser.getRole() != UserRole.ADMIN && currentUser.getRole() != UserRole.STAFF)) {
            RoleGuard.routeForUser(this, currentUser);
            finish();
            return;
        }

        setContentView(R.layout.activity_booking_management);
        bookingDataSource = new BookingDataSource();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerViewBookings = findViewById(R.id.recyclerViewBookings);
        emptyStateView = findViewById(R.id.emptyStateView);
        searchView = findViewById(R.id.searchView);
        chipGroupStatus = findViewById(R.id.chipGroupStatus);

        recyclerViewBookings.setLayoutManager(new LinearLayoutManager(this));
        bookingAdapter = new BookingAdapter(this::showStatusChangeDialog);
        recyclerViewBookings.setAdapter(bookingAdapter);

        searchView.setOnSearchQueryListener(query -> {
            currentQuery = query != null ? query.toLowerCase(Locale.US) : "";
            filterBookings();
        });

        chipGroupStatus.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipAll) selectedStatusFilter = null;
            else if (checkedId == R.id.chipPending) selectedStatusFilter = Booking.STATUS_PENDING;
            else if (checkedId == R.id.chipApproved) selectedStatusFilter = Booking.STATUS_APPROVED;
            else if (checkedId == R.id.chipCheckedIn) selectedStatusFilter = Booking.STATUS_CHECKED_IN;
            filterBookings();
        });

        emptyStateView.setTitle("No Bookings");
        emptyStateView.setMessage("No bookings match the current filter.");
    }

    @Override
    protected void onStart() {
        super.onStart();
        bookingsListener = bookingDataSource.listenAllBookings(new BookingDataSource.BookingsCallback() {
            @Override
            public void onBookingsLoaded(List<Booking> bookings) {
                if (isFinishing() || isDestroyed()) return;
                allBookings = bookings != null ? bookings : new ArrayList<>();
                filterBookings();
            }

            @Override
            public void onError(String error) {
                if (isFinishing() || isDestroyed()) return;
                ToastUtil.showError(BookingManagementActivity.this, error);
            }
        });
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (bookingsListener != null) {
            bookingsListener.remove();
            bookingsListener = null;
        }
    }

    private void filterBookings() {
        if (isFinishing() || isDestroyed()) return;
        List<Booking> filtered = new ArrayList<>();
        for (Booking b : allBookings) {
            if (selectedStatusFilter != null && !selectedStatusFilter.equals(b.getStatus())) {
                continue;
            }
            if (!currentQuery.isEmpty()) {
                String name = b.getGuestName() != null ? b.getGuestName().toLowerCase(Locale.US) : "";
                String email = b.getGuestEmail() != null ? b.getGuestEmail().toLowerCase(Locale.US) : "";
                String room = b.getRoomNumber() != null ? b.getRoomNumber().toLowerCase(Locale.US) : "";
                if (!name.contains(currentQuery) && !email.contains(currentQuery) && !room.contains(currentQuery)) {
                    continue;
                }
            }
            filtered.add(b);
        }
        bookingAdapter.setBookings(filtered);
        
        if (filtered.isEmpty()) {
            recyclerViewBookings.setVisibility(View.GONE);
            emptyStateView.setVisibility(View.VISIBLE);
        } else {
            recyclerViewBookings.setVisibility(View.VISIBLE);
            emptyStateView.setVisibility(View.GONE);
        }
    }

    private void showStatusChangeDialog(Booking booking) {
        List<String> optionsList = new ArrayList<>();
        optionsList.add(Booking.STATUS_APPROVED);
        optionsList.add(Booking.STATUS_CHECKED_IN);
        optionsList.add(Booking.STATUS_CHECKED_OUT);
        optionsList.add(Booking.STATUS_CANCELLED);
        if (currentUser.getRole() == UserRole.ADMIN) {
            optionsList.add(Booking.STATUS_ARCHIVED);
        }

        String[] options = optionsList.toArray(new String[0]);
        String[] displayOptions = new String[options.length];
        for (int i = 0; i < options.length; i++) {
            displayOptions[i] = options[i].replace("_", " ").toUpperCase(Locale.US);
        }

        new AlertDialog.Builder(this)
            .setTitle("Update Booking Status")
            .setItems(displayOptions, (dialog, which) -> {
                String newStatus = options[which];
                if (newStatus.equals(booking.getStatus())) return;
                
                bookingDataSource.updateBookingStatus(booking.getBookingId(), booking.getRoomId(), newStatus, new BookingDataSource.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        if (isFinishing() || isDestroyed()) return;
                        ToastUtil.showSuccess(BookingManagementActivity.this, "Status updated to " + displayOptions[which]);
                    }

                    @Override
                    public void onError(String error) {
                        if (isFinishing() || isDestroyed()) return;
                        ToastUtil.showError(BookingManagementActivity.this, error);
                    }
                });
            })
            .setNegativeButton("Close", null)
            .show();
    }
}
