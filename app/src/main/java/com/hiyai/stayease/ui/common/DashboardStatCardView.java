package com.hiyai.stayease.ui.common;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.card.MaterialCardView;
import com.hiyai.stayease.R;

public class DashboardStatCardView extends MaterialCardView {
    private ImageView ivStatIcon;
    private TextView tvStatValue;
    private TextView tvStatTitle;

    public DashboardStatCardView(@NonNull Context context) {
        super(context);
        init(context, null);
    }

    public DashboardStatCardView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    public DashboardStatCardView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    private void init(Context context, AttributeSet attrs) {
        LayoutInflater.from(context).inflate(R.layout.item_stat_card, this, true);
        ivStatIcon = findViewById(R.id.ivStatIcon);
        tvStatValue = findViewById(R.id.tvStatValue);
        tvStatTitle = findViewById(R.id.tvStatTitle);

        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.DashboardStatCardView);
            String title = a.getString(R.styleable.DashboardStatCardView_dscTitle);
            String value = a.getString(R.styleable.DashboardStatCardView_dscValue);
            int iconRes = a.getResourceId(R.styleable.DashboardStatCardView_dscIcon, 0);

            if (title != null) setTitle(title);
            if (value != null) setValue(value);
            if (iconRes != 0) setIcon(iconRes);
            a.recycle();
        }
    }

    public void setTitle(CharSequence title) {
        tvStatTitle.setText(title);
    }

    public void setValue(CharSequence value) {
        tvStatValue.setText(value);
    }

    public void setIcon(int resId) {
        ivStatIcon.setImageResource(resId);
    }
}
