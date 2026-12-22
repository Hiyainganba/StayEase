package com.hiyai.stayease.model;

import java.util.Locale;

public enum UserRole {
    GUEST,
    STAFF,
    ADMIN;

    public String toValue() {
        return name().toLowerCase(Locale.US);
    }

    public static UserRole fromValue(String value) {
        if (value == null) return GUEST;
        try {
            return valueOf(value.trim().toUpperCase(Locale.US));
        } catch (IllegalArgumentException e) {
            return GUEST;
        }
    }
}
