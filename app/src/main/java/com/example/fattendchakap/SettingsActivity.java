package com.example.fattendchakap;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class SettingsActivity extends AppCompatActivity {

    private Button btnLogout;
    private Button btnAppInfo;
    private Button btnChangePassword;
    private boolean firebaseAvailable = false;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        firebaseAvailable = FirebaseUtil.initIfNeeded(this);
        if (firebaseAvailable) {
            firebaseAuth = FirebaseAuth.getInstance();
        }

        btnLogout = findViewById(R.id.btn_logout);
        btnAppInfo = findViewById(R.id.btn_app_info);
        btnChangePassword = findViewById(R.id.btn_change_password);

        btnLogout.setOnClickListener(v -> {
            if (firebaseAvailable && firebaseAuth != null) {
                firebaseAuth.signOut();
            }
            Toast.makeText(this, getString(R.string.settings_logout_confirmation), Toast.LENGTH_SHORT).show();
            finish();
        });

        btnAppInfo.setOnClickListener(v -> Toast.makeText(this, "FaceAttend v1.0 — Attendance tracking with face capture.", Toast.LENGTH_LONG).show());
        btnChangePassword.setOnClickListener(v -> Toast.makeText(this, "Change password is managed by Firebase Auth.", Toast.LENGTH_LONG).show());
    }
}
