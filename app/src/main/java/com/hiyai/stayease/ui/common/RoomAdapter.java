package com.hiyai.stayease.ui.common;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.hiyai.stayease.R;
import com.hiyai.stayease.model.Room;

import java.util.ArrayList;
import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {
    private final List<Room> rooms = new ArrayList<>();
    private final OnRoomClickListener listener;

    public interface OnRoomClickListener {
        void onRoomClick(Room room);
    }

    public RoomAdapter(OnRoomClickListener listener) {
        this.listener = listener;
    }

    public void setRooms(List<Room> newRooms) {
        rooms.clear();
        if (newRooms != null) {
            rooms.addAll(newRooms);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        holder.bind(rooms.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return rooms.size();
    }

    static class RoomViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvRoomTitle;
        private final TextView tvPrice;
        private final TextView tvRoomType;
        private final Chip chipStatus;
        private final Chip chipCapacity;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomTitle = itemView.findViewById(R.id.tvRoomTitle);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvRoomType = itemView.findViewById(R.id.tvRoomType);
            chipStatus = itemView.findViewById(R.id.chipStatus);
            chipCapacity = itemView.findViewById(R.id.chipCapacity);
        }

        public void bind(Room room, OnRoomClickListener listener) {
            tvRoomTitle.setText(room.getTitle());
            tvPrice.setText(String.format("$%.0f/night", room.getPricePerNight()));
            tvRoomType.setText("Room " + room.getRoomNumber() + " • " + room.getRoomType());
            
            String status = room.getStatus();
            chipStatus.setText(status.substring(0, 1).toUpperCase() + status.substring(1));
            if (Room.STATUS_AVAILABLE.equals(status)) {
                chipStatus.setChipBackgroundColorResource(R.color.teal_light);
                chipStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.teal_primary_dark, itemView.getContext().getTheme()));
            } else if (Room.STATUS_OCCUPIED.equals(status)) {
                chipStatus.setChipBackgroundColor(ColorStateList.valueOf(Color.parseColor("#FFF3CD")));
                chipStatus.setTextColor(Color.parseColor("#856404"));
            } else {
                chipStatus.setChipBackgroundColorResource(R.color.card_border);
                chipStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.text_secondary, itemView.getContext().getTheme()));
            }

            chipCapacity.setText(room.getCapacity() + " Guests");

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onRoomClick(room);
            });
        }
    }
}
