package com.example.fattendchakap;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity{
    private LinearLayout enrollmentCard;
    private LinearLayout attendanceCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard); // Map structure directly to our new dashboard layout template

        // Locate our layout blocks via their distinct XML ID properties
        enrollmentCard = findViewById(R.id.card_enrollment);
        attendanceCard = findViewById(R.id.card_attendance);

        // Map Click Interaction Handler for the Enrollment Card View
        enrollmentCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Route user to the Profile Enrollment input activity screen
                Intent goEnroll = new Intent(DashboardActivity.this, EnrollmentActivity.class);
                startActivity(goEnroll);
            }
        });

        // Map Click Interaction Handler for the Live Camera Attendance Scan Card View
        attendanceCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Route user forward to the CameraX viewfinder scanner screen
                Intent goScan = new Intent(DashboardActivity.this, AttendanceActivity.class);
                startActivity(goScan);
            }
        });
    }
}
