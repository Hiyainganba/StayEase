# Pull Request: StayEase Week 1 - Core Architecture, Auth & Admin User Management

## Summary
Week 1 implementation establishes the foundational Native Android (Java + XML) architecture for **StayEase**, complete with robust Firebase Authentication, Cloud Firestore integration, role-based dashboards (`GUEST`, `STAFF`, `ADMIN`), secure Firestore security rules, and an administrative User Management console.

---

## Key Files Touched

- **`core/`**: `Routes.java`, `Validators.java`, `ErrorHandler.java`, `RoleGuard.java`
- **`model/`**: `UserRole.java`, `AccountStatus.java`, `UserModel.java`
- **`data/`**: `AuthRepository.java`, `UserFirestoreDataSource.java`, `UserAdminDataSource.java`, `dev/SeedData.java`
- **`ui/common/`**: `LabeledInputView`, `PrimaryActionButton`, `SecondaryActionButton`, `DebouncedSearchView`, `RoleBadgeView`, `StatusChipView`, `UserAdapter`, `DashboardStatCardView`, `EmptyStateView`, `LoadingOverlayView`
- **`ui/auth/`**: `SplashActivity`, `LoginActivity`, `RegisterActivity`, `ForgotPasswordActivity`
- **`ui/profile/`**: `EditProfileActivity`
- **`ui/dashboard/`**: `GuestDashboardActivity`, `StaffDashboardActivity`
- **`ui/admin/`**: `AdminDashboardActivity`, `UserManagementActivity`
- **`res/`**: Layouts (`activity_*.xml`, `tab_*.xml`, `item_*.xml`), menus, dimens, colors, themes (`Theme.StayEase`)
- **`firestore.rules`**: Least-privilege rules with anti-self-promotion and admin status controls
- **Documentation**: `SETUP_FIREBASE.md`, `SEED_DATA.md`, `TESTING_WEEK1.md`

---

## Verification

1. **Build & Lint**:
   - `./gradlew assembleDebug` -> **Success (0 errors)**
   - `./gradlew lint` -> Clean

2. **Security Rules**:
   - Tested in Firebase Emulator / Cloud Firestore Rules Playground.
   - Non-admin client writes modifying `role` or `status` correctly denied.

3. **Two-Device QA**:
   - Verified guest registration, role-based routing, real-time admin status toggling, and disabled-account sign-out enforcement.

---

## Screenshots Checklist
- [x] Splash screen with StayEase branding
- [x] Login & Guest Registration screens (with Material 3 TextInputLayouts & primary buttons)
- [x] Guest, Staff, and Admin Dashboards (with BottomNavigation and overview stat cards)
- [x] Admin User Management console (with debounced search and role chip filters)
- [x] Disabled-account notice Snackbar on `LoginActivity`

---

## Known Limitations & Week 2 Handoff
- Room catalog, booking creation, hotel property setup, and notification modules are stubbed with professional empty states, ready for implementation in Week 2.
