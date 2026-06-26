package com.example.fattendchakap;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AttendanceReportActivity extends AppCompatActivity {

    private LinearLayout attendanceListContainer;
    private ProgressBar reportProgress;
    private FirebaseFirestore firestore;
    private boolean firebaseAvailable = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_report);

        attendanceListContainer = findViewById(R.id.attendance_list_container);
        reportProgress = findViewById(R.id.report_progress);
        firebaseAvailable = FirebaseUtil.initIfNeeded(this);
        if (firebaseAvailable) {
            firestore = FirebaseFirestore.getInstance();
            loadAttendanceRecords();
        } else {
            showPlaceholderRecord("No Firebase configuration found.");
        }
    }

    private void loadAttendanceRecords() {
        if (reportProgress != null) {
            reportProgress.setVisibility(View.VISIBLE);
        }
        firestore.collection("attendance")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(20)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (reportProgress != null) {
                        reportProgress.setVisibility(View.GONE);
                    }
                    if (querySnapshot.isEmpty()) {
                        showPlaceholderRecord(getString(R.string.report_empty));
                        return;
                    }
                    attendanceListContainer.removeAllViews();
                    for (QueryDocumentSnapshot document : querySnapshot) {
                        Map<String, Object> record = document.getData();
                        addAttendanceRow(record);
                    }
                })
                .addOnFailureListener(e -> {
                    if (reportProgress != null) {
                        reportProgress.setVisibility(View.GONE);
                    }
                    showPlaceholderRecord(getString(R.string.report_empty));
                    Toast.makeText(this, "Unable to load report: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void addAttendanceRow(Map<String, Object> record) {
        if (record == null) return;

        String name = record.getOrDefault("studentName", "Unknown").toString();
        String studentId = record.getOrDefault("studentId", "-").toString();
        Object timestampValue = record.get("timestamp");
        String timeLabel = "";
        if (timestampValue instanceof com.google.firebase.Timestamp) {
            Date date = ((com.google.firebase.Timestamp) timestampValue).toDate();
            timeLabel = new SimpleDateFormat("MMM d, yyyy HH:mm", Locale.getDefault()).format(date);
        }

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dp(10));

        TextView row = new TextView(this);
        row.setLayoutParams(params);
        row.setBackgroundResource(R.drawable.attendance_row_bg);
        row.setText(name + "\n" + studentId + " - " + timeLabel);
        row.setTextColor(getColor(R.color.app_text));
        row.setTextSize(14f);
        row.setPadding(dp(14), dp(12), dp(14), dp(12));
        attendanceListContainer.addView(row);
    }

    private void showPlaceholderRecord(String message) {
        attendanceListContainer.removeAllViews();
        TextView placeholder = new TextView(this);
        placeholder.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        placeholder.setText(message);
        placeholder.setTextColor(getColor(R.color.app_text_muted));
        placeholder.setTextSize(15f);
        attendanceListContainer.addView(placeholder);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
