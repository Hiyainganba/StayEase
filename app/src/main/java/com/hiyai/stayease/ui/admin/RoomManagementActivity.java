package com.hiyai.stayease.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.ListenerRegistration;
import com.hiyai.stayease.R;
import com.hiyai.stayease.core.RoleGuard;
import com.hiyai.stayease.data.AuthRepository;
import com.hiyai.stayease.data.RoomDataSource;
import com.hiyai.stayease.model.Room;
import com.hiyai.stayease.model.UserModel;
import com.hiyai.stayease.model.UserRole;
import com.hiyai.stayease.ui.common.DebouncedSearchView;
import com.hiyai.stayease.ui.common.EmptyStateView;
import com.hiyai.stayease.ui.common.RoomAdapter;
import com.hiyai.stayease.ui.common.ToastUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RoomManagementActivity extends AppCompatActivity {
    private RoomDataSource roomDataSource;
    private ListenerRegistration roomsListener;
    private RoomAdapter roomAdapter;
    private List<Room> allRooms = new ArrayList<>();
    private String currentQuery = "";

    private RecyclerView recyclerViewRooms;
    private EmptyStateView emptyStateView;
    private DebouncedSearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AuthRepository authRepository = new AuthRepository(this);
        UserModel currentUser = authRepository.getCurrentUser();
        if (currentUser == null || (currentUser.getRole() != UserRole.ADMIN && currentUser.getRole() != UserRole.STAFF)) {
            RoleGuard.routeForUser(this, currentUser);
            finish();
            return;
        }

        setContentView(R.layout.activity_room_management);
        roomDataSource = new RoomDataSource();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerViewRooms = findViewById(R.id.recyclerViewRooms);
        emptyStateView = findViewById(R.id.emptyStateView);
        searchView = findViewById(R.id.searchView);
        FloatingActionButton fabAddRoom = findViewById(R.id.fabAddRoom);

        if (currentUser.getRole() == UserRole.STAFF) {
            fabAddRoom.setVisibility(View.GONE);
        }

        recyclerViewRooms.setLayoutManager(new LinearLayoutManager(this));
        roomAdapter = new RoomAdapter(room -> {
            Intent intent = new Intent(this, AddEditRoomActivity.class);
            intent.putExtra("roomId", room.getRoomId());
            startActivity(intent);
        });
        recyclerViewRooms.setAdapter(roomAdapter);

        searchView.setOnSearchQueryListener(query -> {
            currentQuery = query != null ? query.toLowerCase(Locale.US) : "";
            filterRooms();
        });

        fabAddRoom.setOnClickListener(v -> startActivity(new Intent(this, AddEditRoomActivity.class)));
        
        emptyStateView.setTitle("No Rooms");
        emptyStateView.setMessage("No rooms match the current filter.");
    }

    @Override
    protected void onStart() {
        super.onStart();
        roomsListener = roomDataSource.listenToRooms(true, new RoomDataSource.RoomsCallback() {
            @Override
            public void onRoomsLoaded(List<Room> rooms) {
                if (isFinishing() || isDestroyed()) return;
                allRooms = rooms != null ? rooms : new ArrayList<>();
                filterRooms();
            }

            @Override
            public void onError(String error) {
                if (isFinishing() || isDestroyed()) return;
                ToastUtil.showError(RoomManagementActivity.this, error);
            }
        });
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (roomsListener != null) {
            roomsListener.remove();
            roomsListener = null;
        }
    }

    private void filterRooms() {
        if (isFinishing() || isDestroyed()) return;
        List<Room> filtered = new ArrayList<>();
        for (Room r : allRooms) {
            if (!currentQuery.isEmpty()) {
                String title = r.getTitle() != null ? r.getTitle().toLowerCase(Locale.US) : "";
                String type = r.getRoomType() != null ? r.getRoomType().toLowerCase(Locale.US) : "";
                String num = r.getRoomNumber() != null ? r.getRoomNumber().toLowerCase(Locale.US) : "";
                if (!title.contains(currentQuery) && !type.contains(currentQuery) && !num.contains(currentQuery)) {
                    continue;
                }
            }
            filtered.add(r);
        }
        roomAdapter.setRooms(filtered);
        
        if (filtered.isEmpty()) {
            recyclerViewRooms.setVisibility(View.GONE);
            emptyStateView.setVisibility(View.VISIBLE);
        } else {
            recyclerViewRooms.setVisibility(View.VISIBLE);
            emptyStateView.setVisibility(View.GONE);
        }
    }
}
