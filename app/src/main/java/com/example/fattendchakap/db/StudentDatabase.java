package com.example.fattendchakap.db;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashMap;
import java.util.Map;

public class StudentDatabase {
    private static final String PREFS_NAME = "face_attend_db";
    private SharedPreferences prefs;

    public StudentDatabase(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void saveEnrollment(String studentId, Map<String, Float> faceFeatures) {
        SharedPreferences.Editor editor = prefs.edit();
        StringBuilder featureStr = new StringBuilder();
        for (Map.Entry<String, Float> entry : faceFeatures.entrySet()) {
            featureStr.append(entry.getKey()).append(":").append(entry.getValue()).append("|");
        }
        editor.putString("enroll_" + studentId, featureStr.toString());
        editor.apply();
    }

    public Map<String, Float> loadEnrollment(String studentId) {
        String featureStr = prefs.getString("enroll_" + studentId, null);
        if (featureStr == null) return null;

        Map<String, Float> features = new HashMap<>();
        String[] pairs = featureStr.split("\\|");
        for (String pair : pairs) {
            if (pair.isEmpty()) continue;
            String[] kv = pair.split(":");
            if (kv.length == 2) {
                features.put(kv[0], Float.parseFloat(kv[1]));
            }
        }
        return features;
    }

    public void deleteEnrollment(String studentId) {
        prefs.edit().remove("enroll_" + studentId).apply();
    }
}
