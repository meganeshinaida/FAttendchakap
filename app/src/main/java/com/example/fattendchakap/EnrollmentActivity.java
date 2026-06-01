package com.example.fattendchakap;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class EnrollmentActivity extends AppCompatActivity {

    private EditText studentIdInput;
    private EditText studentNameInput;
    private Button nextCaptureBtn;
    private TextView backBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_enrollement);

        studentIdInput = findViewById(R.id.et_student_id);
        studentNameInput = findViewById(R.id.et_student_name);
        nextCaptureBtn = findViewById(R.id.btn_next_capture);
        backBtn = findViewById(R.id.btn_back);

        // Simple back button navigation to return to Dashboard
        backBtn.setOnClickListener(v -> finish());

        nextCaptureBtn.setOnClickListener(v -> validateAndProceed());
    }

    private void validateAndProceed() {
        String studentId = studentIdInput.getText().toString().trim();
        String studentName = studentNameInput.getText().toString().trim();

        if (TextUtils.isEmpty(studentId) || TextUtils.isEmpty(studentName)) {
            Toast.makeText(this, "Please fill in all profile fields!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Bundle data and transition to the Live Camera/Attendance Screen
        Intent goToCamera = new Intent(EnrollmentActivity.this, AttendanceActivity.class);
        goToCamera.putExtra("STUDENT_ID", studentId);
        goToCamera.putExtra("STUDENT_NAME", studentName);
        goToCamera.putExtra("MODE", "ENROLL"); // Tells the camera screen to act as an enrollment engine
        startActivity(goToCamera);
    }
}
