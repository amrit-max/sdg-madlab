package com.example.sdg.ui.onboarding.steps;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.sdg.databinding.FragmentOnboardingStep6AiBinding;
import com.example.sdg.ui.onboarding.OnboardingViewModel;

public class OnboardingStep6Fragment extends Fragment implements com.example.sdg.ui.onboarding.OnboardingStep {
    private FragmentOnboardingStep6AiBinding binding;
    private OnboardingViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingStep6AiBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);
        return binding.getRoot();
    }

    @Override
    public boolean save() {
        String platforms = binding.etAiPlatforms.getText() != null ? binding.etAiPlatforms.getText().toString().trim() : "";
        String prompts = binding.etPromptsPerDay.getText() != null ? binding.etPromptsPerDay.getText().toString().trim() : "";

        viewModel.getCurrentUser().setAiPlatforms(platforms.isEmpty() ? "ChatGPT" : platforms);
        viewModel.getCurrentUser().setPromptsPerDay(com.example.sdg.utils.DayUtils.safeInt(prompts, 15));
        viewModel.getCurrentUser().setImageGenUsage(binding.cbImageGen.isChecked());
        return true;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
