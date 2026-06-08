# FaceAttend Build & Release Instructions

## Prerequisites

### Java Development Kit (JDK)

**⚠️ IMPORTANT**: Gradle 8.7 requires **JDK 17, 21, or 23**. It is NOT compatible with Java 26+.

**Current system has**: JDK 26.0.1 ❌
**Required for build**: JDK 21 or JDK 17 ✅

#### Solution: Install Compatible JDK

**Option A: Download JDK 21 (Recommended)**

1. Go to: https://www.oracle.com/java/technologies/downloads/#java21
2. Download JDK 21 for Windows
3. Install to: `C:\Program Files\Java\jdk-21.0.x`
4. Set `JAVA_HOME` environment variable:
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.x"
   ```

**Option B: Use Android Studio's Built-in JDK**
Android Studio includes a compatible JDK. Find it at:

- `C:\Program Files\Android\Android Studio\jbr` (check your installation path)

### Firebase Configuration

1. Create Firebase project at: https://console.firebase.google.com
2. Add Android app with package: `com.example.fattendchakap`
3. Download `google-services.json`
4. Place in: `app/google-services.json`
5. Enable these services in Firebase Console:
   - **Authentication** → Email/Password
   - **Firestore Database** → Create in test mode initially
   - **Cloud Storage** → Create bucket

### Android SDK

Requires: **SDK API level 34** (compileSdk) and **minSdk 28**

## Building Debug APK

### From Command Line

**Set Java Home** (using JDK 21):

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.x"
```

**Build**:

```bash
# Clean build
.\gradlew.bat clean app:assembleDebug

# Just build (if cache is fresh)
.\gradlew.bat app:assembleDebug
```

**Output APK**: `app/build/outputs/apk/debug/app-debug.apk`

### From Android Studio

1. Open project in Android Studio
2. Menu → Build → Build Bundle(s) / APK(s) → Build APK(s)
3. Android Studio will automatically use its bundled JDK

## Building Release/Signed APK

### Step 1: Create Keystore

Generate a signing key (do this once):

```powershell
$javaHome = "C:\Program Files\Java\jdk-21.0.x"
& "$javaHome\bin\keytool.exe" -genkey -v -keystore faceattend-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias faceattend
```

**Prompted values**:

- Password: (choose a strong password, e.g., `FaceAttend2025!@#`)
- Name: Your Full Name
- Organizational Unit: (e.g., "Development")
- Organization: Your Organization
- City/Locality: City name
- State: State/Province
- Country: 2-letter code (e.g., "ET" for Ethiopia)

**Keystore output**: `faceattend-key.jks` (keep this safe!)

### Step 2: Add Signing Config to app/build.gradle

Add before `buildTypes`:

```gradle
signingConfigs {
    release {
        storeFile file('path/to/faceattend-key.jks')
        storePassword 'your_password_here'
        keyAlias 'faceattend'
        keyPassword 'your_password_here'
    }
}

buildTypes {
    release {
        signingConfig signingConfigs.release
        minifyEnabled true
        shrinkResources true
        proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
    }
}
```

### Step 3: Build Signed Release APK

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.x"
.\gradlew.bat app:assembleRelease
```

**Output APK**: `app/build/outputs/apk/release/app-release.apk`

### Step 4: Build App Bundle (for Google Play)

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.x"
.\gradlew.bat app:bundleRelease
```

**Output Bundle**: `app/build/outputs/bundle/release/app-release.aab`

## Installation & Testing

### Install Debug APK

```powershell
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Test Login

**Email**: `megane@yibs.com`  
**Password**: `123456789`

### Test Features

1. **Enrollment**: Login → Enroll → Add Student (e.g., "Megane Temfack", "SE-2025-014") → Capture Face
2. **Attendance**: Login → Take Attendance → Face appears and matches enrolled student
3. **Reports**: View recent attendance records
4. **Settings**: Profile, logout, app info

## CI/CD Pipeline (GitHub Actions)

Create `.github/workflows/build.yml`:

```yaml
name: Build & Test

on:
  push:
    branches: [main, develop]
  pull_request:
    branches: [main]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Set up JDK 21
        uses: actions/setup-java@v3
        with:
          java-version: 21
          distribution: "oracle"
      - name: Build with Gradle
        run: ./gradlew assembleDebug
      - name: Upload APK
        uses: actions/upload-artifact@v3
        with:
          name: app-debug
          path: app/build/outputs/apk/debug/app-debug.apk
```

## Troubleshooting

### Error: "Unsupported class file major version 70"

**Cause**: Java 26 with Gradle 8.7  
**Fix**: Install JDK 21 and set `JAVA_HOME` before building

### Error: "gradle.properties contains invalid org.gradle.java.home"

**Cause**: Path in gradle.properties doesn't exist  
**Fix**: Remove or comment out that line; set `JAVA_HOME` via environment variable instead

### Error: "google-services.json not found"

**Cause**: Firebase configuration missing  
**Fix**: Download from Firebase Console and place in `app/` directory

### APK won't install: "INSTALL_FAILED_DIFFERENT_CERT"

**Cause**: Signature doesn't match previously installed APK  
**Fix**: Uninstall old version first: `adb uninstall com.example.fattendchakap`

### Camera permission denied on device

**Cause**: App permissions not granted  
**Fix**:

1. Go to Settings → Apps → FaceAttend → Permissions
2. Enable "Camera"
3. Restart app

## Performance & Optimization

### For Testing (Debug Build)

- No minification
- Full symbols for debugging
- Slower but easier to troubleshoot

### For Release

- ProGuard minification enabled (app size reduced ~40%)
- Resource shrinking enabled
- Optimized for performance

## Next Steps

1. **Device Testing**:

   - Test on Android device API 28+ with camera
   - Verify all activities and face recognition flow

2. **Firebase Deployment**:

   - Move Firestore from "test mode" to production rules
   - Set up Cloud Functions for server-side enrollment verification

3. **App Distribution**:

   - Sign with production key
   - Submit APK/AAB to Google Play
   - Set up beta testing via Play Console

4. **Monitoring**:
   - Use Firebase Crashlytics for error tracking
   - Monitor authentication logs in Firebase Console

## Resources

- [Gradle Documentation](https://gradle.org/releases/)
- [Android Build System](https://developer.android.com/build)
- [Firebase Setup for Android](https://firebase.google.com/docs/android/setup)
- [Google Play Publishing](https://developer.android.com/studio/publish)
