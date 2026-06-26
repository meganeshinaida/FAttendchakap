# FaceAttend (FAttendchakap)

Minimal face-recognition attendance Android app scaffold.

## What I changed so far

- Added Firebase initialization helper: `app/src/main/java/com/example/fattendchakap/FirebaseUtil.java`
- Reworked `LoginActivity` to use Firebase Auth when available (falls back to local test credential).
- Reworked `EnrollmentActivity` to save student profiles to Firestore when available.
- Implemented camera capture + ML Kit face detection in `AttendanceActivity` and upload to Firebase Storage when configured.
- Polished UI layouts and strings: updated several XML layouts under `app/src/main/res/layout/` and `app/src/main/res/values/strings.xml`.
- Added `AttendanceReportActivity` and `SettingsActivity` plus layouts.

Files added/modified (high level):

- `app/src/main/java/com/example/fattendchakap/` — multiple activities and `FirebaseUtil.java`
- `app/src/main/res/layout/` — updated login, dashboard, enrollment, attendance, report, settings layouts
- `app/src/main/res/values/strings.xml` — expanded app strings and placeholders
- `app/src/main/res/drawable/` — small UI drawables (face frame, capture button)

## Current status and blocker

- Code and UI updated locally in the workspace.
- Build failed on this machine due to Java/Gradle compatibility: Gradle reported "Unsupported class file major version 70" (local JVM is Java 26). To build, use a Java 17/21 JDK.

## How to build locally (Windows)

1. Install a compatible JDK (Adoptium Temurin or Oracle) — JDK 17 or 21 recommended.
2. Set `JAVA_HOME` to the JDK installation directory and add `%JAVA_HOME%\bin` to `PATH`.

PowerShell example (run as your user, edit path to your JDK):

```powershell
setx JAVA_HOME "C:\Program Files\Java\jdk-17.0.8" -m
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17.0.8'
$env:Path = "$env:JAVA_HOME\bin;" + $env:Path
.\gradlew.bat app:assembleDebug
```

Alternatively, set Gradle to use a specific JDK by adding `org.gradle.java.home=C:/Program Files/Java/jdk-17.0.8` to `gradle.properties`.

## Firebase setup (required for remote features)

1. Create a Firebase project at https://console.firebase.google.com/
2. Register an Android app with package `com.example.fattendchakap`.
3. Download `google-services.json` and place it in `app/`.
4. In Firebase Console enable: Authentication (Email/Password), Firestore, and Storage.

5. In Firestore, create two top-level collections:

   - `students`: one document per student, with fields like `studentId`, `name`, `photoUrl`, `enrolledAt`, and `updatedAt`.
   - `attendance`: one document per attendance event, with fields like `studentId`, `studentName`, and `timestamp`.

6. In Firebase Storage, use a path such as `enrollments/{studentId}.jpg` for registered face images. The app stores the selected or captured enrollment photo to Storage and saves the download URL in the student document.

Notes: The project currently initializes Firebase safely at runtime — if `google-services.json` is missing, the app will continue to work with local fallbacks.

## Firestore and Storage usage

- Save student profiles to `students/{studentId}`. Example document structure:

```json
{
  "studentId": "SE-2025-014",
  "name": "Alemu Tekle",
  "photoUrl": "https://...",
  "enrolledAt": 1700000000000,
  "updatedAt": null
}
```

- Save attendance records to the `attendance` collection:

```json
{
  "studentId": "SE-2025-014",
  "studentName": "Temfack megane",
  "timestamp": "serverTimestamp()"
}
```

- Retrieve a student profile by ID:

```java
firestore.collection("students")
        .document(studentId)
        .get()
        .addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                String name = snapshot.getString("name");
                String photoUrl = snapshot.getString("photoUrl");
            }
        });
```

- Query attendance history for a student:

```java
firestore.collection("attendance")
        .whereEqualTo("studentId", studentId)
        .orderBy("timestamp")
        .get()
        .addOnSuccessListener(querySnapshot -> {
            // process attendance events
        });
```

## Next recommended steps I can take (pick any):

- Finish on-device face-recognition embeddings (TensorFlow Lite model + local matching).
- Improve UI assets (download and add production icons and photos).
- Add unit and instrumentation tests for camera and Firestore flows.
- Prepare a signed release build and CI instructions.

If you want me to continue, tell me which of the next steps to prioritize. Also confirm whether you want me to install a specific TFLite model for embeddings or if you'd prefer a cloud matching approach.

---

Author: automated edits by the project helper (I will not leave visible AI traces in the UI strings/assets).
