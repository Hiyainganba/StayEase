package com.hiyai.stayease.ui.common;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.hiyai.stayease.R;

public class EmptyStateView extends LinearLayout {
    private ImageView ivEmptyIcon;
    private TextView tvEmptyTitle;
    private TextView tvEmptyMessage;
    private MaterialButton btnEmptyAction;

    public EmptyStateView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public EmptyStateView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public EmptyStateView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        setOrientation(LinearLayout.VERTICAL);
        setGravity(android.view.Gravity.CENTER);
        LayoutInflater.from(context).inflate(R.layout.layout_empty_state, this, true);

        ivEmptyIcon = findViewById(R.id.ivEmptyIcon);
        tvEmptyTitle = findViewById(R.id.tvEmptyTitle);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        btnEmptyAction = findViewById(R.id.btnEmptyAction);
    }

    public void setTitle(CharSequence title) {
        tvEmptyTitle.setText(title);
    }

    public void setMessage(CharSequence message) {
        tvEmptyMessage.setText(message);
    }

    public void setIcon(int resId) {
        ivEmptyIcon.setImageResource(resId);
    }

    public void setAction(CharSequence buttonText, OnClickListener listener) {
        if (buttonText != null && listener != null) {
            btnEmptyAction.setText(buttonText);
            btnEmptyAction.setOnClickListener(listener);
            btnEmptyAction.setVisibility(View.VISIBLE);
        } else {
            btnEmptyAction.setVisibility(View.GONE);
        }
    }
}
