package com.example.expenseapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(() -> {
            Class<?> destination = new SessionManager(this).isLoggedIn()
                    ? MainActivity.class : LoginActivity.class;
            Intent intent = new Intent(SplashActivity.this, destination);
            startActivity(intent);
            finish();
        }, 3000);
    }
}
