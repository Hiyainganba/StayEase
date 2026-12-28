package com.hiyai.stayease.ui.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import com.hiyai.stayease.ui.common.ToastUtil;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.hiyai.stayease.R;
import com.hiyai.stayease.core.RoleGuard;
import com.hiyai.stayease.data.AuthRepository;
import com.hiyai.stayease.data.RoomDataSource;
import com.hiyai.stayease.model.Room;
import com.hiyai.stayease.model.UserModel;
import com.hiyai.stayease.model.UserRole;
import com.hiyai.stayease.ui.common.PrimaryActionButton;

import java.util.Locale;

public class RoomDetailActivity extends AppCompatActivity {
    private RoomDataSource roomDataSource;
    private PrimaryActionButton btnBookNow;
    
    private TextView tvRoomTitle;
    private TextView tvPrice;
    private TextView tvRoomType;
    private TextView tvDescription;
    private TextView tvAmenities;

    private Room currentRoom;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        AuthRepository authRepository = new AuthRepository(this);
        UserModel currentUser = authRepository.getCurrentUser();
        if (!RoleGuard.enforceRole(this, currentUser, UserRole.GUEST)) {
            return;
        }

        setContentView(R.layout.activity_room_detail);
        
        String roomId = getIntent().getStringExtra("roomId");
        if (roomId == null) {
            ToastUtil.showError(this, "Room ID is missing.");
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvRoomTitle = findViewById(R.id.tvRoomTitle);
        tvPrice = findViewById(R.id.tvPrice);
        tvRoomType = findViewById(R.id.tvRoomType);
        tvDescription = findViewById(R.id.tvDescription);
        tvAmenities = findViewById(R.id.tvAmenities);
        btnBookNow = findViewById(R.id.btnBookNow);

        btnBookNow.setOnClickListener(v -> {
            if (currentRoom == null) return;
            Intent intent = new Intent(this, CreateBookingActivity.class);
            intent.putExtra("roomId", currentRoom.getRoomId());
            startActivity(intent);
        });

        roomDataSource = new RoomDataSource();
        loadRoom(roomId);
    }

    private void loadRoom(String roomId) {
        btnBookNow.setLoading(true);
        roomDataSource.getRoom(roomId, new RoomDataSource.RoomCallback() {
            @Override
            public void onRoomLoaded(Room room) {
                if (isFinishing() || isDestroyed()) return;
                currentRoom = room;
                btnBookNow.setLoading(false);
                
                tvRoomTitle.setText(room.getTitle());
                tvPrice.setText(String.format(Locale.US, "$%.0f/night", room.getPricePerNight()));
                tvRoomType.setText("Room " + room.getRoomNumber() + " • " + room.getRoomType());
                tvDescription.setText(room.getDescription());
                
                if (room.getAmenities() != null && !room.getAmenities().isEmpty()) {
                    StringBuilder sb = new StringBuilder();
                    for (String amenity : room.getAmenities()) {
                        sb.append("- ").append(amenity.trim()).append("\n");
                    }
                    tvAmenities.setText(sb.toString().trim());
                } else {
                    tvAmenities.setText("No amenities listed.");
                }

                if (!Room.STATUS_AVAILABLE.equals(room.getStatus())) {
                    btnBookNow.setEnabled(false);
                    btnBookNow.setText("Not Available");
                }
            }

            @Override
            public void onError(String error) {
                if (isFinishing() || isDestroyed()) return;
                btnBookNow.setLoading(false);
                ToastUtil.showError(RoomDetailActivity.this, error);
                finish();
            }
        });
    }
}
