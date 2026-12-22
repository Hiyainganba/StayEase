package com.hiyai.stayease.ui.common;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.chip.Chip;
import com.hiyai.stayease.R;
import com.hiyai.stayease.model.UserRole;

public class RoleBadgeView extends Chip {

    public RoleBadgeView(@NonNull Context context) {
        super(context);
        init();
    }

    public RoleBadgeView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public RoleBadgeView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setClickable(false);
        setCheckable(false);
    }

    public void setRole(UserRole userRole) {
        UserRole role = userRole != null ? userRole : UserRole.GUEST;
        switch (role) {
            case ADMIN:
                setText("Admin");
                setChipBackgroundColorResource(R.color.teal_primary);
                setTextColor(getResources().getColor(R.color.white, getContext().getTheme()));
                break;
            case STAFF:
                setText("Staff");
                setChipBackgroundColorResource(R.color.teal_light);
                setTextColor(getResources().getColor(R.color.teal_primary_dark, getContext().getTheme()));
                break;
            case GUEST:
            default:
                setText("Guest");
                setChipBackgroundColorResource(R.color.card_border);
                setTextColor(getResources().getColor(R.color.text_primary, getContext().getTheme()));
                break;
        }
    }
}
