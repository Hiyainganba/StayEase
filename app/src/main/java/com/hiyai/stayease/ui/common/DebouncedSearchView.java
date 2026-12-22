package com.hiyai.stayease.ui.common;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.textfield.TextInputEditText;
import com.hiyai.stayease.R;

public class DebouncedSearchView extends LinearLayout {
    private TextInputEditText searchEditText;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;
    private long debounceMillis = 300;
    private OnSearchQueryListener listener;

    public interface OnSearchQueryListener {
        void onQueryChanged(String query);
    }

    public DebouncedSearchView(@NonNull Context context) {
        super(context);
        init(context);
    }

    public DebouncedSearchView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public DebouncedSearchView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        setOrientation(LinearLayout.VERTICAL);
        LayoutInflater.from(context).inflate(R.layout.layout_debounced_search, this, true);
        searchEditText = findViewById(R.id.searchEditText);

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable != null) {
                    handler.removeCallbacks(searchRunnable);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                final String query = s != null ? s.toString().trim() : "";
                searchRunnable = () -> {
                    if (listener != null) {
                        listener.onQueryChanged(query);
                    }
                };
                handler.postDelayed(searchRunnable, debounceMillis);
            }
        });
    }

    public void setOnSearchQueryListener(OnSearchQueryListener listener) {
        this.listener = listener;
    }

    public void setDebounceMillis(long debounceMillis) {
        this.debounceMillis = debounceMillis;
    }

    public String getQuery() {
        return searchEditText.getText() != null ? searchEditText.getText().toString().trim() : "";
    }

    public void setQuery(String query) {
        searchEditText.setText(query);
    }
}
