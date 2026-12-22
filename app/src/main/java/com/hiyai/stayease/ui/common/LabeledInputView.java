package com.hiyai.stayease.ui.common;

import android.content.Context;
import android.content.res.TypedArray;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.hiyai.stayease.R;

public class LabeledInputView extends LinearLayout {
    private TextInputLayout textInputLayout;
    private TextInputEditText editText;

    public LabeledInputView(Context context) {
        super(context);
        init(context, null);
    }

    public LabeledInputView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    public LabeledInputView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    private void init(Context context, AttributeSet attrs) {
        setOrientation(LinearLayout.VERTICAL);
        LayoutInflater.from(context).inflate(R.layout.item_labeled_input, this, true);

        textInputLayout = findViewById(R.id.textInputLayout);
        editText = findViewById(R.id.editText);

        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.LabeledInputView);
            String hint = a.getString(R.styleable.LabeledInputView_livHint);
            if (hint != null) {
                textInputLayout.setHint(hint);
            }
            int inputType = a.getInt(R.styleable.LabeledInputView_android_inputType, android.text.InputType.TYPE_CLASS_TEXT);
            editText.setInputType(inputType);
            a.recycle();
        }

        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (textInputLayout.getError() != null) {
                    textInputLayout.setError(null);
                    textInputLayout.setErrorEnabled(false);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    public String getText() {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    public void setText(String text) {
        editText.setText(text);
    }

    public void setHint(CharSequence hint) {
        textInputLayout.setHint(hint);
    }

    public void setError(CharSequence error) {
        textInputLayout.setError(error);
    }

    public void setInputType(int type) {
        editText.setInputType(type);
    }

    public void setPasswordToggleEnabled(boolean enabled) {
        if (enabled) {
            textInputLayout.setEndIconMode(TextInputLayout.END_ICON_PASSWORD_TOGGLE);
        } else {
            textInputLayout.setEndIconMode(TextInputLayout.END_ICON_NONE);
        }
    }

    public TextInputEditText getEditText() {
        return editText;
    }

    public TextInputLayout getTextInputLayout() {
        return textInputLayout;
    }
}
