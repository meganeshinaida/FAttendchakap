package com.example.fattendchakap;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EnrollmentActivity extends AppCompatActivity {

    private EditText studentIdInput;
    private EditText studentNameInput;
    private Button nextCaptureBtn;
    private TextView backBtn;
    private ProgressBar enrollProgress;

    private boolean firebaseAvailable = false;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_enrollement);

        firebaseAvailable = FirebaseUtil.initIfNeeded(this);
        if (firebaseAvailable) {
            firestore = FirebaseFirestore.getInstance();
        }

        studentIdInput = findViewById(R.id.et_student_id);
        studentNameInput = findViewById(R.id.et_student_name);
        nextCaptureBtn = findViewById(R.id.btn_next_capture);
        backBtn = findViewById(R.id.btn_back);
        enrollProgress = findViewById(R.id.enroll_progress);

        // Simple back button navigation to return to Dashboard
        backBtn.setOnClickListener(v -> finish());

        nextCaptureBtn.setOnClickListener(v -> validateAndProceed());
    }

    private void validateAndProceed() {
        String studentId = studentIdInput.getText().toString().trim();
        String studentName = studentNameInput.getText().toString().trim();

        if (TextUtils.isEmpty(studentId) || TextUtils.isEmpty(studentName)) {
            Toast.makeText(this, getString(R.string.enroll_error_empty), Toast.LENGTH_SHORT).show();
            return;
        }

        setEnrollmentLoading(true);
        if (firebaseAvailable && firestore != null) {
            Map<String, Object> student = new HashMap<>();
            student.put("studentId", studentId);
            student.put("name", studentName);
            student.put("enrolledAt", System.currentTimeMillis());

            firestore.collection("students")
                    .document(studentId)
                    .set(student)
                    .addOnSuccessListener(aVoid -> {
                        setEnrollmentLoading(false);
                        Toast.makeText(this, getString(R.string.enroll_success_saved), Toast.LENGTH_SHORT).show();
                        openCameraForEnrollment(studentId, studentName);
                    })
                    .addOnFailureListener(e -> {
                        setEnrollmentLoading(false);
                        Toast.makeText(this, getString(R.string.enroll_failed_save) + ": " + e.getMessage() + ". Enrollment continues locally.", Toast.LENGTH_LONG).show();
                        openCameraForEnrollment(studentId, studentName);
                    });
            return;
        }

        setEnrollmentLoading(false);
        Toast.makeText(this, getString(R.string.firebase_unavailable_local), Toast.LENGTH_LONG).show();
        openCameraForEnrollment(studentId, studentName);
    }

    private void openCameraForEnrollment(String id, String name) {
        Intent goToCamera = new Intent(EnrollmentActivity.this, AttendanceActivity.class);
        goToCamera.putExtra("STUDENT_ID", id);
        goToCamera.putExtra("STUDENT_NAME", name);
        goToCamera.putExtra("MODE", "ENROLL"); // Tells the camera screen to act as an enrollment engine
        startActivity(goToCamera);
    }

    private void setEnrollmentLoading(boolean loading) {
        enrollProgress.setVisibility(loading ? View.VISIBLE : View.GONE);
        nextCaptureBtn.setEnabled(!loading);
        backBtn.setEnabled(!loading);
        nextCaptureBtn.setText(loading ? getString(R.string.button_processing) : getString(R.string.button_capture_face));
    }
}
