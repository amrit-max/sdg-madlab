package com.example.sdg.ui.onboarding.steps;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.sdg.databinding.FragmentOnboardingStep1PersonalBinding;
import com.example.sdg.ui.onboarding.OnboardingViewModel;

public class OnboardingStep1Fragment extends Fragment implements com.example.sdg.ui.onboarding.OnboardingStep {
    private FragmentOnboardingStep1PersonalBinding binding;
    private OnboardingViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingStep1PersonalBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        String name = com.example.sdg.utils.Session.getName(requireContext());
        if (!name.isEmpty() && binding.etName.getText() != null && binding.etName.getText().length() == 0) {
            binding.etName.setText(name);
        }
    }

    @Override
    public boolean save() {
        String name = binding.etName.getText() != null ? binding.etName.getText().toString().trim() : "";
        String country = binding.etCountry.getText() != null ? binding.etCountry.getText().toString().trim() : "";
        String city = binding.etCity.getText() != null ? binding.etCity.getText().toString().trim() : "";
        String sizeStr = binding.etHouseholdSize.getText() != null ? binding.etHouseholdSize.getText().toString().trim() : "";

        if (name.isEmpty()) {
            binding.etName.setError("Name is required");
            return false;
        }

        viewModel.getCurrentUser().setName(name);
        viewModel.getCurrentUser().setCountry(country);
        viewModel.getCurrentUser().setCity(city);
        viewModel.getCurrentUser().setHouseholdSize(com.example.sdg.utils.DayUtils.safeInt(sizeStr, 1));
        return true;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
