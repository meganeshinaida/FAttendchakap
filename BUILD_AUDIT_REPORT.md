# Build Audit Report

Date: 2026-06-09

## Build Status

Debug APK build now succeeds when Gradle is run with Android Studio's bundled JDK 17:

```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat assembleDebug --no-daemon --console=plain --stacktrace
```

Output verified: `BUILD SUCCESSFUL`.

Important local setup note: the system `java` points to Java 26. Gradle 8.7/Android Gradle Plugin 8.5 cannot run with that JDK and fails with `Unsupported class file major version 70`. In Android Studio, set the Gradle JDK to the embedded JDK 17.

## Issues Found And Fixed

1. Invalid Java runtime for Gradle
   - Problem: command line Java is `26.0.1`, which Gradle 8.7 does not support.
   - Fix/workaround: verified the build using Android Studio's bundled JDK 17.
   - User action: configure Android Studio Gradle JDK to `C:\Program Files\Android\Android Studio\jbr`.

2. Invalid vector drawable
   - File: `app/src/main/res/drawable/ic_face_icon.xml`
   - Problem: used SVG-only `<circle>` attributes (`cx`, `cy`, `r`) inside an Android vector drawable.
   - Fix: replaced the invalid circles with Android vector `<path>` data.

3. Bad `ListenableFuture` import in attendance camera
   - File: `app/src/main/java/com/example/fattendchakap/AttendanceActivity.java`
   - Problem: the file imported a relocated internal Crashlytics Guava class and also tried to import normal Guava, causing IDE red lines and compile risk.
   - Fix: removed the internal Firebase/Crashlytics import and added the proper Android Guava dependency.

4. Wrong Firebase build dependency
   - File: `app/build.gradle`
   - Problem: `firebase-crashlytics-buildtools` was used as an app runtime dependency. That is build tooling, not needed by the app, and it exposed misleading internal classes.
   - Fix: removed that dependency.

5. Firebase BoM version ambiguity
   - File: `app/build.gradle`
   - Problem: the file had duplicate Firebase BoM declarations in different versions.
   - Fix: kept one Firebase BoM: `com.google.firebase:firebase-bom:34.14.0`.

6. Java 10 syntax in Java 8 project
   - File: `app/src/main/java/com/example/fattendchakap/AttendanceReportActivity.java`
   - Problem: used `var`, but the project compiles Java 8 source.
   - Fix: replaced it with `QueryDocumentSnapshot`.

7. UTF-8 BOM characters in Java files
   - Problem: several Java files started with a BOM character, which `javac` reported as `illegal character: '\ufeff'`.
   - Fix: rewrote Java sources as UTF-8 without BOM.

8. Enrollment did not save usable local face data
   - File: `app/src/main/java/com/example/fattendchakap/AttendanceActivity.java`
   - Problem: enrollment uploaded a photo, then tried to read `temp_face.jpg`, which was never created.
   - Fix: local enrollment now saves features from the face that ML Kit detected in the captured photo.

9. Attendance scan could not match normal enrollments
   - Files:
     - `app/src/main/java/com/example/fattendchakap/AttendanceActivity.java`
     - `app/src/main/java/com/example/fattendchakap/db/StudentDatabase.java`
   - Problem: Dashboard opens attendance mode without a student id, but attendance matching looked only for `ANON`.
   - Fix: attendance now loads all locally enrolled students, selects the best local match, and records that student's id/name.

10. Local enrollment storage was fragile
    - File: `app/src/main/java/com/example/fattendchakap/db/StudentDatabase.java`
    - Problem: malformed stored float values could crash parsing, and student names were not persisted locally.
    - Fix: added safer parsing, local student names, and `loadAllEnrollments()`.

## Firebase Audit

The `google-services.json` file is in the correct module location: `app/google-services.json`.

The JSON package name matches the Gradle application id:

- JSON package: `com.example.fattendchakap`
- Gradle `applicationId`: `com.example.fattendchakap`

The Google Services plugin is applied in the app module, and `processDebugGoogleServices` completed successfully during the verified build.

Remaining Firebase checks must be done in the Firebase console:

- Firebase Authentication must have Email/Password sign-in enabled.
- Firestore must exist and allow authenticated writes/reads for `students` and `attendance`.
- Firebase Storage must exist and allow enrollment image uploads to `enrollments/{studentId}.jpg`.
- If rules require authentication, the user must be logged in before enrollment/attendance writes.

Data model note: enrollment currently writes `name` first in `EnrollmentActivity`, then later writes `studentName` in `AttendanceActivity`. This builds now, but the app should standardize to one field name later.

## TensorFlow / ML Kit Audit

The app currently depends on TensorFlow Lite:

- `org.tensorflow:tensorflow-lite:2.12.0`
- `org.tensorflow:tensorflow-lite-support:0.4.3`

But the current Java code does not load a `.tflite` model and does not create a TensorFlow Lite `Interpreter`. Face logic is currently ML Kit face detection plus hand-built features from face angles, eye probabilities, smile probability, and bounding box values.

That means TensorFlow Lite does not currently need configuration to make the app build. For real face recognition, the app would need:

- a face embedding `.tflite` model in `app/src/main/assets/`;
- asset packaging if needed;
- image preprocessing code;
- a TensorFlow Lite `Interpreter`;
- normalized embedding comparison instead of the current simple ML Kit metadata comparison.

The current matching is enough for a prototype build, but it is not reliable biometric face recognition.

## Verification

Verified command:

```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat assembleDebug --no-daemon --console=plain --stacktrace
```

Result: `BUILD SUCCESSFUL`.
