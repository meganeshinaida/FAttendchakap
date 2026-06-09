package com.example.fattendchakap.db;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class StudentDatabase {
    private static final String PREFS_NAME = "face_attend_db";
    private static final String ENROLL_PREFIX = "enroll_";
    private static final String NAME_PREFIX = "student_name_";
    private SharedPreferences prefs;

    public StudentDatabase(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void saveEnrollment(String studentId, String studentName, Map<String, Float> faceFeatures) {
        if (studentId == null || studentId.trim().isEmpty() || faceFeatures == null || faceFeatures.isEmpty()) {
            return;
        }

        SharedPreferences.Editor editor = prefs.edit();
        StringBuilder featureStr = new StringBuilder();
        for (Map.Entry<String, Float> entry : faceFeatures.entrySet()) {
            featureStr.append(entry.getKey()).append(":").append(entry.getValue()).append("|");
        }
        editor.putString(ENROLL_PREFIX + studentId, featureStr.toString());
        if (studentName != null && !studentName.trim().isEmpty()) {
            editor.putString(NAME_PREFIX + studentId, studentName);
        }
        editor.apply();
    }

    public void saveEnrollment(String studentId, Map<String, Float> faceFeatures) {
        saveEnrollment(studentId, null, faceFeatures);
    }

    public Map<String, Float> loadEnrollment(String studentId) {
        String featureStr = prefs.getString(ENROLL_PREFIX + studentId, null);
        if (featureStr == null) return null;

        return parseFeatures(featureStr);
    }

    public Map<String, StudentEnrollment> loadAllEnrollments() {
        Map<String, StudentEnrollment> enrollments = new HashMap<>();
        Map<String, ?> allValues = prefs.getAll();
        Set<String> keys = allValues.keySet();
        for (String key : keys) {
            if (!key.startsWith(ENROLL_PREFIX)) {
                continue;
            }

            String studentId = key.substring(ENROLL_PREFIX.length());
            Object storedFeatures = allValues.get(key);
            if (!(storedFeatures instanceof String)) {
                continue;
            }

            Map<String, Float> features = parseFeatures((String) storedFeatures);
            if (!features.isEmpty()) {
                String studentName = prefs.getString(NAME_PREFIX + studentId, studentId);
                enrollments.put(studentId, new StudentEnrollment(studentId, studentName, features));
            }
        }
        return enrollments;
    }

    private Map<String, Float> parseFeatures(String featureStr) {
        Map<String, Float> features = new HashMap<>();
        String[] pairs = featureStr.split("\\|");
        for (String pair : pairs) {
            if (pair.isEmpty()) continue;
            String[] kv = pair.split(":");
            if (kv.length == 2) {
                try {
                    features.put(kv[0], Float.parseFloat(kv[1]));
                } catch (NumberFormatException ignored) {
                    // Skip malformed persisted values instead of crashing attendance.
                }
            }
        }
        return features;
    }

    public void deleteEnrollment(String studentId) {
        prefs.edit()
                .remove(ENROLL_PREFIX + studentId)
                .remove(NAME_PREFIX + studentId)
                .apply();
    }

    public static class StudentEnrollment {
        public final String studentId;
        public final String studentName;
        public final Map<String, Float> features;

        public StudentEnrollment(String studentId, String studentName, Map<String, Float> features) {
            this.studentId = studentId;
            this.studentName = studentName;
            this.features = features;
        }
    }
}
