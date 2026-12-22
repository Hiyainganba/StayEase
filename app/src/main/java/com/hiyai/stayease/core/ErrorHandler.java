package com.hiyai.stayease.core;

import android.util.Log;
import android.view.View;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.hiyai.stayease.BuildConfig;

public class ErrorHandler {
    private static final String TAG = "StayEaseError";

    private ErrorHandler() {}

    public static String getFriendlyMessage(Throwable throwable) {
        if (throwable == null) {
            return "An unexpected error occurred. Please try again.";
        }

        if (BuildConfig.DEBUG) {
            Log.e(TAG, "Error encountered", throwable);
        }

        if (throwable instanceof FirebaseAuthException) {
            String errorCode = ((FirebaseAuthException) throwable).getErrorCode();
            switch (errorCode) {
                case "ERROR_INVALID_CREDENTIAL":
                case "invalid-credential":
                case "ERROR_WRONG_PASSWORD":
                case "wrong-password":
                    return "Incorrect email or password. Please try again.";
                case "ERROR_USER_NOT_FOUND":
                case "user-not-found":
                    return "No account found with this email address.";
                case "ERROR_EMAIL_ALREADY_IN_USE":
                case "email-already-in-use":
                    return "This email address is already registered.";
                case "ERROR_WEAK_PASSWORD":
                case "weak-password":
                    return "The password is too weak. Please use at least 6 characters.";
                case "ERROR_INVALID_EMAIL":
                case "invalid-email":
                    return "The email address format is invalid.";
                case "ERROR_USER_DISABLED":
                case "user-disabled":
                    return "This account has been disabled.";
                case "ERROR_TOO_MANY_REQUESTS":
                case "too-many-requests":
                    return "Access to this account has been temporarily disabled due to many failed login attempts. Try again later.";
                case "ERROR_NETWORK_REQUEST_FAILED":
                case "network-request-failed":
                    return "Network error. Please check your internet connection.";
                default:
                    return throwable.getLocalizedMessage() != null ? throwable.getLocalizedMessage() : "Authentication error occurred.";
            }
        }

        if (throwable instanceof FirebaseFirestoreException) {
            FirebaseFirestoreException.Code code = ((FirebaseFirestoreException) throwable).getCode();
            switch (code) {
                case PERMISSION_DENIED:
                    return "Permission denied. Please check your account status.";
                case UNAVAILABLE:
                case DEADLINE_EXCEEDED:
                    return "Network connection issue. Please check your internet connection.";
                default:
                    return "Database error occurred. Please try again.";
            }
        }

        String msg = throwable.getMessage();
        if (msg != null) {
            if (msg.contains("disabled")) {
                return "This account has been disabled.";
            }
            if (msg.contains("network") || msg.contains("host") || msg.contains("connection")) {
                return "Network error. Please check your internet connection.";
            }
        }

        return msg != null ? msg : "An unexpected error occurred. Please try again.";
    }

    public static void showError(View anchor, Throwable error) {
        if (anchor == null || error == null) return;
        Snackbar.make(anchor, getFriendlyMessage(error), Snackbar.LENGTH_LONG).show();
    }

    public static void showError(View anchor, String message) {
        if (anchor == null || message == null) return;
        Snackbar.make(anchor, message, Snackbar.LENGTH_LONG).show();
    }
}
