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

public class OnboardingStep2Fragment extends Fragment {
    private FragmentOnboardingStep2BathroomBinding binding;
    private OnboardingViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingStep2BathroomBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);
        return binding.getRoot();
    }

    public void save() {
        String showers = binding.etShowersDaily.getText() != null ? binding.etShowersDaily.getText().toString().trim() : "";
        String duration = binding.etShowerDuration.getText() != null ? binding.etShowerDuration.getText().toString().trim() : "";
        String flush = binding.etFlushType.getText() != null ? binding.etFlushType.getText().toString().trim() : "";

        viewModel.getCurrentUser().setShowersDaily(showers.isEmpty() ? 1 : Integer.parseInt(showers));
        viewModel.getCurrentUser().setShowerDurationMinutes(duration.isEmpty() ? 8 : Integer.parseInt(duration));
        viewModel.getCurrentUser().setToiletFlushType(flush.isEmpty() ? "Standard" : flush);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
