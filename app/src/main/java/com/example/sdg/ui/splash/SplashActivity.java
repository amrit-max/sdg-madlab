package com.example.sdg.ui.splash;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.example.sdg.databinding.ActivitySplashBinding;
import com.example.sdg.ui.main.MainHostActivity;
import com.example.sdg.ui.welcome.WelcomeActivity;
import com.example.sdg.utils.Session;

public class SplashActivity extends AppCompatActivity {
    private ActivitySplashBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // After onboarding, the app opens straight to Home.
        boolean onboarded = Session.isOnboarded(this);
        Class<?> next = onboarded ? MainHostActivity.class : WelcomeActivity.class;
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, next));
            finish();
        }, onboarded ? 600 : 1500);
    }
}
