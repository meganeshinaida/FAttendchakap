package com.example.fattendchakap;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.view.PreviewView;

public class AttendanceActivity  extends AppCompatActivity{
    private PreviewView viewFinderView;
    private TextView modeTitleDisplay;
    private TextView recognitionStatusText;
    private Button cameraShutterBtn;

    private String operatingMode = "ATTENDANCE";
    private String targetStudentName = "";
    private String targetStudentId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendace);

        viewFinderView = findViewById(R.id.camera_preview_view);
        modeTitleDisplay = findViewById(R.id.tv_camera_mode_title);
        recognitionStatusText = findViewById(R.id.tv_recognition_status);
        cameraShutterBtn = findViewById(R.id.btn_shutter_capture);

        // Read intent configuration packet arguments passed down from the forms
        if (getIntent().hasExtra("MODE")) {
            operatingMode = getIntent().getStringExtra("MODE");
            targetStudentName = getIntent().getStringExtra("STUDENT_NAME");
            targetStudentId = getIntent().getStringExtra("STUDENT_ID");
        }

        // Configure layout appearance based on the active mode
        if (operatingMode.equals("ENROLL")) {
            modeTitleDisplay.setText("Registering Face: " + targetStudentName);
            recognitionStatusText.setText("Align face inside preview window");
            cameraShutterBtn.setVisibility(View.VISIBLE); // Show shutter button
        } else {
            modeTitleDisplay.setText("Live Attendance Scanning Session");
            recognitionStatusText.setText("Looking for enrolled face profiles...");
            cameraShutterBtn.setVisibility(View.GONE); // Hide button for auto-scanning [cite: 416]
        }

        // Trigger safe device hardware permission binding routines
        initializeCameraHardwareEngine();
    }

    private void initializeCameraHardwareEngine() {
        // Temporary placeholder to verify the layout inflates cleanly
        Toast.makeText(this, "Camera View Engine Booted successfully in " + operatingMode + " mode!", Toast.LENGTH_SHORT).show();

        // TODO: Next step is to hook up the CameraX lifecycle providers
        // and connect the ML Kit face detector inside an analysis analyzer thread.
    }
}
