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

public class OnboardingStep3Fragment extends Fragment {
    private FragmentOnboardingStep3KitchenBinding binding;
    private OnboardingViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOnboardingStep3KitchenBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(requireActivity()).get(OnboardingViewModel.class);
        return binding.getRoot();
    }

    public void save() {
        String meals = binding.etMealsPrepared.getText() != null ? binding.etMealsPrepared.getText().toString().trim() : "";
        String method = binding.etDishwashingMethod.getText() != null ? binding.etDishwashingMethod.getText().toString().trim() : "";

        viewModel.getCurrentUser().setMealsPrepared(meals.isEmpty() ? 3 : Integer.parseInt(meals));
        viewModel.getCurrentUser().setDishwashingMethod(method.isEmpty() ? "Sink" : method);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
