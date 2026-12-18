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
FaceAttend Chakap – Android Face Recognition Attendance System

FaceAttend Chakap is a Java-based Android application developed to automate classroom attendance using facial detection and face-based student identification.

The project was developed as part of the Mobile Development course for the BTech Software Engineering class at Yaoundé International Business School (YIBS).

The application provides a digital approach to classroom attendance management. It allows students to be enrolled, captures and processes faces through a mobile device camera, identifies enrolled students through face matching, and records attendance automatically.

About the Project

Traditional classroom attendance methods often involve manually calling student names or signing attendance sheets. These approaches can be time-consuming and may lead to errors.

FaceAttend Chakap explores how mobile application development and computer vision can be combined to improve this process.

The application integrates Android CameraX, Google ML Kit, facial feature processing, and cloud services to support student enrollment and attendance tracking.

Features

1. Authentication

- Login interface for authorized users.
- Firebase Authentication integration.
- Session logout functionality.

2. Student Enrollment

- Register students using their student ID and full name.
- Capture student face images using the device camera.
- Upload an existing image from the device gallery.
- Detect faces before saving enrollment information.
- Store extracted facial attributes locally.
- Save student profiles in Cloud Firestore.

3. Face Recognition and Attendance

- Real-time camera preview using CameraX.
- Face detection using Google ML Kit.
- Facial feature extraction and comparison.
- Matching against previously enrolled students.
- Automatic attendance recording when a sufficiently close match is found.
- Attendance status feedback during scanning.

4. Attendance Reports

- Retrieve attendance records from Cloud Firestore.
- Display student names and identification numbers.
- Display attendance dates and timestamps.
- View recent attendance history.

5. Settings

- Logout functionality.
- Application information.
- Password management information through Firebase Authentication.

Technologies Used

Technology| Application
Java| Native Android development
XML| User interface design
Android Studio| Development environment
CameraX| Camera preview and image capture
Google ML Kit| Face detection and facial attribute extraction
TensorFlow Lite| Machine learning library included in the project dependencies
Firebase Authentication| User authentication
Cloud Firestore| Student profiles and attendance records
Backblaze B2| Cloud image storage
SharedPreferences| Local storage of student enrollment features
OkHttp| HTTP communication with Backblaze B2
Gson| JSON serialization and deserialization

Application Workflow

The application follows an enrollment-to-attendance workflow.

Student Enrollment

1. The administrator accesses the enrollment module.
2. Student information, including the student ID and full name, is provided.
3. The application opens the camera interface.
4. The administrator captures a face or selects an existing image.
5. ML Kit detects the face in the selected image.
6. Facial attributes are extracted and stored locally for subsequent matching.
7. Student information is synchronized with Firebase, while the enrollment image is uploaded to Backblaze B2 when cloud services are available.

Attendance Recording

1. The administrator opens the attendance module.
2. CameraX initializes the camera and displays a live preview.
3. ML Kit continuously processes camera frames to detect faces.
4. When a face is detected, its facial attributes are extracted.
5. The extracted attributes are compared against locally enrolled student records.
6. If the similarity score exceeds the configured matching threshold, the corresponding student is identified.
7. The attendance record is submitted to Cloud Firestore with the student's ID, name, and server timestamp.

Application Architecture

The application is organized into activities, machine-learning utilities, local data management, and cloud-storage components.

Main Application Components

Component| Responsibility
"SplashActivity"| Application launch screen
"LoginActivity"| User authentication
"DashboardActivity"| Navigation to application modules
"EnrollmentActivity"| Student registration
"AttendanceActivity"| Camera processing, face matching, and attendance recording
"AttendanceReportActivity"| Attendance history and reporting
"SettingsActivity"| Application settings and logout
"FirebaseUtil"| Firebase initialization

Supporting Packages

- "ml/FaceEmbeddingManager.java" – Handles facial attribute extraction and similarity calculations.
- "db/StudentDatabase.java" – Manages locally stored student enrollment features using SharedPreferences.
- "storage/BackblazeB2Uploader.java" – Handles authentication and image uploads to Backblaze B2.

Project Structure

