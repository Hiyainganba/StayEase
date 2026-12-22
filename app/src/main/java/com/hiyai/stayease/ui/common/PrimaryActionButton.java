package com.hiyai.stayease.ui.common;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.hiyai.stayease.R;

public class PrimaryActionButton extends MaterialButton {
    private CharSequence originalText;
    private boolean isLoading = false;

    public PrimaryActionButton(@NonNull Context context) {
        super(context);
        init();
    }

    public PrimaryActionButton(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PrimaryActionButton(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setBackgroundColor(getResources().getColor(R.color.teal_primary, getContext().getTheme()));
        setTextColor(getResources().getColor(R.color.white, getContext().getTheme()));
        setCornerRadius(getResources().getDimensionPixelSize(R.dimen.card_corner_radius));
        setElevation(0f);
        setInsetTop(0);
        setInsetBottom(0);
    }

    public void setLoading(boolean loading) {
        if (this.isLoading == loading) return;
        this.isLoading = loading;
        setEnabled(!loading);
        if (loading) {
            originalText = getText();
            setText("Loading...");
            setIcon(null);
            setIconResource(0);
            setAlpha(0.7f);
        } else {
            if (originalText != null) {
                setText(originalText);
            }
            setAlpha(1.0f);
        }
    }

    public boolean isLoading() {
        return isLoading;
    }
}
