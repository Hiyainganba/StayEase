package com.hiyai.stayease.ui.admin;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.hiyai.stayease.R;
import com.hiyai.stayease.core.RoleGuard;
import com.hiyai.stayease.data.AuthRepository;
import com.hiyai.stayease.data.RoomDataSource;
import com.hiyai.stayease.model.Room;
import com.hiyai.stayease.model.UserModel;
import com.hiyai.stayease.model.UserRole;
import com.hiyai.stayease.ui.common.LabeledInputView;
import com.hiyai.stayease.ui.common.PrimaryActionButton;
import com.hiyai.stayease.ui.common.ToastUtil;

import java.util.Arrays;
import java.util.List;

public class AddEditRoomActivity extends AppCompatActivity {
    private RoomDataSource roomDataSource;
    private Room currentRoom;
    private UserModel currentUser;

    private LabeledInputView inputRoomNumber;
    private LabeledInputView inputRoomType;
    private LabeledInputView inputTitle;
    private LabeledInputView inputPrice;
    private LabeledInputView inputCapacity;
    private LabeledInputView inputDescription;
    private LabeledInputView inputAmenities;
    
    private PrimaryActionButton btnSave;
    private MaterialButton btnArchive;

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

        setContentView(R.layout.activity_add_edit_room);
        roomDataSource = new RoomDataSource();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        inputRoomNumber = findViewById(R.id.inputRoomNumber);
        inputRoomType = findViewById(R.id.inputRoomType);
        inputTitle = findViewById(R.id.inputTitle);
        inputPrice = findViewById(R.id.inputPrice);
        inputCapacity = findViewById(R.id.inputCapacity);
        inputDescription = findViewById(R.id.inputDescription);
        inputAmenities = findViewById(R.id.inputAmenities);
        btnSave = findViewById(R.id.btnSave);
        btnArchive = findViewById(R.id.btnArchive);

        String roomId = getIntent().getStringExtra("roomId");
        if (roomId != null) {
            toolbar.setTitle("Edit Room");
            loadRoom(roomId);
        } else {
            toolbar.setTitle("Add Room");
            currentRoom = new Room();
            if (currentUser.getRole() == UserRole.STAFF) {
                ToastUtil.showError(this, "Staff cannot create new rooms.");
                finish();
            }
        }

        btnSave.setOnClickListener(v -> saveRoom());
        
        if (currentUser.getRole() == UserRole.ADMIN && roomId != null) {
            btnArchive.setVisibility(View.VISIBLE);
            btnArchive.setOnClickListener(v -> archiveRoom());
        }
    }

    private void loadRoom(String roomId) {
        roomDataSource.getRoom(roomId, new RoomDataSource.RoomCallback() {
            @Override
            public void onRoomLoaded(Room room) {
                if (isFinishing() || isDestroyed()) return;
                currentRoom = room;
                inputRoomNumber.setText(room.getRoomNumber());
                inputRoomType.setText(room.getRoomType());
                inputTitle.setText(room.getTitle());
                inputPrice.setText(String.valueOf(room.getPricePerNight()));
                inputCapacity.setText(String.valueOf(room.getCapacity()));
                inputDescription.setText(room.getDescription());
                
                if (room.getAmenities() != null) {
                    inputAmenities.setText(String.join(", ", room.getAmenities()));
                }

                if (currentUser.getRole() == UserRole.STAFF) {
                    inputRoomNumber.getEditText().setEnabled(false);
                    inputRoomType.getEditText().setEnabled(false);
                    inputTitle.getEditText().setEnabled(false);
                    inputPrice.getEditText().setEnabled(false);
                    inputCapacity.getEditText().setEnabled(false);
                    inputDescription.getEditText().setEnabled(false);
                    inputAmenities.getEditText().setEnabled(false);
                    btnSave.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(String error) {
                if (isFinishing() || isDestroyed()) return;
                ToastUtil.showError(AddEditRoomActivity.this, error);
                finish();
            }
        });
    }

    private void saveRoom() {
        if (currentRoom == null) return;
        
        String roomNumber = inputRoomNumber.getText();
        String roomType = inputRoomType.getText();
        String title = inputTitle.getText();
        String priceStr = inputPrice.getText();
        String capStr = inputCapacity.getText();
        
        if (roomNumber.isEmpty() || roomType.isEmpty() || title.isEmpty() || priceStr.isEmpty() || capStr.isEmpty()) {
            ToastUtil.showError(this, "Please fill in all required fields.");
            return;
        }

        try {
            currentRoom.setPricePerNight(Double.parseDouble(priceStr));
            currentRoom.setCapacity(Integer.parseInt(capStr));
        } catch (NumberFormatException e) {
            ToastUtil.showError(this, "Invalid price or capacity.");
            return;
        }

        currentRoom.setRoomNumber(roomNumber);
        currentRoom.setRoomType(roomType);
        currentRoom.setTitle(title);
        currentRoom.setDescription(inputDescription.getText());
        
        String amStr = inputAmenities.getText();
        if (!amStr.isEmpty()) {
            List<String> amenities = Arrays.asList(amStr.split("\\s*,\\s*"));
            currentRoom.setAmenities(amenities);
        }

        if (currentRoom.getCreatedBy() == null) {
            currentRoom.setCreatedBy(currentUser.getUid());
        }

        btnSave.setLoading(true);
        roomDataSource.saveRoom(currentRoom, new RoomDataSource.ActionCallback() {
            @Override
            public void onSuccess() {
                if (isFinishing() || isDestroyed()) return;
                btnSave.setLoading(false);
                ToastUtil.showSuccess(AddEditRoomActivity.this, "Room saved successfully");
                finish();
            }

            @Override
            public void onError(String error) {
                if (isFinishing() || isDestroyed()) return;
                btnSave.setLoading(false);
                ToastUtil.showError(AddEditRoomActivity.this, error);
            }
        });
    }

    private void archiveRoom() {
        if (currentRoom == null || currentRoom.getRoomId() == null) return;
        new AlertDialog.Builder(this)
            .setTitle("Archive Room")
            .setMessage("Are you sure you want to archive this room? It will be hidden from guests.")
            .setPositiveButton("Archive", (dialog, which) -> {
                btnArchive.setEnabled(false);
                roomDataSource.updateRoomStatus(currentRoom.getRoomId(), Room.STATUS_ARCHIVED, new RoomDataSource.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        if (isFinishing() || isDestroyed()) return;
                        ToastUtil.showSuccess(AddEditRoomActivity.this, "Room archived.");
                        finish();
                    }
                    @Override
                    public void onError(String error) {
                        if (isFinishing() || isDestroyed()) return;
                        btnArchive.setEnabled(true);
                        ToastUtil.showError(AddEditRoomActivity.this, error);
                    }
                });
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
}
