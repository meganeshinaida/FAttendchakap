package com.example.fattendchakap;

import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.LinearLayout;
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
    private FirebaseFirestore firestore;
    private boolean firebaseAvailable = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_report);

        attendanceListContainer = findViewById(R.id.attendance_list_container);
        firebaseAvailable = FirebaseUtil.initIfNeeded(this);
        if (firebaseAvailable) {
            firestore = FirebaseFirestore.getInstance();
            loadAttendanceRecords();
        } else {
            showPlaceholderRecord("No Firebase configuration found.");
        }
    }

    private void loadAttendanceRecords() {
        firestore.collection("attendance")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(20)
                .get()
                .addOnSuccessListener(querySnapshot -> {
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

        TextView row = new TextView(this);
        row.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setText(name + "\n" + studentId + " • " + timeLabel);
        row.setTextColor(getColor(com.google.android.material.R.color.m3_ref_palette_neutral95));
        row.setTextSize(14f);
        row.setPadding(0, 0, 0, 24);
        attendanceListContainer.addView(row);
    }

    private void showPlaceholderRecord(String message) {
        attendanceListContainer.removeAllViews();
        TextView placeholder = new TextView(this);
        placeholder.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        placeholder.setText(message);
        placeholder.setTextColor(getColor(com.google.android.material.R.color.m3_ref_palette_neutral80));
        placeholder.setTextSize(15f);
        attendanceListContainer.addView(placeholder);
    }
}
