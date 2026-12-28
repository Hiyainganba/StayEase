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
import com.hiyai.stayease.model.Booking;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {
    private final List<Booking> bookings = new ArrayList<>();
    private final OnBookingClickListener listener;

    public interface OnBookingClickListener {
        void onBookingClick(Booking booking);
    }

    public BookingAdapter(OnBookingClickListener listener) {
        this.listener = listener;
    }

    public void setBookings(List<Booking> newBookings) {
        bookings.clear();
        if (newBookings != null) {
            bookings.addAll(newBookings);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        holder.bind(bookings.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvGuestName;
        private final TextView tvTotalAmount;
        private final TextView tvRoomInfo;
        private final TextView tvDates;
        private final Chip chipBookingStatus;
        private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvGuestName = itemView.findViewById(R.id.tvGuestName);
            tvTotalAmount = itemView.findViewById(R.id.tvTotalAmount);
            tvRoomInfo = itemView.findViewById(R.id.tvRoomInfo);
            tvDates = itemView.findViewById(R.id.tvDates);
            chipBookingStatus = itemView.findViewById(R.id.chipBookingStatus);
        }

        public void bind(Booking booking, OnBookingClickListener listener) {
            tvGuestName.setText(booking.getGuestName());
            tvTotalAmount.setText(String.format(Locale.US, "$%.2f", booking.getTotalAmount()));
            tvRoomInfo.setText("Room " + booking.getRoomNumber() + " • " + booking.getRoomType());
            
            String inDate = dateFormat.format(new Date(booking.getCheckInDate()));
            String outDate = dateFormat.format(new Date(booking.getCheckOutDate()));
            tvDates.setText(inDate + " - " + outDate);

            String status = booking.getStatus();
            chipBookingStatus.setText(status.replace("_", " ").toUpperCase(Locale.US));
            
            if (Booking.STATUS_APPROVED.equals(status) || Booking.STATUS_CHECKED_IN.equals(status)) {
                chipBookingStatus.setChipBackgroundColorResource(R.color.teal_light);
                chipBookingStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.success_green, itemView.getContext().getTheme()));
            } else if (Booking.STATUS_PENDING.equals(status)) {
                chipBookingStatus.setChipBackgroundColor(ColorStateList.valueOf(Color.parseColor("#FFF3CD")));
                chipBookingStatus.setTextColor(Color.parseColor("#856404"));
            } else if (Booking.STATUS_CANCELLED.equals(status)) {
                chipBookingStatus.setChipBackgroundColorResource(R.color.card_border);
                chipBookingStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.error_red, itemView.getContext().getTheme()));
            } else {
                chipBookingStatus.setChipBackgroundColorResource(R.color.card_border);
                chipBookingStatus.setTextColor(itemView.getContext().getResources().getColor(R.color.text_secondary, itemView.getContext().getTheme()));
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onBookingClick(booking);
            });
        }
    }
}
