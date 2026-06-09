package com.example.fattendchakap;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    private LinearLayout enrollmentCard;
    private LinearLayout attendanceCard;
    private LinearLayout reportCard;
    private LinearLayout settingsCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        enrollmentCard = findViewById(R.id.card_enrollment);
        attendanceCard = findViewById(R.id.card_attendance);
        reportCard = findViewById(R.id.card_reports);
        settingsCard = findViewById(R.id.card_settings);

        enrollmentCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent goEnroll = new Intent(DashboardActivity.this, EnrollmentActivity.class);
                startActivity(goEnroll);
            }
        });

        attendanceCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent goScan = new Intent(DashboardActivity.this, AttendanceActivity.class);
                startActivity(goScan);
            }
        });

        reportCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent goReport = new Intent(DashboardActivity.this, AttendanceReportActivity.class);
                startActivity(goReport);
            }
        });

        settingsCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent goSettings = new Intent(DashboardActivity.this, SettingsActivity.class);
                startActivity(goSettings);
            }
        });
    }
}
