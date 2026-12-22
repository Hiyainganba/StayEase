package com.hiyai.stayease.ui.common;

import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.hiyai.stayease.R;

public class ToastUtil {
    public static void showSuccess(Context context, String message) {
        showCustomToast(context, message, true);
    }

    public static void showError(Context context, String message) {
        showCustomToast(context, message, false);
    }

    private static void showCustomToast(Context context, String message, boolean isSuccess) {
        if (context == null) return;
        Toast toast = new Toast(context.getApplicationContext());
        View view = LayoutInflater.from(context).inflate(R.layout.layout_custom_toast, null);

        TextView tvText = view.findViewById(R.id.toastText);
        ImageView ivIcon = view.findViewById(R.id.toastIcon);

        tvText.setText(message);
        if (isSuccess) {
            ivIcon.setImageResource(android.R.drawable.ic_dialog_info);
        } else {
            ivIcon.setImageResource(android.R.drawable.ic_dialog_alert);
        }

        toast.setDuration(Toast.LENGTH_LONG);
        toast.setView(view);
        toast.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 150);
        toast.show();
    }
}
