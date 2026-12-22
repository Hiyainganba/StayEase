package com.hiyai.stayease.core;

import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;

public class FirestoreHelper {
    private FirestoreHelper() {}

    public static FirebaseFirestore getInstance() {
        // Use the explicit database ID "default" (without parentheses) as configured in the Firebase Console
        return FirebaseFirestore.getInstance(FirebaseApp.getInstance(), "default");
    }
}
