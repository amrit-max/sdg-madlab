package com.example.sdg.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.sdg.databinding.ActivityRegisterBinding;
import com.example.sdg.ui.onboarding.OnboardingActivity;

public class RegisterActivity extends AppCompatActivity {
    private ActivityRegisterBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, OnboardingActivity.class);
            startActivity(intent);
            finishAffinity();
        });

        binding.tvLoginRedirect.setOnClickListener(v -> finish());
    }
}
