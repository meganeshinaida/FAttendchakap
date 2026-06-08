package com.example.fattendchakap;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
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

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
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

    private PreviewView viewFinderView;
    private TextView modeTitleDisplay;
    private TextView recognitionStatusText;
    private Button cameraShutterBtn;

    private String operatingMode = "ATTENDANCE";
    private String targetStudentName = "Unknown learner";
    private String targetStudentId = "ANON";

    private ImageCapture imageCapture;
    private ProcessCameraProvider cameraProvider;

    private boolean firebaseAvailable = false;
    private FirebaseFirestore firestore;
    private FirebaseStorage storage;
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

        firebaseAvailable = FirebaseUtil.initIfNeeded(this);
        if (firebaseAvailable) {
            firestore = FirebaseFirestore.getInstance();
            storage = FirebaseStorage.getInstance();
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
        } else {
            modeTitleDisplay.setText(getString(R.string.camera_mode_attendance));
            recognitionStatusText.setText(getString(R.string.attendance_ready));
            cameraShutterBtn.setVisibility(Button.GONE);
        }

        cameraShutterBtn.setOnClickListener(v -> captureAndSaveFaceTemplate());

        if (isCameraPermissionGranted()) {
            initializeCameraHardwareEngine();
        } else {
            requestCameraPermission();
        }
    }

    private void createFaceDetector() {
        FaceDetectorOptions options = new FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setContourMode(FaceDetectorOptions.CONTOUR_MODE_NONE)
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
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

        if (faces.size() > 0) {
            Face detectedFace = faces.get(0);
            Map<String, Float> enrolledFeatures = studentDatabase.loadEnrollment(targetStudentId);
            
            if (enrolledFeatures != null && "ATTENDANCE".equals(operatingMode)) {
                Map<String, Float> currentFeatures = embeddingManager.extractFaceFeatures(detectedFace);
                float similarity = embeddingManager.computeSimilarity(enrolledFeatures, currentFeatures);
                
                if (similarity > 0.65f && !attendanceMarked) {
                    runOnUiThread(() -> recognitionStatusText.setText("Match found! " + String.format("%.1f%%", similarity * 100)));
                    attendanceMarked = true;
                    markAttendance();
                }
            }
        }
        
        runOnUiThread(() -> recognitionStatusText.setText(getString(R.string.status_face_detected)));
    }

    private void markAttendance() {
        runOnUiThread(() -> recognitionStatusText.setText(getString(R.string.attendance_marked)));
        if (!firebaseAvailable || firestore == null) {
            Toast.makeText(this, "Attendance captured locally.", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> attendanceRecord = new HashMap<>();
        attendanceRecord.put("studentName", targetStudentName != null ? targetStudentName : "Unknown learner");
        attendanceRecord.put("studentId", targetStudentId != null ? targetStudentId : "ANON");
        attendanceRecord.put("timestamp", FieldValue.serverTimestamp());

        firestore.collection("attendance")
                .add(attendanceRecord)
                .addOnSuccessListener(documentReference -> Toast.makeText(this, "Attendance record saved.", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Unable to save attendance: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void captureAndSaveFaceTemplate() {
        if (imageCapture == null) {
            return;
        }

        recognitionStatusText.setText("Processing capture...");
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
        try {
            InputImage image = InputImage.fromFilePath(this, Uri.fromFile(photoFile));
            faceDetector.process(image)
                    .addOnSuccessListener(faces -> {
                        if (faces.isEmpty()) {
                            runOnUiThread(() -> recognitionStatusText.setText(getString(R.string.status_face_not_found)));
                            Toast.makeText(this, "No face was detected. Please try again.", Toast.LENGTH_LONG).show();
                            return;
                        }
                        runOnUiThread(() -> recognitionStatusText.setText(getString(R.string.face_capture_success)));
                        if (firebaseAvailable && storage != null) {
                            uploadEnrollmentPhoto(photoFile);
                        } else {
                            Toast.makeText(this, "Face image saved locally.", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Face detection failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
        } catch (IOException e) {
            Toast.makeText(this, "Unable to process photo: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void uploadEnrollmentPhoto(File photoFile) {
        Uri fileUri = Uri.fromFile(photoFile);
        StorageReference reference = storage.getReference().child("enrollments/" + targetStudentId + ".jpg");
        reference.putFile(fileUri)
                .addOnSuccessListener(taskSnapshot -> reference.getDownloadUrl().addOnSuccessListener(uri -> saveEnrollmentProfile(uri.toString())))
                .addOnFailureListener(e -> Toast.makeText(AttendanceActivity.this, "Upload failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void saveEnrollmentProfile(String imageUrl) {
        // Extract embedding from the captured face and save locally
        if (faceDetector != null) {
            try {
                File photoFile = new File(getCacheDir(), "temp_face.jpg");
                InputImage image = InputImage.fromFilePath(this, Uri.fromFile(photoFile));
                faceDetector.process(image)
                        .addOnSuccessListener(faces -> {
                            if (!faces.isEmpty()) {
                                Face face = faces.get(0);
                                Map<String, Float> features = embeddingManager.extractFaceFeatures(face);
                                studentDatabase.saveEnrollment(targetStudentId, features);
                                Toast.makeText(this, "Face enrollment saved locally.", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .addOnFailureListener(e -> Toast.makeText(this, "Embedding extraction failed.", Toast.LENGTH_SHORT).show());
            } catch (IOException e) {
                Log.e(TAG, "Failed to extract embedding", e);
            }
        }
        
        if (firestore == null) {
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
                .addOnSuccessListener(aVoid -> Toast.makeText(AttendanceActivity.this, "Student profile updated.", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(AttendanceActivity.this, "Profile save failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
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
}
