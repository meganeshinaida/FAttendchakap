# AGENTS.md

## Build environment

- **Gradle 8.7** requires JDK 17 or 21. The system has JDK 26 which **will fail** with "Unsupported class file major version 70". Always set `JAVA_HOME` before any gradlew command.
- Single module `:app` (AGP 8.5.0), Java only, source/target compatibility 1.8.
- `google-services.json` is already in the repo at `app/google-services.json` (tracked by git, real Firebase project).
- Debug APK: `.\gradlew.bat app:assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`

## Architecture

- **No Jetpack Navigation, No ViewModels, No DI.** 7 plain Activities with explicit `startActivity` intents. Splash → Login → Dashboard (hub) → Enrollment / Attendance / AttendanceReport / Settings.
- Firebase initialized safely at runtime via `FirebaseUtil.initIfNeeded()` — app works with local fallbacks if Firebase unavailable.
- **Face recognition**: ML Kit face detection, feature comparison via `FaceEmbeddingManager.computeSimilarity()` (not TFLite embeddings). Threshold ≥ 0.65 for a match.
- **Local storage**: `StudentDatabase` backed by SharedPreferences (offline-capable). Firebase Firestore/Storage used when available.
- Subpackage conventions: `ml/` for ML code, `db/` for database code.

## Testing

- Unit tests: JUnit 4 in `app/src/test/java/`. Instrumentation: AndroidJUnit4 + Espresso in `app/src/androidTest/java/`.
- All existing tests are **placeholder stubs** — they pass trivially. Real assertions need to be written.
- No test runner command — tests execute via Gradle: `.\gradlew.bat app:testDebugUnitTest` or `.\gradlew.bat app:connectedDebugAndroidTest`.

## Key constraints

- Java 8 language level (no lambdas beyond what Java 8 provides, no records, no Java 9+ APIs).
- No Kotlin, no coroutines, no Room, no Hilt/Dagger.
- CameraX + ML Kit face detection in `AttendanceActivity`.
- Test login: `megane@yibs.com` / `123456789` (Firebase Auth or local fallback).
