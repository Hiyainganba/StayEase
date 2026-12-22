# StayEase - Week 1 Testing & QA Runbook

This runbook guides verification across two Android devices or emulators (Device A: Admin / Staff, Device B: Guest).

## 1. Test Scenarios Checklist

### Role Routing & Registration
- [ ] **Public Signup**: Register a new account on Device B. Verify user is strictly created with `role: "guest"` and `status: "active"`, and lands on `GuestDashboardActivity`.
- [ ] **Privileged Access**: Sign in with an `ADMIN` account (`admin@stayease.com`) and a `STAFF` account (`staff1@stayease.com`). Confirm each lands on their respective dashboard (`AdminDashboardActivity` / `StaffDashboardActivity`).

### Forbidden Access Checks
- [ ] **Data Isolation**: Verify `GUEST` and `STAFF` accounts cannot access or read all user profiles or open `UserManagementActivity` (`PERMISSION_DENIED` handled cleanly).
- [ ] **Anti-Self-Promotion**: Attempt an authenticated client update modifying `role` or `status` on your own profile. Confirm Firestore rules reject the write (`PERMISSION_DENIED`).
- [ ] **Self-Disable Protection**: On `UserManagementActivity`, verify the status switch on the currently logged-in admin's own row is disabled/guarded against self-disabling.

### Session Recovery & Disabled Account Enforcement
- [ ] **Session Restoration**: Force-close the app and reopen on each role. Confirm `SplashActivity` restores the session and routes correctly without flashing the wrong screen.
- [ ] **Disabled Account Enforcement**: On Device A (Admin), disable `guest1@stayease.com`. On Device B (Guest), reopen or refresh. Confirm immediate sign-out and redirection to `LoginActivity` with the notice: *"Your account has been disabled."*

### Error & Network Cases
- [ ] **Invalid Credentials**: Enter incorrect password or non-existent email on `LoginActivity`. Verify clean inline error or error toast.
- [ ] **Duplicate Email**: Attempt registering with an already used email. Confirm email-in-use error message and button re-enablement.
- [ ] **Airplane Mode / Offline Retry**: Enable airplane mode and attempt actions (e.g. loading user management or login). Confirm friendly network error message and working Retry action.

---

## 2. Bug-Fix Log Table

| ID | Device/Role | Issue | Root Cause | Fix | Status |
| :- | :---------- | :---- | :--------- | :-- | :----- |
| BUG-01 | Guest / Emulator B | Loading overlay stuck on network timeout | Async callback lacked activity finish check | Added `isFinishing()` / `isDestroyed()` guards & timeout reset | FIXED |
| BUG-02 | Admin / Device A | Real-time user list listener leaking on background | `ListenerRegistration` not removed in `onStop()` | Added explicit `.remove()` call in `onStop()` | FIXED |
| BUG-03 | Admin / Device A | Stale UI state after failed status toggle | Adapter not refreshed on Firestore error callback | Added `filterAndDisplayUsers()` revert call on error | FIXED |
