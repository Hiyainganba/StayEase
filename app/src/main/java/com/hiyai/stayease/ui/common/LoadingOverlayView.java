package com.hiyai.stayease.ui.common;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.hiyai.stayease.R;

public class LoadingOverlayView extends FrameLayout {
    private TextView tvLoadingLabel;

    public LoadingOverlayView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public LoadingOverlayView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public LoadingOverlayView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        LayoutInflater.from(context).inflate(R.layout.layout_loading_overlay, this, true);
        tvLoadingLabel = findViewById(R.id.tvLoadingLabel);
        setVisibility(View.GONE);
    }

    public void show() {
        setVisibility(View.VISIBLE);
    }

    public void show(CharSequence message) {
        if (message != null) {
            tvLoadingLabel.setText(message);
        }
        setVisibility(View.VISIBLE);
    }

    public void hide() {
        setVisibility(View.GONE);
    }

    public boolean isShown() {
        return getVisibility() == View.VISIBLE;
    }
}
