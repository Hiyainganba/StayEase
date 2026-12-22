package com.hiyai.stayease.data;

import android.util.Log;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.hiyai.stayease.core.FirestoreHelper;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.ListenerRegistration;
import com.hiyai.stayease.BuildConfig;
import com.hiyai.stayease.model.AccountStatus;
import com.hiyai.stayease.model.UserModel;
import com.hiyai.stayease.model.UserRole;

import java.util.HashMap;
import java.util.Map;

public class UserFirestoreDataSource {
    private static final String TAG = "UserFirestoreDataSource";
    private static final String COLLECTION_USERS = "users";
    private final FirebaseFirestore firestore = FirestoreHelper.getInstance();

    public interface ProfileCallback {
        void onSuccess(UserModel user);
        void onError(Exception e);
    }

    public interface ActionCallback {
        void onSuccess();
        void onError(Exception e);
    }

    public void createGuestProfile(UserModel user, ActionCallback callback) {
        Map<String, Object> data = new HashMap<>();
        data.put("uid", user.getUid());
        data.put("fullName", user.getFullName());
        data.put("email", user.getEmail());
        data.put("phone", user.getPhone());
        data.put("role", UserRole.GUEST.toValue());
        data.put("status", AccountStatus.ACTIVE.toValue());
        data.put("createdAt", FieldValue.serverTimestamp());
        data.put("updatedAt", FieldValue.serverTimestamp());

        firestore.collection(COLLECTION_USERS).document(user.getUid())
                .set(data)
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(e -> {
                    if (BuildConfig.DEBUG) Log.e(TAG, "Failed to create guest profile", e);
                    callback.onError(e);
                });
    }

    public void getUserProfile(String uid, ProfileCallback callback) {
        if (BuildConfig.DEBUG) {
            Log.d(TAG, "Fetching user profile for authUid: " + uid + ", docPath: " + COLLECTION_USERS + "/" + uid);
        }
        firestore.collection(COLLECTION_USERS).document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (BuildConfig.DEBUG) {
                        Log.d(TAG, "getUserProfile fetched. docId: " + documentSnapshot.getId() 
                                + ", exists: " + documentSnapshot.exists() 
                                + ", data: " + documentSnapshot.getData());
                    }
                    UserModel user = parseUserFromDoc(documentSnapshot);
                    if (user != null) {
                        callback.onSuccess(user);
                    } else {
                        callback.onError(new Exception("User profile not found in database"));
                    }
                })
                .addOnFailureListener(e -> {
                    if (BuildConfig.DEBUG) {
                        Log.e(TAG, "getUserProfile failed for authUid: " + uid, e);
                    }
                    callback.onError(e);
                });
    }

    public ListenerRegistration listenToUserProfile(String uid, ProfileCallback callback) {
        return firestore.collection(COLLECTION_USERS).document(uid)
                .addSnapshotListener((documentSnapshot, e) -> {
                    if (e != null) {
                        if (BuildConfig.DEBUG) Log.e(TAG, "Listen failed for user profile", e);
                        callback.onError(e);
                        return;
                    }
                    if (documentSnapshot != null && documentSnapshot.exists()) {
                        UserModel user = parseUserFromDoc(documentSnapshot);
                        callback.onSuccess(user);
                    }
                });
    }

    public void updateEditableProfile(String uid, String fullName, String phone, ActionCallback callback) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("fullName", fullName);
        updates.put("phone", phone);
        updates.put("updatedAt", FieldValue.serverTimestamp());

        firestore.collection(COLLECTION_USERS).document(uid)
                .update(updates)
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(e -> {
                    if (BuildConfig.DEBUG) Log.e(TAG, "Failed to update profile", e);
                    callback.onError(e);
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
            if (BuildConfig.DEBUG) Log.e(TAG, "Error parsing user doc", e);
            return null;
        }
    }
}
