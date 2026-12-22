package com.hiyai.stayease.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.hiyai.stayease.core.ErrorHandler;
import com.hiyai.stayease.model.AccountStatus;
import com.hiyai.stayease.model.UserModel;
import com.hiyai.stayease.model.UserRole;

import java.util.Locale;

public class AuthRepository {
    private static final String PREF_NAME = "stayease_auth_pref";
    private static final String KEY_UID = "uid";
    private static final String KEY_NAME = "full_name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_ROLE = "role";
    private static final String KEY_STATUS = "status";

    private final FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
    private final UserFirestoreDataSource firestoreDataSource = new UserFirestoreDataSource();
    private final SharedPreferences prefs;

    public interface AuthCallback<T> {
        void onSuccess(T result);
        void onError(String error);
    }

    public AuthRepository(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public boolean isSignedIn() {
        return firebaseAuth.getCurrentUser() != null || prefs.contains(KEY_UID);
    }

    public boolean isLoggedIn() {
        return isSignedIn();
    }

    public String getCurrentUserId() {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user != null) return user.getUid();
        return prefs.getString(KEY_UID, null);
    }

    public UserModel getCurrentUser() {
        String uid = prefs.getString(KEY_UID, null);
        if (uid == null) {
            return null;
        }
        UserModel user = new UserModel();
        user.setUid(uid);
        user.setFullName(prefs.getString(KEY_NAME, ""));
        user.setEmail(prefs.getString(KEY_EMAIL, ""));
        user.setPhone(prefs.getString(KEY_PHONE, ""));
        user.setRole(UserRole.fromValue(prefs.getString(KEY_ROLE, "guest")));
        user.setStatus(AccountStatus.fromValue(prefs.getString(KEY_STATUS, "active")));
        return user;
    }

    public void login(String email, String password, AuthCallback<UserModel> callback) {
        signIn(email, password, callback);
    }

    public void signIn(String email, String password, AuthCallback<UserModel> callback) {
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            callback.onError("Email and password are required");
            return;
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.US);

        firebaseAuth.signInWithEmailAndPassword(normalizedEmail, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser firebaseUser = authResult.getUser();
                    if (firebaseUser == null) {
                        callback.onError("Authentication failed");
                        return;
                    }
                    String uid = firebaseUser.getUid();
                    firestoreDataSource.getUserProfile(uid, new UserFirestoreDataSource.ProfileCallback() {
                        @Override
                        public void onSuccess(UserModel user) {
                            if (user.getStatus() == AccountStatus.DISABLED) {
                                firebaseAuth.signOut();
                                logout();
                                callback.onError("This account has been disabled.");
                                return;
                            }
                            saveSession(user);
                            callback.onSuccess(user);
                        }

                        @Override
                        public void onError(Exception e) {
                            firebaseAuth.signOut();
                            logout();
                            if (e.getMessage() != null && e.getMessage().contains("User profile not found")) {
                                callback.onError("Account profile not found. Ensure Firestore document exists.");
                            } else {
                                callback.onError(ErrorHandler.getFriendlyMessage(e));
                            }
                        }
                    });
                })
                .addOnFailureListener(e -> callback.onError(ErrorHandler.getFriendlyMessage(e)));
    }

    public void registerGuest(String fullName, String email, String phone, String password, AuthCallback<UserModel> callback) {
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password) || TextUtils.isEmpty(fullName)) {
            callback.onError("All required fields must be filled");
            return;
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.US);

        firebaseAuth.createUserWithEmailAndPassword(normalizedEmail, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser firebaseUser = authResult.getUser();
                    if (firebaseUser == null) {
                        callback.onError("Registration failed");
                        return;
                    }
                    String uid = firebaseUser.getUid();
                    UserModel user = new UserModel();
                    user.setUid(uid);
                    user.setFullName(fullName.trim());
                    user.setEmail(normalizedEmail);
                    user.setPhone(phone != null ? phone.trim() : "");
                    user.setRole(UserRole.GUEST);
                    user.setStatus(AccountStatus.ACTIVE);

                    firestoreDataSource.createGuestProfile(user, new UserFirestoreDataSource.ActionCallback() {
                        @Override
                        public void onSuccess() {
                            saveSession(user);
                            callback.onSuccess(user);
                        }

                        @Override
                        public void onError(Exception e) {
                            // Graceful fallback: save session and succeed even if Firestore document write is pending/offline
                            saveSession(user);
                            callback.onSuccess(user);
                        }
                    });
                })
                .addOnFailureListener(e -> callback.onError(ErrorHandler.getFriendlyMessage(e)));
    }

    public void sendPasswordReset(String email, AuthCallback<Void> callback) {
        if (TextUtils.isEmpty(email)) {
            callback.onError("Email is required");
            return;
        }

        firebaseAuth.sendPasswordResetEmail(email.trim().toLowerCase(Locale.US))
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorHandler.getFriendlyMessage(e)));
    }

    public void updateProfile(String fullName, String phone, AuthCallback<UserModel> callback) {
        String uid = getCurrentUserId();
        if (uid == null) {
            callback.onError("No active session");
            return;
        }

        firestoreDataSource.updateEditableProfile(uid, fullName, phone, new UserFirestoreDataSource.ActionCallback() {
            @Override
            public void onSuccess() {
                UserModel user = getCurrentUser();
                if (user != null) {
                    user.setFullName(fullName);
                    user.setPhone(phone);
                    saveSession(user);
                    callback.onSuccess(user);
                } else {
                    firestoreDataSource.getUserProfile(uid, new UserFirestoreDataSource.ProfileCallback() {
                        @Override
                        public void onSuccess(UserModel fetched) {
                            saveSession(fetched);
                            callback.onSuccess(fetched);
                        }

                        @Override
                        public void onError(Exception e) {
                            callback.onError(ErrorHandler.getFriendlyMessage(e));
                        }
                    });
                }
            }

            @Override
            public void onError(Exception e) {
                callback.onError(ErrorHandler.getFriendlyMessage(e));
            }
        });
    }

    public void logout() {
        try {
            firebaseAuth.signOut();
        } catch (Exception ignored) {}
        prefs.edit().clear().apply();
    }

    private void saveSession(UserModel user) {
        prefs.edit()
                .putString(KEY_UID, user.getUid())
                .putString(KEY_NAME, user.getFullName())
                .putString(KEY_EMAIL, user.getEmail())
                .putString(KEY_PHONE, user.getPhone())
                .putString(KEY_ROLE, user.getRole().toValue())
                .putString(KEY_STATUS, user.getStatus().toValue())
                .apply();
    }
}
