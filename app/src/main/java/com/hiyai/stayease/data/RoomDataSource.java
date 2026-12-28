package com.hiyai.stayease.data;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.hiyai.stayease.core.ErrorHandler;
import com.hiyai.stayease.core.FirestoreHelper;
import com.hiyai.stayease.model.Room;

import java.util.ArrayList;
import java.util.List;

public class RoomDataSource {
    private final FirebaseFirestore firestore = FirestoreHelper.getInstance();

    public interface RoomsCallback {
        void onRoomsLoaded(List<Room> rooms);
        void onError(String error);
    }

    public interface RoomCallback {
        void onRoomLoaded(Room room);
        void onError(String error);
    }

    public interface ActionCallback {
        void onSuccess();
        void onError(String error);
    }

    public ListenerRegistration listenToRooms(boolean includeArchived, RoomsCallback callback) {
        Query query = firestore.collection("rooms");
        if (!includeArchived) {
            query = query.whereNotEqualTo("status", Room.STATUS_ARCHIVED);
        }
        return query.addSnapshotListener((snap, e) -> {
            if (e != null) {
                if (com.hiyai.stayease.BuildConfig.DEBUG) android.util.Log.e("RoomDataSource", "Rooms listener error", e);
                callback.onError(ErrorHandler.getFriendlyMessage(e));
                return;
            }
            List<Room> rooms = new ArrayList<>();
            if (snap != null) {
                for (DocumentSnapshot doc : snap.getDocuments()) {
                    rooms.add(parseRoom(doc));
                }
            }
            callback.onRoomsLoaded(rooms);
        });
    }

    public void getRoom(String roomId, RoomCallback callback) {
        firestore.collection("rooms").document(roomId).get()
            .addOnSuccessListener(doc -> {
                if (doc.exists()) {
                    callback.onRoomLoaded(parseRoom(doc));
                } else {
                    callback.onError("Room not found.");
                }
            })
            .addOnFailureListener(e -> {
                if (com.hiyai.stayease.BuildConfig.DEBUG) android.util.Log.e("RoomDataSource", "getRoom error", e);
                callback.onError(ErrorHandler.getFriendlyMessage(e));
            });
    }

    public void saveRoom(Room room, ActionCallback callback) {
        String roomId = room.getRoomId();
        if (roomId == null || roomId.isEmpty()) {
            roomId = firestore.collection("rooms").document().getId();
            room.setRoomId(roomId);
        }
        room.setUpdatedAt(System.currentTimeMillis());
        if (room.getCreatedAt() == 0) {
            room.setCreatedAt(System.currentTimeMillis());
        }

        firestore.collection("rooms").document(roomId).set(room)
            .addOnSuccessListener(a -> callback.onSuccess())
            .addOnFailureListener(e -> callback.onError(ErrorHandler.getFriendlyMessage(e)));
    }

    public void updateRoomStatus(String roomId, String status, ActionCallback callback) {
        firestore.collection("rooms").document(roomId)
            .update("status", status, "updatedAt", FieldValue.serverTimestamp())
            .addOnSuccessListener(a -> callback.onSuccess())
            .addOnFailureListener(e -> callback.onError(ErrorHandler.getFriendlyMessage(e)));
    }

    @SuppressWarnings("unchecked")
    private Room parseRoom(DocumentSnapshot doc) {
        if (doc == null || !doc.exists()) return null;
        Room r = new Room();
        r.setRoomId(doc.getId());
        r.setRoomNumber(doc.getString("roomNumber"));
        r.setRoomType(doc.getString("roomType"));
        r.setTitle(doc.getString("title"));
        r.setDescription(doc.getString("description"));
        Double price = doc.getDouble("pricePerNight");
        r.setPricePerNight(price != null ? price : 0.0);
        Long cap = doc.getLong("capacity");
        r.setCapacity(cap != null ? cap.intValue() : 0);
        r.setAmenities((List<String>) doc.get("amenities"));
        r.setImageKey(doc.getString("imageKey"));
        r.setStatus(doc.getString("status"));
        r.setCreatedBy(doc.getString("createdBy"));
        r.setCreatedAt(parseTimestamp(doc.get("createdAt")));
        r.setUpdatedAt(parseTimestamp(doc.get("updatedAt")));
        return r;
    }

    public static long parseTimestamp(Object obj) {
        if (obj instanceof Number) return ((Number) obj).longValue();
        if (obj instanceof com.google.firebase.Timestamp) return ((com.google.firebase.Timestamp) obj).toDate().getTime();
        return 0L;
    }
}
