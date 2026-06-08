package com.example.fattendchakap;

import android.content.Context;
import android.util.Log;

import com.google.firebase.FirebaseApp;

public class FirebaseUtil {
    private static final String TAG = "FirebaseUtil";

    public static boolean initIfNeeded(Context context) {
        try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context);
            }
            boolean inited = !FirebaseApp.getApps(context).isEmpty();
            Log.d(TAG, "Firebase initialized: " + inited);
            return inited;
        } catch (Exception e) {
            Log.w(TAG, "Firebase init failed: " + e.getMessage());
            return false;
        }
    }
}
