package com.example.fattendchakap;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {
    private EditText emailInput;
    private EditText passwordInput;
    private Button loginBtn;
    private ProgressBar loginProgress;
    private boolean firebaseAvailable = false;
    private FirebaseAuth firebaseAuth;

    @Override
    protected  void onCreate(Bundle saveInstanceState){
        super.onCreate(saveInstanceState);

        setContentView(R.layout.activity_login);

        // Try to initialize Firebase safely
        firebaseAvailable = FirebaseUtil.initIfNeeded(this);
        if (firebaseAvailable) {
            firebaseAuth = FirebaseAuth.getInstance();
        }

        emailInput = findViewById(R.id.email_input);
        passwordInput = findViewById(R.id.password_input);
        loginBtn=findViewById(R.id.btn_login);
        loginProgress = findViewById(R.id.login_progress);

        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                executeLoginVerification();
            }
        });
    }

    private void executeLoginVerification(){

        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if(TextUtils.isEmpty(email) || TextUtils.isEmpty(password)){
            Toast.makeText(this, "Please fill all empty fields",Toast.LENGTH_SHORT).show();
            return;
        }

        setLoginLoading(true);
        if (firebaseAvailable) {
            // Use Firebase Authentication when available
            firebaseAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, task -> {
                        setLoginLoading(false);
                        if (task.isSuccessful()) {
                            FirebaseUser user = firebaseAuth.getCurrentUser();
                            Intent goToDashboard = new Intent(LoginActivity.this, DashboardActivity.class);
                            startActivity(goToDashboard);
                            finish();
                        } else {
                            Toast.makeText(this, "Incorrect Email or Password! Try again.", Toast.LENGTH_SHORT).show();
                        }
                    });
            return;
        }

        // Fallback: local development credential (kept for offline testing)
        if(email.equals("megane@yibs.com") && password.equals("123456789")){
            setLoginLoading(false);
            Intent goToDashboard = new Intent(LoginActivity.this,DashboardActivity.class);
            startActivity(goToDashboard);

            finish();

        }else{
            setLoginLoading(false);
            Toast.makeText(this,"Incorrect Email or Password ! Try again.",Toast.LENGTH_SHORT).show();
        }

    }

    private void setLoginLoading(boolean loading) {
        if (loginProgress != null) {
            loginProgress.setVisibility(loading ? View.VISIBLE : View.GONE);
        }
        if (loginBtn != null) {
            loginBtn.setEnabled(!loading);
            loginBtn.setText(loading ? "Logging in..." : getString(R.string.button_login));
        }
        if (emailInput != null) {
            emailInput.setEnabled(!loading);
        }
        if (passwordInput != null) {
            passwordInput.setEnabled(!loading);
        }
    }

}
