package com.example.sdg.ui.onboarding.steps;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.sdg.databinding.FragmentOnboardingStep5OtherBinding;
import com.example.sdg.ui.onboarding.OnboardingViewModel;

public class OnboardingStep5Fragment extends Fragment implements com.example.sdg.ui.onboarding.OnboardingStep {
    private FragmentOnboardingStep5OtherBinding binding;
    private OnboardingViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingStep5OtherBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);
        return binding.getRoot();
    }

    @Override
    public boolean save() {
        viewModel.getCurrentUser().setGardening(binding.cbGardening.isChecked());
        viewModel.getCurrentUser().setVehicleWashing(binding.cbVehicleWashing.isChecked());
        return true;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
