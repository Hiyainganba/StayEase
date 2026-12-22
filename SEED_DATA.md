# StayEase - Fictional Test & Seed Data Guide

This document describes the fictional test accounts and sample Week 2 fixtures used for development and testing in `SeedData.java`.

## Fictional Test Accounts

| Role   | Status   | Email               | Password (Auth) | Description              |
| :----- | :------- | :------------------ | :-------------- | :----------------------- |
| ADMIN  | ACTIVE   | `admin@stayease.com`| *(Console Auth)*| System Administrator     |
| STAFF  | ACTIVE   | `staff1@stayease.com`| *(Console Auth)*| Hotel Staff Member 1     |
| STAFF  | ACTIVE   | `staff2@stayease.com`| *(Console Auth)*| Hotel Staff Member 2     |
| GUEST  | ACTIVE   | `guest1@stayease.com`| *(Console Auth)*| Regular Active Guest     |
| GUEST  | ACTIVE   | `guest2@stayease.com`| *(Console Auth)*| Regular Active Guest     |
| GUEST  | DISABLED | `guest3@stayease.com`| *(Console Auth)*| Disabled Test Guest      |

## Pairing Console Auth with Firestore Documents
To test login and role routing with seeded accounts:
1. Create the user in **Firebase Console > Authentication** using the email and password.
2. Copy the resulting Auth **UID**.
3. Create a Firestore document in the `users` collection whose document ID matches that Auth **UID**, populated with the corresponding fields (`uid`, `fullName`, `email`, `phone`, `role`, `status`, `createdAt`, `updatedAt`).

## Week 2 Fixtures (Rooms & Bookings)
`SeedData.java` also seeds sample collections for `rooms` and `bookings` to prepare for upcoming booking catalog and management modules in Week 2.
