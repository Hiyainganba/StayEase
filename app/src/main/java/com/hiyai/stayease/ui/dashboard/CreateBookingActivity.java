package com.hiyai.stayease.ui.dashboard;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.TextView;
import com.hiyai.stayease.ui.common.ToastUtil;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.hiyai.stayease.R;
import com.hiyai.stayease.core.RoleGuard;
import com.hiyai.stayease.data.AuthRepository;
import com.hiyai.stayease.data.BookingDataSource;
import com.hiyai.stayease.data.RoomDataSource;
import com.hiyai.stayease.model.Booking;
import com.hiyai.stayease.model.Room;
import com.hiyai.stayease.model.UserModel;
import com.hiyai.stayease.model.UserRole;
import com.hiyai.stayease.ui.common.LabeledInputView;
import com.hiyai.stayease.ui.common.PrimaryActionButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class CreateBookingActivity extends AppCompatActivity {
    private RoomDataSource roomDataSource;
    private BookingDataSource bookingDataSource;
    private UserModel currentUser;
    private Room currentRoom;

    private TextView tvRoomSummary;
    private TextView tvPriceSummary;
    private LabeledInputView inputCheckIn;
    private LabeledInputView inputCheckOut;
    private LabeledInputView inputGuestsCount;
    private CheckBox cbSimulatePayment;
    private PrimaryActionButton btnConfirmBooking;

    private Calendar checkInCal;
    private Calendar checkOutCal;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AuthRepository authRepository = new AuthRepository(this);
        currentUser = authRepository.getCurrentUser();
        if (!RoleGuard.enforceRole(this, currentUser, UserRole.GUEST)) {
            return;
        }

        setContentView(R.layout.activity_create_booking);

        String roomId = getIntent().getStringExtra("roomId");
        if (roomId == null) {
            ToastUtil.showError(this, "Room ID is missing.");
            finish();
            return;
        }

        roomDataSource = new RoomDataSource();
        bookingDataSource = new BookingDataSource();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvRoomSummary = findViewById(R.id.tvRoomSummary);
        tvPriceSummary = findViewById(R.id.tvPriceSummary);
        inputCheckIn = findViewById(R.id.inputCheckIn);
        inputCheckOut = findViewById(R.id.inputCheckOut);
        inputGuestsCount = findViewById(R.id.inputGuestsCount);
        cbSimulatePayment = findViewById(R.id.cbSimulatePayment);
        btnConfirmBooking = findViewById(R.id.btnConfirmBooking);

        inputCheckIn.getEditText().setOnClickListener(v -> openDatePicker(true));
        inputCheckOut.getEditText().setOnClickListener(v -> openDatePicker(false));

        btnConfirmBooking.setOnClickListener(v -> attemptBooking());

        loadRoom(roomId);
    }

    private void openDatePicker(boolean isCheckIn) {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            Calendar selected = Calendar.getInstance();
            selected.set(year, month, dayOfMonth, 0, 0, 0);
            selected.set(Calendar.MILLISECOND, 0);
            
            if (isCheckIn) {
                checkInCal = selected;
                inputCheckIn.setText(dateFormat.format(checkInCal.getTime()));
            } else {
                checkOutCal = selected;
                inputCheckOut.setText(dateFormat.format(checkOutCal.getTime()));
            }
            calculateTotal();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void calculateTotal() {
        if (checkInCal == null || checkOutCal == null || currentRoom == null) {
            tvPriceSummary.setText("Total: $0.00");
            return;
        }
        long diff = checkOutCal.getTimeInMillis() - checkInCal.getTimeInMillis();
        int nights = (int) (diff / (1000 * 60 * 60 * 24));
        if (nights <= 0) {
            tvPriceSummary.setText("Total: $0.00");
            return;
        }
        double total = nights * currentRoom.getPricePerNight();
        tvPriceSummary.setText(String.format(Locale.US, "Total: $%.2f", total));
    }

    private void loadRoom(String roomId) {
        btnConfirmBooking.setLoading(true);
        roomDataSource.getRoom(roomId, new RoomDataSource.RoomCallback() {
            @Override
            public void onRoomLoaded(Room room) {
                if (isFinishing() || isDestroyed()) return;
                currentRoom = room;
                btnConfirmBooking.setLoading(false);
                tvRoomSummary.setText("Room " + room.getRoomNumber() + " • " + room.getRoomType() + "\n" 
                        + String.format(Locale.US, "$%.0f/night (Max %d guests)", room.getPricePerNight(), room.getCapacity()));
            }

            @Override
            public void onError(String error) {
                if (isFinishing() || isDestroyed()) return;
                btnConfirmBooking.setLoading(false);
                ToastUtil.showError(CreateBookingActivity.this, error);
                finish();
            }
        });
    }

    private void attemptBooking() {
        if (currentRoom == null) return;

        if (checkInCal == null || checkOutCal == null) {
            ToastUtil.showError(this, "Please select check-in and check-out dates.");
            return;
        }

        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        if (checkInCal.before(today)) {
            ToastUtil.showError(this, "Check-in date cannot be in the past.");
            return;
        }

        long diff = checkOutCal.getTimeInMillis() - checkInCal.getTimeInMillis();
        int nights = (int) (diff / (1000 * 60 * 60 * 24));

        if (nights <= 0) {
            ToastUtil.showError(this, "Check-out date must be after check-in date.");
            return;
        }

        String guestsStr = inputGuestsCount.getText();
        if (guestsStr.isEmpty()) {
            inputGuestsCount.setError("Required");
            return;
        }
        int guestsCount = Integer.parseInt(guestsStr);
        if (guestsCount <= 0 || guestsCount > currentRoom.getCapacity()) {
            inputGuestsCount.setError("Must be between 1 and " + currentRoom.getCapacity());
            return;
        }

        if (!cbSimulatePayment.isChecked()) {
            ToastUtil.showError(this, "Please check the simulate payment box.");
            return;
        }

        double totalAmount = nights * currentRoom.getPricePerNight();

        btnConfirmBooking.setLoading(true);

        long inTime = checkInCal.getTimeInMillis();
        long outTime = checkOutCal.getTimeInMillis();

        bookingDataSource.checkAvailability(currentRoom.getRoomId(), inTime, outTime, new BookingDataSource.ActionCallback() {
            @Override
            public void onSuccess() {
                if (isFinishing() || isDestroyed()) return;
                
                Booking booking = new Booking();
                booking.setRoomId(currentRoom.getRoomId());
                booking.setRoomNumber(currentRoom.getRoomNumber());
                booking.setRoomType(currentRoom.getRoomType());
                booking.setGuestUid(currentUser.getUid());
                booking.setGuestName(currentUser.getFullName());
                booking.setGuestEmail(currentUser.getEmail());
                booking.setGuestPhone(currentUser.getPhone());
                booking.setCheckInDate(inTime);
                booking.setCheckOutDate(outTime);
                booking.setNights(nights);
                booking.setGuestsCount(guestsCount);
                booking.setTotalAmount(totalAmount);
                booking.setPaymentMethod("simulated_card");
                booking.setPaymentStatus("simulated_paid");
                booking.setStatus(Booking.STATUS_PENDING);
                
                bookingDataSource.saveBooking(booking, new BookingDataSource.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        if (isFinishing() || isDestroyed()) return;
                        btnConfirmBooking.setLoading(false);
                        ToastUtil.showSuccess(CreateBookingActivity.this, "Booking confirmed!");
                        finish();
                    }

                    @Override
                    public void onError(String error) {
                        if (isFinishing() || isDestroyed()) return;
                        btnConfirmBooking.setLoading(false);
                        ToastUtil.showError(CreateBookingActivity.this, error);
                    }
                });
            }

            @Override
            public void onError(String error) {
                if (isFinishing() || isDestroyed()) return;
                btnConfirmBooking.setLoading(false);
                ToastUtil.showError(CreateBookingActivity.this, error);
            }
        });
    }
}
