package com.hiyai.stayease.model;

import java.util.Locale;

public enum AccountStatus {
    ACTIVE,
    DISABLED;

    public String toValue() {
        return name().toLowerCase(Locale.US);
    }

    public static AccountStatus fromValue(String value) {
        if (value == null) return ACTIVE;
        try {
            return valueOf(value.trim().toUpperCase(Locale.US));
        } catch (IllegalArgumentException e) {
            return ACTIVE;
        }
    }
}
