# StayEase

StayEase is a native Android application (Java + XML) backed by Firebase Authentication and Cloud Firestore, featuring role-based access control and separate dashboards for **Guests**, **Hotel Staff**, and **Admins**.

---

## Week 1 Scope: Setup, Authentication & Role-Based Dashboards

- **Project Architecture:** Organized cleanly into `core/`, `model/`, `data/`, `ui/common/`, `ui/auth/`, `ui/profile/`, `ui/dashboard/`, and `ui/admin/`.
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
- **Security & Error Handling:**
  - `firestore.rules` prevents unauthorized reads/writes and self-promotion to privileged roles.
  - Centralized error handling (`ErrorHandler`) for network, auth, and Firestore exceptions.
  - Defensive timestamp parsing for `createdAt` / `updatedAt` (handles `Number`, Firestore `Timestamp`, and missing values safely).

---

## Tech Stack

- **Language & UI:** Java, XML, Material 3
- **Backend:** Firebase Authentication, Cloud Firestore (`default` database)
- **Min/Target Architecture:** Native Android (Android Studio)

---

## Getting Started

1. **Clone the repository**
   ```bash
   git clone [https://github.com/Hiyainganba/StayEase.git](https://github.com/Hiyainganba/StayEase.git)
   cd StayEase
