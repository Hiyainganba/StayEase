# StayEase - Firebase & Free-Tier Setup Guide

Follow these steps to connect your Firebase project and provision test accounts for StayEase:

## 1. Firebase Console Setup
1. Go to the [Firebase Console](https://console.firebase.google.com/).
2. Create or open your Firebase project for **StayEase**.
3. Register your Android app with package name: `com.hiyai.stayease`.
4. Download the `google-services.json` file and place it in your app module directory (`app/google-services.json`).

## 2. Enable Authentication
1. In the Firebase Console, navigate to **Build > Authentication**.
2. Click **Get Started** and select **Email/Password**.
3. Enable **Email/Password** (leave Email link disabled) and click **Save**.

## 3. Enable Cloud Firestore (Free Tier)
1. In the Firebase Console, navigate to **Build > Cloud Firestore**.
2. Click **Create Database**.
3. Choose a location closest to your users and select **Start in Test Mode** (or production mode with proper security rules).
4. Click **Enable**.

## 4. Provisioning Privileged Test Accounts (Admin & Staff)
Privileged roles (`admin`, `staff`) should **never** be created through public app registration. Provision them manually in the Firebase Console:

1. **Create Auth User**:
   - Go to **Authentication > Users** and click **Add User**.
   - Enter email (e.g., `admin@stayease.com` or `staff@stayease.com`) and a secure password.
   - Copy the generated **User UID**.

2. **Create Firestore Document**:
   - Go to **Cloud Firestore > Data** and create a collection named `users`.
   - Add a document with ID equal to the **User UID** copied from Authentication.
   - Add the following fields:
     - `uid` (string): The User UID
     - `fullName` (string): "Admin User" or "Staff Member"
     - `email` (string): The user's email
     - `phone` (string): "1234567890"
     - `role` (string): `"admin"` or `"staff"`
     - `status` (string): `"active"`
     - `createdAt` (timestamp): Server timestamp
     - `updatedAt` (timestamp): Server timestamp
