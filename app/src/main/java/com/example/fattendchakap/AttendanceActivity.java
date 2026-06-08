package com.example.fattendchakap;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.common.util.concurrent.ListenableFuture;
import java.util.concurrent.ExecutionException;

public class AttendanceActivity extends AppCompatActivity {

    private static final String TAG = "FaceAttendCamera";
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 200;

    private PreviewView viewFinderView;
    private TextView modeTitleDisplay;
    private TextView recognitionStatusText;
    private Button cameraShutterBtn;

    private String operatingMode = "ATTENDANCE";
    private String targetStudentName = "";
    private String targetStudentId = "";

    private ImageCapture imageCapture;
    private ProcessCameraProvider cameraProvider;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendace);

        viewFinderView = findViewById(R.id.camera_preview_view);
        modeTitleDisplay = findViewById(R.id.tv_camera_mode_title);
        recognitionStatusText = findViewById(R.id.tv_recognition_status);
        cameraShutterBtn = findViewById(R.id.btn_shutter_capture);

        if (getIntent().hasExtra("MODE")) {
            operatingMode = getIntent().getStringExtra("MODE");
            targetStudentName = getIntent().getStringExtra("STUDENT_NAME");
            targetStudentId = getIntent().getStringExtra("STUDENT_ID");
        }

        // Configure layout visibility based strictly on core operational tracks
        if (operatingMode.equals("ENROLL")) {
            modeTitleDisplay.setText("Registering Face: " + targetStudentName);
            recognitionStatusText.setText("Align face inside preview window");
            cameraShutterBtn.setVisibility(View.VISIBLE);
        } else {
            modeTitleDisplay.setText("Live Attendance Scanning Session");
            recognitionStatusText.setText("Looking for enrolled face profiles...");
            cameraShutterBtn.setVisibility(View.GONE); // Hidden for real-time frame scanning loop
        }

        cameraShutterBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                captureAndSaveFaceTemplate();
            }
        });

        if (isCameraPermissionGranted()) {
            initializeCameraHardwareEngine();
        } else {
            requestCameraPermission();
        }
    }

    private void initializeCameraHardwareEngine() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(viewFinderView.getSurfaceProvider());

                imageCapture = new ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build();

                CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;

                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture);

            } catch (ExecutionException | InterruptedException e) {
                Log.e(TAG, "Failed binding CameraX use cases framework", e);
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void captureAndSaveFaceTemplate() {
        if (imageCapture == null) return;
        recognitionStatusText.setText("Processing Vector Landmarks...");
        Toast.makeText(this, "Snapshot captured for: " + targetStudentName, Toast.LENGTH_SHORT).show();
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
}