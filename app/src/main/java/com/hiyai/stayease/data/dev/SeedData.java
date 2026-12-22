package com.hiyai.stayease.data.dev;

import android.util.Log;

import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.hiyai.stayease.core.FirestoreHelper;
import com.hiyai.stayease.BuildConfig;
import com.hiyai.stayease.model.AccountStatus;
import com.hiyai.stayease.model.UserRole;

import java.util.HashMap;
import java.util.Map;

public class SeedData {
    private static final String TAG = "SeedData";

    private SeedData() {}

    public static void seedDevelopmentData() {
        if (!BuildConfig.DEBUG) {
            return;
        }

        FirebaseFirestore firestore = FirestoreHelper.getInstance();

        Map<String, Object> admin = new HashMap<>();
        admin.put("uid", "seed_admin_01");
        admin.put("fullName", "Admin Test User");
        admin.put("email", "admin@stayease.com");
        admin.put("phone", "1112223333");
        admin.put("role", UserRole.ADMIN.toValue());
        admin.put("status", AccountStatus.ACTIVE.toValue());
        admin.put("createdAt", FieldValue.serverTimestamp());
        admin.put("updatedAt", FieldValue.serverTimestamp());
        firestore.collection("users").document("seed_admin_01").set(admin);

        Map<String, Object> staff1 = new HashMap<>();
        staff1.put("uid", "seed_staff_01");
        staff1.put("fullName", "Alice Staff");
        staff1.put("email", "staff1@stayease.com");
        staff1.put("phone", "2223334444");
        staff1.put("role", UserRole.STAFF.toValue());
        staff1.put("status", AccountStatus.ACTIVE.toValue());
        staff1.put("createdAt", FieldValue.serverTimestamp());
        staff1.put("updatedAt", FieldValue.serverTimestamp());
        firestore.collection("users").document("seed_staff_01").set(staff1);

        Map<String, Object> staff2 = new HashMap<>();
        staff2.put("uid", "seed_staff_02");
        staff2.put("fullName", "Bob Staff");
        staff2.put("email", "staff2@stayease.com");
        staff2.put("phone", "2223335555");
        staff2.put("role", UserRole.STAFF.toValue());
        staff2.put("status", AccountStatus.ACTIVE.toValue());
        staff2.put("createdAt", FieldValue.serverTimestamp());
        staff2.put("updatedAt", FieldValue.serverTimestamp());
        firestore.collection("users").document("seed_staff_02").set(staff2);

        Map<String, Object> guest1 = new HashMap<>();
        guest1.put("uid", "seed_guest_01");
        guest1.put("fullName", "Charlie Guest");
        guest1.put("email", "guest1@stayease.com");
        guest1.put("phone", "3334445555");
        guest1.put("role", UserRole.GUEST.toValue());
        guest1.put("status", AccountStatus.ACTIVE.toValue());
        guest1.put("createdAt", FieldValue.serverTimestamp());
        guest1.put("updatedAt", FieldValue.serverTimestamp());
        firestore.collection("users").document("seed_guest_01").set(guest1);

        Map<String, Object> guest2 = new HashMap<>();
        guest2.put("uid", "seed_guest_02");
        guest2.put("fullName", "Diana Guest");
        guest2.put("email", "guest2@stayease.com");
        guest2.put("phone", "3334446666");
        guest2.put("role", UserRole.GUEST.toValue());
        guest2.put("status", AccountStatus.ACTIVE.toValue());
        guest2.put("createdAt", FieldValue.serverTimestamp());
        guest2.put("updatedAt", FieldValue.serverTimestamp());
        firestore.collection("users").document("seed_guest_02").set(guest2);

        Map<String, Object> guest3 = new HashMap<>();
        guest3.put("uid", "seed_guest_03");
        guest3.put("fullName", "Evan Disabled");
        guest3.put("email", "guest3@stayease.com");
        guest3.put("phone", "3334447777");
        guest3.put("role", UserRole.GUEST.toValue());
        guest3.put("status", AccountStatus.DISABLED.toValue());
        guest3.put("createdAt", FieldValue.serverTimestamp());
        guest3.put("updatedAt", FieldValue.serverTimestamp());
        firestore.collection("users").document("seed_guest_03").set(guest3);

        Map<String, Object> room1 = new HashMap<>();
        room1.put("roomId", "room_101");
        room1.put("roomNumber", "101");
        room1.put("type", "Deluxe King");
        room1.put("pricePerNight", 150.0);
        room1.put("available", true);
        firestore.collection("rooms").document("room_101").set(room1);

        Map<String, Object> booking1 = new HashMap<>();
        booking1.put("bookingId", "book_001");
        booking1.put("userId", "seed_guest_01");
        booking1.put("roomId", "room_101");
        booking1.put("checkInDate", "2027-01-10");
        booking1.put("checkOutDate", "2027-01-15");
        booking1.put("status", "CONFIRMED");
        firestore.collection("bookings").document("book_001").set(booking1);

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "Development seed data successfully pushed to Firestore.");
        }
    }
}
