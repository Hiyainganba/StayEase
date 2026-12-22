package com.hiyai.stayease.ui.common;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.hiyai.stayease.R;
import com.hiyai.stayease.model.UserModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {
    private final List<UserModel> users = new ArrayList<>();
    private OnUserActionListener actionListener;
    private boolean showSwitch = false;

    public interface OnUserActionListener {
        void onUserClick(UserModel user);
        void onStatusSwitchChanged(UserModel user, boolean isActive);
    }

    public void setOnUserActionListener(OnUserActionListener listener) {
        this.actionListener = listener;
    }

    public void setShowSwitch(boolean showSwitch) {
        this.showSwitch = showSwitch;
        notifyDataSetChanged();
    }

    public void setUsers(List<UserModel> newUsers) {
        users.clear();
        if (newUsers != null) {
            users.addAll(newUsers);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user_row, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        UserModel user = users.get(position);
        holder.bind(user, showSwitch, actionListener);
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvAvatarInitials;
        private final TextView tvFullName;
        private final TextView tvEmail;
        private final RoleBadgeView roleBadgeView;
        private final StatusChipView statusChipView;
        private final SwitchMaterial switchStatus;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAvatarInitials = itemView.findViewById(R.id.tvAvatarInitials);
            tvFullName = itemView.findViewById(R.id.tvFullName);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            roleBadgeView = itemView.findViewById(R.id.roleBadgeView);
            statusChipView = itemView.findViewById(R.id.statusChipView);
            switchStatus = itemView.findViewById(R.id.switchStatus);
        }

        public void bind(UserModel user, boolean showSwitch, OnUserActionListener listener) {
            tvFullName.setText(user.getFullName() != null ? user.getFullName() : "Unknown");
            tvEmail.setText(user.getEmail() != null ? user.getEmail() : "");
            roleBadgeView.setRole(user.getRole());
            statusChipView.setStatus(user.getStatus());

            String initials = "U";
            if (user.getFullName() != null && !user.getFullName().isEmpty()) {
                String[] parts = user.getFullName().trim().split("\\s+");
                if (parts.length >= 2) {
                    initials = (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase(Locale.US);
                } else if (parts.length == 1 && !parts[0].isEmpty()) {
                    initials = parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.US);
                }
            }
            tvAvatarInitials.setText(initials);

            if (showSwitch) {
                switchStatus.setVisibility(View.VISIBLE);
                switchStatus.setOnCheckedChangeListener(null);
                switchStatus.setChecked(user.isActive());
                switchStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (listener != null) {
                        listener.onStatusSwitchChanged(user, isChecked);
                    }
                });
            } else {
                switchStatus.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onUserClick(user);
                }
            });
        }
    }
}