FAttendchakap/
│
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/example/fattendchakap/
│           │       ├── SplashActivity.java
│           │       ├── LoginActivity.java
│           │       ├── DashboardActivity.java
│           │       ├── EnrollmentActivity.java
│           │       ├── AttendanceActivity.java
│           │       ├── AttendanceReportActivity.java
│           │       ├── SettingsActivity.java
│           │       ├── FirebaseUtil.java
│           │       │
│           │       ├── ml/
│           │       │   └── FaceEmbeddingManager.java
│           │       │
│           │       ├── db/
│           │       │   └── StudentDatabase.java
│           │       │
│           │       └── storage/
│           │           └── BackblazeB2Uploader.java
│           │
│           ├── res/
│           │   ├── layout/
│           │   ├── drawable/
│           │   └── values/
│           │
│           └── AndroidManifest.xml
│
├── gradle/
│   └── libs.versions.toml
│
├── build.gradle
├── settings.gradle
├── gradlew
├── gradlew.bat
└── README.md

The structure highlights the main source files and directories; additional resources and configuration files are omitted for readability.

Database and Cloud Storage

Cloud Firestore

The application uses Cloud Firestore to manage student information and attendance records.

Students collection

Stores registered student profiles.

Example:

{
  "studentId": "SE-2025-014",
  "name": "Student Name",
  "photoUrl": "https://example.com/face.jpg",
  "enrolledAt": 1700000000000
}

Attendance collection

Stores attendance events.

Example:

{
  "studentId": "SE-2025-014",
  "studentName": "Student Name",
  "timestamp": "Firestore server timestamp"
}

Local Storage

Android SharedPreferences is used to persist locally enrolled student facial attributes and student names.

This allows the attendance matching process to access enrollment information directly from the device.

Backblaze B2

Backblaze B2 provides cloud storage for student enrollment images.

The application uses an HTTP-based upload implementation with OkHttp to communicate with the Backblaze B2 API.

Getting Started

Prerequisites

- Android Studio.
- JDK 17 or a JDK compatible with the project's Gradle configuration.
- Android device or emulator.
- Internet connection for cloud-based functionality.
- Firebase project.
- Backblaze B2 storage bucket.

Installation

1. Clone the repository

git clone https://github.com/meganeshinaida/FAttendchakap.git

2. Open the project

Open the cloned project in Android Studio and allow Gradle to synchronize the dependencies.

3. Configure Firebase

- Create a project in the "Firebase Console" (https://console.firebase.google.com/).
- Register an Android application with the package name:

com.example.fattendchakap

- Download "google-services.json".
- Place the file inside the "app/" directory.
- Enable Email/Password Authentication and Cloud Firestore.

4. Configure Backblaze B2

Create a Backblaze B2 bucket and configure the application's storage integration with the appropriate bucket details and credentials.

For security, credentials should be supplied through a secure configuration mechanism rather than committed directly to source control.

5. Run the application

Connect an Android device or start an emulator, then build and run the application from Android Studio.

Android Configuration

Configuration| Value
Application ID| "com.example.fattendchakap"
Minimum SDK| 28
Compile SDK| 34
Target SDK| 34
Version| 1.0
Language| Java

Learning Outcomes

Developing FaceAttend Chakap provided practical experience in:

- Native Android development using Java.
- Designing mobile interfaces using XML.
- Working with Android camera APIs and CameraX.
- Integrating Google ML Kit for computer vision.
- Exploring facial feature extraction and similarity matching.
- Integrating Firebase Authentication and Cloud Firestore.
- Implementing cloud image uploads using Backblaze B2.
- Managing local and cloud-based application data.
- Applying software engineering concepts to a real classroom problem.

Project Information

Detail| Description
Project Name| FaceAttend Chakap
Project Type| Android Mobile Application
Academic Programme| BTech Software Engineering
Institution| Yaoundé International Business School (YIBS)
Course| Mobile Development
Platform| Android
Programming Language| Java
Status| Completed

Author

Megane Shinaïda

BTech Software Engineering
Yaoundé International Business School (YIBS)

Repository: "FAttendchakap on GitHub" (https://github.com/meganeshinaida/FAttendchakap)

---

Built as an academic project to explore the application of mobile development and computer vision in classroom attendance management.
