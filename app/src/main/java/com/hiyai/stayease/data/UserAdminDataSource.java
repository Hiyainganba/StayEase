package com.hiyai.stayease.data;

import android.util.Log;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.hiyai.stayease.core.FirestoreHelper;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.ListenerRegistration;
import com.hiyai.stayease.BuildConfig;
import com.hiyai.stayease.core.ErrorHandler;
import com.hiyai.stayease.model.AccountStatus;
import com.hiyai.stayease.model.UserModel;
import com.hiyai.stayease.model.UserRole;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserAdminDataSource {
    private static final String TAG = "UserAdminDataSource";
    private static final String COLLECTION_USERS = "users";
    private final FirebaseFirestore firestore = FirestoreHelper.getInstance();

    public interface UsersCallback {
        void onUsersLoaded(List<UserModel> users);
        void onError(String error);
    }

    public interface ActionCallback {
        void onSuccess();
        void onError(String error);
    }

    public static class UserCounts {
        public int total = 0;
        public int guests = 0;
        public int staff = 0;
        public int disabled = 0;
    }

    public ListenerRegistration listenAllUsers(UsersCallback callback) {
        return firestore.collection(COLLECTION_USERS)
                .addSnapshotListener((querySnapshot, e) -> {
                    if (e != null) {
                        if (BuildConfig.DEBUG) Log.e(TAG, "Failed to listen to all users", e);
                        callback.onError(ErrorHandler.getFriendlyMessage(e));
                        return;
                    }
                    List<UserModel> users = new ArrayList<>();
                    if (querySnapshot != null) {
                        for (DocumentSnapshot doc : querySnapshot) {
                            UserModel user = parseUserFromDoc(doc);
                            if (user != null) {
                                users.add(user);
                            }
                        }
                    }
                    callback.onUsersLoaded(users);
                });
    }

    public UserCounts computeUserCounts(List<UserModel> users) {
        UserCounts counts = new UserCounts();
        if (users == null) return counts;
        counts.total = users.size();
        for (UserModel user : users) {
            if (user.getRole() == UserRole.GUEST) counts.guests++;
            else if (user.getRole() == UserRole.STAFF) counts.staff++;
            if (user.getStatus() == AccountStatus.DISABLED) counts.disabled++;
        }
        return counts;
    }

    public void updateUserStatus(String targetUid, AccountStatus newStatus, String actorUid, ActionCallback callback) {
        if (targetUid != null && targetUid.equals(actorUid)) {
            callback.onError("You cannot disable your own active admin account.");
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("status", newStatus.toValue());
        updates.put("updatedAt", FieldValue.serverTimestamp());

        firestore.collection(COLLECTION_USERS).document(targetUid)
                .update(updates)
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(e -> {
                    if (BuildConfig.DEBUG) Log.e(TAG, "Failed to update user status", e);
                    callback.onError(ErrorHandler.getFriendlyMessage(e));
                });
    }

    private UserModel parseUserFromDoc(DocumentSnapshot doc) {
        if (doc == null || !doc.exists()) return null;
        try {
            UserModel user = new UserModel();
            String docUid = doc.getString("uid");
            user.setUid(docUid != null ? docUid : doc.getId());
            user.setFullName(doc.getString("fullName"));
            user.setEmail(doc.getString("email"));
            user.setPhone(doc.getString("phone"));
            user.setRole(UserRole.fromValue(doc.getString("role")));
            user.setStatus(AccountStatus.fromValue(doc.getString("status")));

            Object createdObj = doc.get("createdAt");
            if (createdObj instanceof Number) {
                user.setCreatedAt(((Number) createdObj).longValue());
            } else if (createdObj instanceof Timestamp) {
                user.setCreatedAt(((Timestamp) createdObj).toDate().getTime());
            }

            Object updatedObj = doc.get("updatedAt");
            if (updatedObj instanceof Number) {
                user.setUpdatedAt(((Number) updatedObj).longValue());
            } else if (updatedObj instanceof Timestamp) {
                user.setUpdatedAt(((Timestamp) updatedObj).toDate().getTime());
            }

            return user;
        } catch (Exception e) {
            if (BuildConfig.DEBUG) Log.e(TAG, "Error parsing user doc: " + doc.getId(), e);
            return null;
        }
    }
}
