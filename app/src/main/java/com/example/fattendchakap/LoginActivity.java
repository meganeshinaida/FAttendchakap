package com.example.fattendchakap;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    private EditText emailInput;
    private EditText passwordInput;
    private Button loginBtn;

    @Override
    protected  void onCreate(Bundle saveInstanceState){
        super.onCreate(saveInstanceState);

        setContentView(R.layout.activity_login);

        emailInput = findViewById(R.id.email_input);
        passwordInput = findViewById(R.id.password_input);
        loginBtn=findViewById(R.id.btn_login);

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

        if(email.equals("megane@yibs.com") && password.equals("123456789")){

            Intent goToDashboard = new Intent(LoginActivity.this,DashboardActivity.class);
            startActivity(goToDashboard);

            finish();

        }else{
            Toast.makeText(this,"Incorrect Email or Password ! Try again.",Toast.LENGTH_SHORT).show();
        }

    }

}
