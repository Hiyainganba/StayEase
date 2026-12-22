package com.hiyai.stayease.ui.common;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.chip.Chip;
import com.hiyai.stayease.R;
import com.hiyai.stayease.model.AccountStatus;

public class StatusChipView extends Chip {

    public StatusChipView(@NonNull Context context) {
        super(context);
        init();
    }

    public StatusChipView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public StatusChipView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setClickable(false);
        setCheckable(false);
    }

    public void setStatus(AccountStatus accountStatus) {
        AccountStatus status = accountStatus != null ? accountStatus : AccountStatus.ACTIVE;
        switch (status) {
            case ACTIVE:
                setText("Active");
                setChipBackgroundColorResource(R.color.teal_light);
                setTextColor(getResources().getColor(R.color.success_green, getContext().getTheme()));
                break;
            case DISABLED:
            default:
                setText("Disabled");
                setChipBackgroundColorResource(R.color.card_border);
                setTextColor(getResources().getColor(R.color.error_red, getContext().getTheme()));
                break;
        }
    }
}
