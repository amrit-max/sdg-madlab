package com.example.sdg.ui.onboarding;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;
import com.example.sdg.databinding.ActivityOnboardingBinding;
import com.example.sdg.ui.main.MainHostActivity;

public class OnboardingActivity extends AppCompatActivity {
    private ActivityOnboardingBinding binding;
    private OnboardingViewModel viewModel;
    private int currentStep = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(OnboardingViewModel.class);
        OnboardingPagerAdapter pagerAdapter = new OnboardingPagerAdapter(this);
        binding.viewPager.setAdapter(pagerAdapter);
        binding.viewPager.setUserInputEnabled(false);

        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                currentStep = position;
                binding.progressBar.setProgress(position + 1);
                binding.btnBack.setVisibility(position == 0 ? View.GONE : View.VISIBLE);
                binding.btnNext.setText(position == 5 ? "Finish" : "Next");
            }
        });

        binding.btnBack.setOnClickListener(v -> {
            if (currentStep > 0) {
                binding.viewPager.setCurrentItem(currentStep - 1);
            }
        });

        binding.btnNext.setOnClickListener(v -> {
            // Save the answers on this page before moving on
            androidx.fragment.app.Fragment page = getSupportFragmentManager().findFragmentByTag("f" + currentStep);
            if (page instanceof OnboardingStep && !((OnboardingStep) page).save()) return;

            if (currentStep == 5) {
                // Complete Onboarding
                viewModel.saveOnboardingData(() -> {
                    runOnUiThread(() -> {
                        com.example.sdg.utils.Session.setOnboarded(this, viewModel.getCurrentUser().getName());
                        Intent intent = new Intent(OnboardingActivity.this, MainHostActivity.class);
                        startActivity(intent);
                        finishAffinity();
                    });
                }, () -> {
                    runOnUiThread(() -> Toast.makeText(this, "Error saving onboarding data", Toast.LENGTH_SHORT).show());
                });
            } else {
                binding.viewPager.setCurrentItem(currentStep + 1);
            }
        });
    }
}
