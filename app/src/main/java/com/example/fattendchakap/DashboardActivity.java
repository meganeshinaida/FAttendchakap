package com.example.fattendchakap;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity{
    private Button enrollStudentBtn;
    private Button takeAttendanceBtn;

    @Override
    protected void onCreate(Bundle saveInstanceState){
        super.onCreate(saveInstanceState);
        setContentView(R.layout.activity_dashboard);

        enrollStudentBtn=findViewById(R.id.btn_enroll_mode);
        takeAttendanceBtn=findViewById(R.id.btn_attendance_mode);

        enrollStudentBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DashboardActivity.this, EnrollmentActivity.class);
                startActivity(intent);
            }
        });

        takeAttendanceBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(DashboardActivity.this, AttendanceActivity.class);
                startActivity(intent);
            }
        });

    }

}
