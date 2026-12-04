package com.example.sdg.ui.main.recommendations;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.sdg.databinding.FragmentRecommendationsBinding;
import java.util.Locale;

public class RecommendationsFragment extends Fragment {
    private FragmentRecommendationsBinding binding;
    private RecommendationViewModel viewModel;
    private RecommendationsAdapter adapter;
    private final String currentUserId = "default_user";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRecommendationsBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(this).get(RecommendationViewModel.class);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new RecommendationsAdapter(new RecommendationsAdapter.OnRecommendationActionListener() {
            @Override
            public void onComplete(com.example.sdg.data.local.entity.RecommendationEntity rec) {
                viewModel.completeRecommendation(rec, currentUserId);
                Toast.makeText(requireContext(), "Marked as completed! Savings added.", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onDismiss(com.example.sdg.data.local.entity.RecommendationEntity rec) {
                viewModel.dismissRecommendation(rec, currentUserId);
                Toast.makeText(requireContext(), "Recommendation dismissed", Toast.LENGTH_SHORT).show();
            }
        });

        binding.recyclerViewRecommendations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewRecommendations.setAdapter(adapter);

        viewModel.getRecommendationsLiveData().observe(getViewLifecycleOwner(), list -> {
            adapter.setRecommendations(list);
        });

        viewModel.getTotalEstimatedSavings().observe(getViewLifecycleOwner(), savings -> {
            binding.tvTotalSavings.setText(String.format(Locale.getDefault(), "%.0f L Saved", savings));
        });

        viewModel.loadRecommendations(currentUserId);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
