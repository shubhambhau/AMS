# Attendance Manager Android App

## Setup Instructions

This is a standard Android Project structure. To run this application:

1.  **Download Code:** Download the `app` folder and `build.gradle` / `settings.gradle` files.
2.  **Open in Android Studio:** Open the root folder in Android Studio.
3.  **Firebase Setup:**
    *   Go to [Firebase Console](https://console.firebase.google.com/).
    *   Create a new project.
    *   Add an Android App with package name `com.attendance.app`.
    *   Download `google-services.json`.
    *   Place `google-services.json` in the `app/` directory (next to `app/build.gradle`).
    *   **Enable Authentication:** Enable Email/Password Sign-in.
    *   **Enable Firestore:** Create a Firestore database (Start in Test Mode for development).
    *   **Firestore Indexes:** When you first run the app and try to "Load Students" for attendance, it might fail because Firestore requires a composite index for the query. **Check the Logcat** in Android Studio. It will provide a direct link to create the required index in the Firebase Console. Click it to fix the issue.
4.  **Sync & Run:** Sync Project with Gradle Files and Run on an Emulator or Device.

## Features
*   **Teacher Login/Signup:** Secure Firebase Authentication.
*   **Manage Data:** Add Classes, Batches, Subjects, and Students.
    *   **Bulk Import:** Import students from an Excel file (`.xlsx`).
        *   Format: `Student Name | Roll No | Class Name | Batch Name`
        *   (Row 1 is assumed to be a header and is skipped).
*   **Mark Attendance:** Select Class/Batch -> List Students -> Mark Present/Absent -> Save.
*   **Cloud Sync:** All data is stored in Firestore, accessible across devices logged in with the same account (or if shared data model is implemented).

## Project Structure
*   `com.attendance.app`
    *   `models`: Faculty, Student, ClassEntity, etc.
    *   `FirebaseHelper`: Singleton for DB operations.
    *   `Activities`: Login, Dashboard, ManageData, MarkAttendance.
