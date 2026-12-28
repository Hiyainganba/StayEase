# StayEase

StayEase is a native Android hotel management application (Java + XML) backed by Firebase Authentication and Cloud Firestore, featuring role-based access control and separate dashboards for **Guests**, **Hotel Staff**, and **Admins**.

---

## Project Progress

### Week 1: Setup, Authentication & Role-Based Dashboards
- **Architecture:** Modular package structure (`core/`, `model/`, `data/`, `ui/common/`, `ui/auth/`, `ui/profile/`, `ui/dashboard/`, `ui/admin/`).
- **Authentication Flows:**
  - `SplashActivity` with automatic session recovery and role routing.
  - Public **Guest Registration** (always created with `role: "guest"` and `status: "active"`).
  - **Login**, **Forgot Password**, **Edit Profile**, and **Logout** with inline validation.
- **Role-Based Access & Dashboards:**
  - `RoleGuard` enforces access control across roles.
  - Dedicated dashboards: `GuestDashboardActivity`, `StaffDashboardActivity`, and `AdminDashboardActivity`.
- **Admin User Management:**
  - Real-time list of users via Firestore (`UserAdminDataSource`).
  - Search, role filtering, and account status toggling (`active` / `disabled`).
  - Prevents admins from disabling their own accounts and blocks disabled users from accessing the app.
- **Stability & Security:**
  - `firestore.rules` prevents unauthorized reads/writes and self-promotion to privileged roles.
  - Centralized error handling (`ErrorHandler`) and defensive timestamp parsing for `createdAt` / `updatedAt` (handles `Number`, Firestore `Timestamp`, and missing values safely).

### Week 2: Room & Booking Management
- **Data Models & Realtime Sync:**
  - Added `rooms` and `bookings` collections in Cloud Firestore (`default` database) with real-time `SnapshotListener` updates and proper listener cleanup.
  - Centralized Firestore provider targeting the `default` database ID (avoiding bare `FirebaseFirestore.getInstance()` calls).
- **Guest Flows:**
  - **Browse Rooms:** View room types, nightly rates, capacity, bundled preview images, and live availability with search and filters.
  - **Room Details & Booking:** Pre-filled guest details, check-in/check-out date pickers, guest count validation, nights/total calculation, and simulated payment confirmation.
  - **My Bookings:** Track current and past bookings with status badges, empty states, and confirmation dialogs to cancel `pending` bookings.
- **Admin & Hotel Staff Flows:**
  - **Dashboard Summaries:** Live counts for rooms and bookings by status.
  - **Room Management:** Search/filter rooms by type and status; **Admin** can add, edit, and archive rooms, while **Staff** can view and update operational status only.
  - **Booking Management:** Search/filter bookings, view full guest records, and perform status transitions (Approve, Check-in, Check-out, Cancel, and Admin-only Archive) with confirmation dialogs.
- **Validation & Security Rules:**
  - Validates required fields, positive pricing/capacity, `checkOutDate > checkInDate`, non-past check-in dates, `guestsCount <= room.capacity`, and overlapping active booking ranges.
  - Prevents duplicate submissions during network requests and handles offline/write errors cleanly.
  - Updated `firestore.rules` for `rooms` and `bookings` so guests can only read, create, and cancel their own bookings while staff/admin manage operations by role.

---

## Tech Stack

- **Language & UI:** Java, XML, Material 3
- **Backend:** Firebase Authentication, Cloud Firestore (`default` database)
- **Platform:** Native Android (Android Studio)

---

## Getting Started

1. **Clone the repository**
   ```bash
   git clone [https://github.com/Hiyainganba/StayEase.git](https://github.com/Hiyainganba/StayEase.git)
   cd StayEase
