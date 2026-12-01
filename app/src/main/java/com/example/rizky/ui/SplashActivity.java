package com.example.rizky.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.rizky.R;
import com.example.rizky.model.User;
import com.example.rizky.service.AuthService;
import com.example.rizky.service.ServiceLocator;

/**
 * Screen 1: Splash & Onboarding FasTrack — SDG 11.
 */
public class SplashActivity extends AppCompatActivity {

    private AuthService authService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        authService = ServiceLocator.getInstance(this).getAuthService();
        View btnGetStarted = findViewById(R.id.btnGetStarted);

        btnGetStarted.setOnClickListener(v -> {
            User currentUser = authService.getCurrentUser();
            if (currentUser != null) {
                UiFormatHelper.navigateToRoleHome(this, currentUser);
            } else {
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            }
        });
    }
}
