package com.example.fattendchakap;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_TIMER = 2500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // This line links this Java file to your layout XML design file
        setContentView(R.layout.activity_splash);

        // A Handler is a built-in Android tool used to schedule background tasks
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                // An Intent tells Android to jump from SplashActivity to LoginActivity
                Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                startActivity(intent);

                // This closes the Splash Screen permanently so pressing "Back" doesn't return here
                finish();
            }
        }, SPLASH_TIMER); // Wait 2.5 seconds before running the code inside run()
    }
}
