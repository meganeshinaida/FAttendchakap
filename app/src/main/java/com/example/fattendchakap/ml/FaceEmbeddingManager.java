package com.example.fattendchakap.ml;

import android.content.Context;
import android.util.Log;

import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;

import java.util.HashMap;
import java.util.Map;

public class FaceEmbeddingManager {
    private static final String TAG = "FaceEmbedding";
    private FaceDetector faceDetector;
    private Context context;

    public FaceEmbeddingManager(Context context) {
        this.context = context;
        initFaceDetector();
    }

    private void initFaceDetector() {
        FaceDetectorOptions options = new FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                .build();
        faceDetector = FaceDetection.getClient(options);
    }

    public Map<String, Float> extractFaceFeatures(Face face) {
        Map<String, Float> features = new HashMap<>();

        if (face != null) {
            features.put("headEulerAngleY", face.getHeadEulerAngleY());
            features.put("headEulerAngleZ", face.getHeadEulerAngleZ());
            features.put("leftEyeOpenProbability", face.getLeftEyeOpenProbability() != null ? face.getLeftEyeOpenProbability() : 0.5f);
            features.put("rightEyeOpenProbability", face.getRightEyeOpenProbability() != null ? face.getRightEyeOpenProbability() : 0.5f);
            features.put("smilingProbability", face.getSmilingProbability() != null ? face.getSmilingProbability() : 0.5f);
            features.put("boundingBox_left", (float) face.getBoundingBox().left);
            features.put("boundingBox_top", (float) face.getBoundingBox().top);
            features.put("boundingBox_width", (float) face.getBoundingBox().width());
            features.put("boundingBox_height", (float) face.getBoundingBox().height());
        }

        return features;
    }

    public float computeSimilarity(Map<String, Float> features1, Map<String, Float> features2) {
        if (features1 == null || features2 == null) return 0.0f;

        float similarity = 1.0f;
        float angleThreshold = 30.0f;
        float eyeThreshold = 0.2f;

        float angleY1 = features1.getOrDefault("headEulerAngleY", 0.0f);
        float angleY2 = features2.getOrDefault("headEulerAngleY", 0.0f);
        if (Math.abs(angleY1 - angleY2) > angleThreshold) similarity -= 0.3f;

        float eyeL1 = features1.getOrDefault("leftEyeOpenProbability", 0.5f);
        float eyeL2 = features2.getOrDefault("leftEyeOpenProbability", 0.5f);
        similarity -= Math.abs(eyeL1 - eyeL2) * 0.2f;

        similarity = Math.max(0.0f, Math.min(1.0f, similarity));
        return similarity;
    }

    public void close() {
        if (faceDetector != null) {
            faceDetector.close();
        }
    }
}
