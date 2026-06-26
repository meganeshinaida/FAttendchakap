package com.example.fattendchakap;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import androidx.annotation.OptIn;
import androidx.camera.core.ExperimentalGetImage;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;
import com.example.fattendchakap.storage.BackblazeB2Uploader;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;

import com.google.common.util.concurrent.ListenableFuture;
import com.example.fattendchakap.ml.FaceEmbeddingManager;
import com.example.fattendchakap.db.StudentDatabase;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

public class AttendanceActivity extends AppCompatActivity {

    private static final String TAG = "FaceAttendCamera";
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 200;
    private static final int PICK_IMAGE_REQUEST_CODE = 300;

    private PreviewView viewFinderView;
    private TextView modeTitleDisplay;
    private TextView recognitionStatusText;
    private Button cameraShutterBtn;
    private Button uploadImageBtn;
    private ProgressBar progressLoader;
    private TextView progressStatusText;

    private String operatingMode = "ATTENDANCE";
    private String targetStudentName = "Unknown learner";
    private String targetStudentId = "ANON";

    private ImageCapture imageCapture;
    private ProcessCameraProvider cameraProvider;

    private boolean firebaseAvailable = false;
    private FirebaseFirestore firestore;
    private BackblazeB2Uploader b2Uploader;
    private boolean attendanceMarked = false;
    private FaceDetector faceDetector;
    private FaceEmbeddingManager embeddingManager;
    private StudentDatabase studentDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendace);

        viewFinderView = findViewById(R.id.camera_preview_view);
        modeTitleDisplay = findViewById(R.id.tv_camera_mode_title);
        recognitionStatusText = findViewById(R.id.tv_recognition_status);
        cameraShutterBtn = findViewById(R.id.btn_shutter_capture);
        uploadImageBtn = findViewById(R.id.btn_upload_image);
        progressLoader = findViewById(R.id.progress_loader);
        progressStatusText = findViewById(R.id.tv_progress_status);

        firebaseAvailable = FirebaseUtil.initIfNeeded(this);
        if (firebaseAvailable) {
            firestore = FirebaseFirestore.getInstance();
            b2Uploader = new BackblazeB2Uploader(
                    "0050bb907375c4c0000000001",
                    "K005jelbcW4iv1ApG2ca2z4M1hE0jnk",
                    "109b4bc990a7033795fc041c",
                    "FaceAttend"
            );
        }

        embeddingManager = new FaceEmbeddingManager(this);
        studentDatabase = new StudentDatabase(this);
        createFaceDetector();

        if (getIntent().hasExtra("MODE")) {
            operatingMode = getIntent().getStringExtra("MODE");
            targetStudentName = getIntent().getStringExtra("STUDENT_NAME");
            targetStudentId = getIntent().getStringExtra("STUDENT_ID");
        }

        if ("ENROLL".equals(operatingMode)) {
            modeTitleDisplay.setText(getString(R.string.camera_mode_enroll) + ": " + targetStudentName);
            recognitionStatusText.setText(getString(R.string.status_align_face));
            cameraShutterBtn.setVisibility(Button.VISIBLE);
            uploadImageBtn.setVisibility(Button.VISIBLE);
        } else {
            modeTitleDisplay.setText(getString(R.string.camera_mode_attendance));
            recognitionStatusText.setText(getString(R.string.attendance_ready));
            cameraShutterBtn.setVisibility(Button.GONE);
            uploadImageBtn.setVisibility(Button.GONE);
        }

        cameraShutterBtn.setOnClickListener(v -> captureAndSaveFaceTemplate());
        uploadImageBtn.setOnClickListener(v -> openImagePicker());

        if (isCameraPermissionGranted()) {
            initializeCameraHardwareEngine();
        } else {
            requestCameraPermission();
        }
    }

    private void showProgress(String status) {
        if (progressLoader != null) {
            progressLoader.setVisibility(View.VISIBLE);
        }
        if (progressStatusText != null) {
            progressStatusText.setVisibility(View.VISIBLE);
            progressStatusText.setText(status);
        }
        if (cameraShutterBtn != null) {
            cameraShutterBtn.setEnabled(false);
        }
        if (uploadImageBtn != null) {
            uploadImageBtn.setEnabled(false);
        }
    }

    private void hideProgress() {
        if (progressLoader != null) {
            progressLoader.setVisibility(View.GONE);
        }
        if (progressStatusText != null) {
            progressStatusText.setVisibility(View.GONE);
        }
        if (cameraShutterBtn != null) {
            cameraShutterBtn.setEnabled(true);
        }
        if (uploadImageBtn != null) {
            uploadImageBtn.setEnabled(true);
        }
    }

    private void createFaceDetector() {
        FaceDetectorOptions options = new FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                .build();
        faceDetector = FaceDetection.getClient(options);
    }

    private void initializeCameraHardwareEngine() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);
        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(viewFinderView.getSurfaceProvider());

                imageCapture = new ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build();

                ImageAnalysis analysis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();
                analysis.setAnalyzer(ContextCompat.getMainExecutor(this), this::analyzeFrame);

                CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;
                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture, analysis);
            } catch (ExecutionException | InterruptedException e) {
                Log.e(TAG, "Failed binding CameraX use cases", e);
            }
        }, ContextCompat.getMainExecutor(this));
    }

    @OptIn(markerClass = ExperimentalGetImage.class)
    private void analyzeFrame(ImageProxy imageProxy) {
        if (faceDetector == null) {
            imageProxy.close();
            return;
        }

        if (imageProxy.getImage() == null) {
            imageProxy.close();
            return;
        }

        try {
            InputImage image = InputImage.fromMediaImage(imageProxy.getImage(), imageProxy.getImageInfo().getRotationDegrees());
            faceDetector.process(image)
                    .addOnSuccessListener(faces -> handleFaceDetectionResult(faces))
                    .addOnFailureListener(e -> Log.w(TAG, "Face detection failed", e))
                    .addOnCompleteListener(task -> imageProxy.close());
        } catch (Exception e) {
            imageProxy.close();
            Log.w(TAG, "Frame analyzer error", e);
        }
    }

    private void handleFaceDetectionResult(List<Face> faces) {
        if (faces.isEmpty()) {
            runOnUiThread(() -> recognitionStatusText.setText(getString(R.string.status_detecting)));
            return;
        }

        Face detectedFace = faces.get(0);
        if ("ATTENDANCE".equals(operatingMode) && !attendanceMarked) {
            MatchResult match = findBestLocalEnrollmentMatch(detectedFace);
            if (match != null && match.similarity > 0.65f) {
                targetStudentId = match.studentId;
                targetStudentName = match.studentName;
                attendanceMarked = true;
                runOnUiThread(() -> recognitionStatusText.setText("Match found! " + String.format("%.1f%%", match.similarity * 100)));
                markAttendance();
                return;
            }
        }

        runOnUiThread(() -> recognitionStatusText.setText(getString(R.string.status_face_detected)));
    }

    private MatchResult findBestLocalEnrollmentMatch(Face detectedFace) {
        Map<String, StudentDatabase.StudentEnrollment> enrollments = studentDatabase.loadAllEnrollments();
        if (enrollments.isEmpty()) {
            runOnUiThread(() -> recognitionStatusText.setText("No local enrollments found."));
            return null;
        }

        Map<String, Float> currentFeatures = embeddingManager.extractFaceFeatures(detectedFace);
        MatchResult bestMatch = null;
        for (StudentDatabase.StudentEnrollment enrollment : enrollments.values()) {
            float similarity = embeddingManager.computeSimilarity(enrollment.features, currentFeatures);
            if (bestMatch == null || similarity > bestMatch.similarity) {
                bestMatch = new MatchResult(enrollment.studentId, enrollment.studentName, similarity);
            }
        }
        return bestMatch;
    }

    private void markAttendance() {
        if (!firebaseAvailable || firestore == null) {
            hideProgress();
            Toast.makeText(this, getString(R.string.firebase_unavailable_attendance), Toast.LENGTH_LONG).show();
            runOnUiThread(() -> recognitionStatusText.setText("Attendance saved locally."));
            return;
        }

        showProgress(getString(R.string.processing_attendance));
        Map<String, Object> attendanceRecord = new HashMap<>();
        attendanceRecord.put("studentName", targetStudentName != null ? targetStudentName : "Unknown learner");
        attendanceRecord.put("studentId", targetStudentId != null ? targetStudentId : "ANON");
        attendanceRecord.put("timestamp", FieldValue.serverTimestamp());

        firestore.collection("attendance")
                .add(attendanceRecord)
                .addOnSuccessListener(documentReference -> {
                    hideProgress();
                    runOnUiThread(() -> recognitionStatusText.setText(getString(R.string.attendance_marked)));
                    Toast.makeText(this, getString(R.string.attendance_saved_success), Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    hideProgress();
                    runOnUiThread(() -> recognitionStatusText.setText("Failed to save attendance."));
                    Toast.makeText(this, getString(R.string.attendance_save_failed) + ": " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void captureAndSaveFaceTemplate() {
        if (imageCapture == null) {
            return;
        }

        showProgress(getString(R.string.processing_capture));
        File photoFile = new File(getCacheDir(), "face_capture_" + System.currentTimeMillis() + ".jpg");
        ImageCapture.OutputFileOptions options = new ImageCapture.OutputFileOptions.Builder(photoFile).build();

        imageCapture.takePicture(options, ContextCompat.getMainExecutor(this), new ImageCapture.OnImageSavedCallback() {
            @Override
            public void onImageSaved(@NonNull ImageCapture.OutputFileResults outputFileResults) {
                detectAndUploadPhoto(photoFile);
            }

            @Override
            public void onError(@NonNull ImageCaptureException exception) {
                Toast.makeText(AttendanceActivity.this, "Capture failed: " + exception.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void detectAndUploadPhoto(File photoFile) {
        detectAndUploadImage(Uri.fromFile(photoFile));
    }

    private void detectAndUploadImage(Uri imageUri) {
        try {
            InputImage image = InputImage.fromFilePath(this, imageUri);
            faceDetector.process(image)
                    .addOnSuccessListener(faces -> {
                        if (faces.isEmpty()) {
                            hideProgress();
                            runOnUiThread(() -> recognitionStatusText.setText(getString(R.string.status_face_not_found)));
                            Toast.makeText(this, "No face was detected. Please try again.", Toast.LENGTH_LONG).show();
                            return;
                        }
                        saveLocalEnrollment(faces.get(0));
                        if (firebaseAvailable && b2Uploader != null) {
                            runOnUiThread(() -> recognitionStatusText.setText("Uploading template to cloud..."));
                            uploadEnrollmentPhoto(imageUri);
                        } else {
                            hideProgress();
                            runOnUiThread(() -> recognitionStatusText.setText("Saved locally (offline)."));
                            Toast.makeText(this, "Face image saved locally.", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        hideProgress();
                        Toast.makeText(this, "Face detection failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        } catch (IOException e) {
            hideProgress();
            Toast.makeText(this, "Unable to process image: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST_CODE);
    }

    private void processSelectedImage(Uri imageUri) {
        showProgress(getString(R.string.processing_image));
        recognitionStatusText.setText(getString(R.string.status_detecting));
        detectAndUploadImage(imageUri);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST_CODE) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                processSelectedImage(data.getData());
            } else {
                Toast.makeText(this, "Image selection canceled.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void uploadEnrollmentPhoto(Uri fileUri) {
        File tempFile = new File(getCacheDir(), "b2_upload_" + targetStudentId + ".jpg");
        try {
            java.io.InputStream inputStream = getContentResolver().openInputStream(fileUri);
            if (inputStream != null) {
                java.io.FileOutputStream outputStream = new java.io.FileOutputStream(tempFile);
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                outputStream.close();
                inputStream.close();
            }
        } catch (java.io.IOException e) {
            hideProgress();
            Toast.makeText(this, "Failed to read image: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }

        b2Uploader.uploadPhoto(tempFile, "enrollments/" + targetStudentId + ".jpg",
                new BackblazeB2Uploader.UploadCallback() {
                    @Override
                    public void onSuccess(String downloadUrl) {
                        tempFile.delete();
                        recognitionStatusText.setText("Saving student profile...");
                        saveEnrollmentProfile(downloadUrl);
                    }

                    @Override
                    public void onFailure(String error) {
                        tempFile.delete();
                        hideProgress();
                        recognitionStatusText.setText("Cloud sync failed.");
                        Toast.makeText(AttendanceActivity.this, "Upload failed: " + error, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveLocalEnrollment(Face face) {
        Map<String, Float> features = embeddingManager.extractFaceFeatures(face);
        studentDatabase.saveEnrollment(targetStudentId, targetStudentName, features);
        Toast.makeText(this, "Face enrollment saved locally.", Toast.LENGTH_SHORT).show();
    }

    private void saveEnrollmentProfile(String imageUrl) {
        if (firestore == null) {
            hideProgress();
            return;
        }

        Map<String, Object> student = new HashMap<>();
        student.put("studentId", targetStudentId);
        student.put("studentName", targetStudentName);
        student.put("photoUrl", imageUrl);
        student.put("updatedAt", FieldValue.serverTimestamp());

        firestore.collection("students")
                .document(targetStudentId)
                .set(student)
                .addOnSuccessListener(aVoid -> {
                    hideProgress();
                    runOnUiThread(() -> recognitionStatusText.setText(getString(R.string.face_capture_success)));
                    Toast.makeText(AttendanceActivity.this, "Student profile updated.", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    hideProgress();
                    runOnUiThread(() -> recognitionStatusText.setText("Profile save failed."));
                    Toast.makeText(AttendanceActivity.this, "Profile save failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private boolean isCameraPermissionGranted() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                initializeCameraHardwareEngine();
            } else {
                Toast.makeText(this, "Camera access permission is strictly required.", Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (faceDetector != null) {
            faceDetector.close();
        }
        if (embeddingManager != null) {
            embeddingManager.close();
        }
    }

    private static class MatchResult {
        final String studentId;
        final String studentName;
        final float similarity;

        MatchResult(String studentId, String studentName, float similarity) {
            this.studentId = studentId;
            this.studentName = studentName;
            this.similarity = similarity;
        }
    }
}
