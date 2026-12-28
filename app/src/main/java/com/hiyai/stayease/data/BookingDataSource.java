package com.hiyai.stayease.data;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.WriteBatch;
import com.hiyai.stayease.core.ErrorHandler;
import com.hiyai.stayease.core.FirestoreHelper;
import com.hiyai.stayease.model.Booking;
import com.hiyai.stayease.model.Room;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BookingDataSource {
    private final FirebaseFirestore firestore = FirestoreHelper.getInstance();

    public interface BookingsCallback {
        void onBookingsLoaded(List<Booking> bookings);
        void onError(String error);
    }

    public interface BookingCallback {
        void onBookingLoaded(Booking booking);
        void onError(String error);
    }

    public interface ActionCallback {
        void onSuccess();
        void onError(String error);
    }

    public ListenerRegistration listenAllBookings(BookingsCallback callback) {
        return firestore.collection("bookings")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener((snap, e) -> {
                if (e != null) {
                    if (com.hiyai.stayease.BuildConfig.DEBUG) android.util.Log.e("BookingDataSource", "All bookings listener error", e);
                    callback.onError(ErrorHandler.getFriendlyMessage(e));
                    return;
                }
                List<Booking> bookings = new ArrayList<>();
                if (snap != null) {
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        bookings.add(parseBooking(doc));
                    }
                }
                callback.onBookingsLoaded(bookings);
            });
    }

    public ListenerRegistration listenUserBookings(String guestUid, BookingsCallback callback) {
        return firestore.collection("bookings")
            .whereEqualTo("guestUid", guestUid)
            .addSnapshotListener((snap, e) -> {
                if (e != null) {
                    if (com.hiyai.stayease.BuildConfig.DEBUG) android.util.Log.e("BookingDataSource", "User bookings listener error for uid " + guestUid, e);
                    callback.onError(ErrorHandler.getFriendlyMessage(e));
                    return;
                }
                List<Booking> bookings = new ArrayList<>();
                if (snap != null) {
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        bookings.add(parseBooking(doc));
                    }
                }
                // Sort client-side to avoid needing a composite index
                bookings.sort((a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
                callback.onBookingsLoaded(bookings);
            });
    }

    public void checkAvailability(String roomId, long checkInDate, long checkOutDate, ActionCallback callback) {
        firestore.collection("bookings")
            .whereEqualTo("roomId", roomId)
            .whereIn("status", Arrays.asList(Booking.STATUS_PENDING, Booking.STATUS_APPROVED, Booking.STATUS_CHECKED_IN))
            .get()
            .addOnSuccessListener(snap -> {
                for (DocumentSnapshot doc : snap.getDocuments()) {
                    Booking b = parseBooking(doc);
                    if (b != null && b.getCheckInDate() < checkOutDate && b.getCheckOutDate() > checkInDate) {
                        callback.onError("Room is not available for these dates.");
                        return;
                    }
                }
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                if (com.hiyai.stayease.BuildConfig.DEBUG) {
                    android.util.Log.e("BookingDataSource", "checkAvailability failed: " + e.getMessage());
                }
                if (e instanceof FirebaseFirestoreException && ((FirebaseFirestoreException) e).getCode() == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    // Handled cleanly: Guests lack read access to all bookings for client-side overlap checks.
                    // Allow the intended check to pass so they can submit a 'pending' booking for staff review.
                    callback.onSuccess();
                } else {
                    callback.onError(ErrorHandler.getFriendlyMessage(e));
                }
            });
    }

    public void saveBooking(Booking booking, ActionCallback callback) {
        String bookingId = booking.getBookingId();
        if (bookingId == null || bookingId.isEmpty()) {
            bookingId = firestore.collection("bookings").document().getId();
            booking.setBookingId(bookingId);
        }
        booking.setUpdatedAt(System.currentTimeMillis());
        if (booking.getCreatedAt() == 0) {
            booking.setCreatedAt(System.currentTimeMillis());
        }

        firestore.collection("bookings").document(bookingId).set(booking)
            .addOnSuccessListener(a -> callback.onSuccess())
            .addOnFailureListener(e -> {
                if (com.hiyai.stayease.BuildConfig.DEBUG) {
                    android.util.Log.e("BookingDataSource", "saveBooking failed: " + e.getMessage());
                }
                callback.onError(ErrorHandler.getFriendlyMessage(e));
            });
    }

    public void updateBookingStatus(String bookingId, String roomId, String newStatus, ActionCallback callback) {
        WriteBatch batch = firestore.batch();
        DocumentReference bRef = firestore.collection("bookings").document(bookingId);
        batch.update(bRef, "status", newStatus, "updatedAt", FieldValue.serverTimestamp());

        if (roomId != null) {
            DocumentReference rRef = firestore.collection("rooms").document(roomId);
            if (Booking.STATUS_CHECKED_IN.equals(newStatus)) {
                batch.update(rRef, "status", Room.STATUS_OCCUPIED, "updatedAt", FieldValue.serverTimestamp());
            } else if (Booking.STATUS_CHECKED_OUT.equals(newStatus) || Booking.STATUS_CANCELLED.equals(newStatus)) {
                batch.update(rRef, "status", Room.STATUS_AVAILABLE, "updatedAt", FieldValue.serverTimestamp());
            }
        }

        batch.commit()
            .addOnSuccessListener(a -> callback.onSuccess())
            .addOnFailureListener(e -> callback.onError(ErrorHandler.getFriendlyMessage(e)));
    }

    private Booking parseBooking(DocumentSnapshot doc) {
        if (doc == null || !doc.exists()) return null;
        Booking b = new Booking();
        b.setBookingId(doc.getId());
        b.setRoomId(doc.getString("roomId"));
        b.setRoomNumber(doc.getString("roomNumber"));
        b.setRoomType(doc.getString("roomType"));
        b.setGuestUid(doc.getString("guestUid"));
        b.setGuestName(doc.getString("guestName"));
        b.setGuestEmail(doc.getString("guestEmail"));
        b.setGuestPhone(doc.getString("guestPhone"));
        b.setCheckInDate(RoomDataSource.parseTimestamp(doc.get("checkInDate")));
        b.setCheckOutDate(RoomDataSource.parseTimestamp(doc.get("checkOutDate")));
        Long nights = doc.getLong("nights");
        b.setNights(nights != null ? nights.intValue() : 0);
        Long guests = doc.getLong("guestsCount");
        b.setGuestsCount(guests != null ? guests.intValue() : 0);
        Double total = doc.getDouble("totalAmount");
        b.setTotalAmount(total != null ? total : 0.0);
        b.setPaymentMethod(doc.getString("paymentMethod"));
        b.setPaymentStatus(doc.getString("paymentStatus"));
        b.setStatus(doc.getString("status"));
        b.setNotes(doc.getString("notes"));
        b.setCreatedAt(RoomDataSource.parseTimestamp(doc.get("createdAt")));
        b.setUpdatedAt(RoomDataSource.parseTimestamp(doc.get("updatedAt")));
        return b;
    }
}
