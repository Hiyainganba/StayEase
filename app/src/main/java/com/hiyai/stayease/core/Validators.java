package com.hiyai.stayease.core;

import android.text.TextUtils;
import android.util.Patterns;

public class Validators {
    private Validators() {}

    public static String fullName(String value) {
        if (TextUtils.isEmpty(value)) {
            return "Full name is required";
        }
        if (value.trim().length() < 2) {
            return "Full name must be at least 2 characters";
        }
        return null;
    }

    public static String email(String value) {
        if (TextUtils.isEmpty(value)) {
            return "Email is required";
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(value.trim()).matches()) {
            return "Invalid email format";
        }
        return null;
    }

    public static String phone(String value) {
        if (TextUtils.isEmpty(value)) {
            return "Phone number is required";
        }
        String digits = value.replaceAll("[^0-9]", "");
        if (digits.length() < 10 || digits.length() > 15) {
            return "Phone number must be 10 to 15 digits";
        }
        return null;
    }

    public static String password(String value) {
        if (TextUtils.isEmpty(value)) {
            return "Password is required";
        }
        if (value.length() < 6) {
            return "Password must be at least 6 characters";
        }
        return null;
    }

    public static String confirmPassword(String value, String original) {
        if (TextUtils.isEmpty(value)) {
            return "Please confirm your password";
        }
        if (!value.equals(original)) {
            return "Passwords do not match";
        }
        return null;
    }
}
