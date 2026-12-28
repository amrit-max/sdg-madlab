package com.example.sdg.ui.onboarding.steps;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.sdg.databinding.FragmentOnboardingStep3KitchenBinding;
import com.example.sdg.ui.onboarding.OnboardingViewModel;

public class OnboardingStep3Fragment extends Fragment implements com.example.sdg.ui.onboarding.OnboardingStep {
    private FragmentOnboardingStep3KitchenBinding binding;
    private OnboardingViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingStep3KitchenBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.etDishwashingMethod.setSimpleItems(new String[]{"By hand at the sink", "Dishwasher"});
        binding.etDishwashingMethod.setText("By hand at the sink", false);
    }

    @Override
    public boolean save() {
        String meals = binding.etMealsPrepared.getText() != null ? binding.etMealsPrepared.getText().toString().trim() : "";
        String method = binding.etDishwashingMethod.getText() != null ? binding.etDishwashingMethod.getText().toString().trim() : "";

        viewModel.getCurrentUser().setMealsPrepared(com.example.sdg.utils.DayUtils.safeInt(meals, 3));
        viewModel.getCurrentUser().setDishwashingMethod(method.isEmpty() ? "By hand at the sink" : method);
        viewModel.getCurrentUser().setDishwasherUsage(method.toLowerCase().contains("dishwasher"));
        return true;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
