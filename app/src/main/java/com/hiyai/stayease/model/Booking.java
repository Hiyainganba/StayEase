package com.hiyai.stayease.model;

public class Booking {
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_APPROVED = "approved";
    public static final String STATUS_CHECKED_IN = "checked_in";
    public static final String STATUS_CHECKED_OUT = "checked_out";
    public static final String STATUS_CANCELLED = "cancelled";
    public static final String STATUS_ARCHIVED = "archived";

    private String bookingId;
    private String roomId;
    private String roomNumber;
    private String roomType;
    private String guestUid;
    private String guestName;
    private String guestEmail;
    private String guestPhone;
    private long checkInDate;
    private long checkOutDate;
    private int nights;
    private int guestsCount;
    private double totalAmount;
    private String paymentMethod;
    private String paymentStatus;
    private String status;
    private String notes;
    private long createdAt;
    private long updatedAt;

    public Booking() {}

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public String getGuestUid() { return guestUid; }
    public void setGuestUid(String guestUid) { this.guestUid = guestUid; }
    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }
    public String getGuestEmail() { return guestEmail; }
    public void setGuestEmail(String guestEmail) { this.guestEmail = guestEmail; }
    public String getGuestPhone() { return guestPhone; }
    public void setGuestPhone(String guestPhone) { this.guestPhone = guestPhone; }
    public long getCheckInDate() { return checkInDate; }
    public void setCheckInDate(long checkInDate) { this.checkInDate = checkInDate; }
    public long getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(long checkOutDate) { this.checkOutDate = checkOutDate; }
    public int getNights() { return nights; }
    public void setNights(int nights) { this.nights = nights; }
    public int getGuestsCount() { return guestsCount; }
    public void setGuestsCount(int guestsCount) { this.guestsCount = guestsCount; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getStatus() { return status != null ? status : STATUS_PENDING; }
    public void setStatus(String status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
