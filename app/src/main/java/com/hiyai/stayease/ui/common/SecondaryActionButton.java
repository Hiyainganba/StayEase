package com.hiyai.stayease.ui.common;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.hiyai.stayease.R;

public class SecondaryActionButton extends MaterialButton {

    public SecondaryActionButton(@NonNull Context context) {
        super(context, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        init();
    }

    public SecondaryActionButton(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        init();
    }

    public SecondaryActionButton(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setStrokeColorResource(android.R.color.darker_gray);
        setStrokeWidthResource(R.dimen.stroke_width);
        setTextColor(getResources().getColor(R.color.teal_primary, getContext().getTheme()));
        setCornerRadius(getResources().getDimensionPixelSize(R.dimen.card_corner_radius));
        setElevation(0f);
    }
}
