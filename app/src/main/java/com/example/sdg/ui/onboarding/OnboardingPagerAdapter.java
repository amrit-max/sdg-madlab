package com.example.sdg.ui.onboarding;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import com.example.sdg.ui.onboarding.steps.OnboardingStep1Fragment;
import com.example.sdg.ui.onboarding.steps.OnboardingStep2Fragment;
import com.example.sdg.ui.onboarding.steps.OnboardingStep3Fragment;
import com.example.sdg.ui.onboarding.steps.OnboardingStep4Fragment;
import com.example.sdg.ui.onboarding.steps.OnboardingStep5Fragment;
import com.example.sdg.ui.onboarding.steps.OnboardingStep6Fragment;

public class OnboardingPagerAdapter extends FragmentStateAdapter {

    public OnboardingPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0: return new OnboardingStep1Fragment();
            case 1: return new OnboardingStep2Fragment();
            case 2: return new OnboardingStep3Fragment();
            case 3: return new OnboardingStep4Fragment();
            case 4: return new OnboardingStep5Fragment();
            case 5: default: return new OnboardingStep6Fragment();
        }
    }

    @Override
    public int getItemCount() {
        return 6;
    }
}
