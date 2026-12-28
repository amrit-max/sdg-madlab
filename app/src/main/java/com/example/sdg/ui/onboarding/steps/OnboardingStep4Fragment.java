package com.example.sdg.ui.onboarding.steps;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.sdg.databinding.FragmentOnboardingStep4LaundryBinding;
import com.example.sdg.ui.onboarding.OnboardingViewModel;

public class OnboardingStep4Fragment extends Fragment implements com.example.sdg.ui.onboarding.OnboardingStep {
    private FragmentOnboardingStep4LaundryBinding binding;
    private OnboardingViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingStep4LaundryBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);
        return binding.getRoot();
    }

    @Override
    public boolean save() {
        String loads = binding.etLaundryLoads.getText() != null ? binding.etLaundryLoads.getText().toString().trim() : "";
        viewModel.getCurrentUser().setWashingMachineAvailable(true);
        viewModel.getCurrentUser().setLaundryLoadsPerWeek(com.example.sdg.utils.DayUtils.safeInt(loads, 2));
        return true;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
