package com.example.sdg.ui.onboarding.steps;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.sdg.databinding.FragmentOnboardingStep2BathroomBinding;
import com.example.sdg.ui.onboarding.OnboardingViewModel;

public class OnboardingStep2Fragment extends Fragment implements com.example.sdg.ui.onboarding.OnboardingStep {
    private FragmentOnboardingStep2BathroomBinding binding;
    private OnboardingViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingStep2BathroomBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.etFlushType.setSimpleItems(new String[]{"Single flush", "Dual flush"});
        binding.etFlushType.setText("Single flush", false);
    }

    @Override
    public boolean save() {
        String showers = binding.etShowersDaily.getText() != null ? binding.etShowersDaily.getText().toString().trim() : "";
        String duration = binding.etShowerDuration.getText() != null ? binding.etShowerDuration.getText().toString().trim() : "";
        String flush = binding.etFlushType.getText() != null ? binding.etFlushType.getText().toString().trim() : "";

        viewModel.getCurrentUser().setShowersDaily(com.example.sdg.utils.DayUtils.safeInt(showers, 1));
        viewModel.getCurrentUser().setShowerDurationMinutes(com.example.sdg.utils.DayUtils.safeInt(duration, 8));
        viewModel.getCurrentUser().setToiletFlushType(flush.isEmpty() ? "Single flush" : flush);
        viewModel.getCurrentUser().setTapUsageBrushing(binding.cbTapBrushing.isChecked());
        return true;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
