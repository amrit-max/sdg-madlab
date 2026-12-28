package com.example.sdg.ui.main.recommendations;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.sdg.data.local.entity.RecommendationEntity;
import com.example.sdg.databinding.FragmentRecommendationsBinding;
import com.example.sdg.utils.Session;
import java.util.Locale;

public class RecommendationsFragment extends Fragment {
    private FragmentRecommendationsBinding binding;
    private RecommendationViewModel viewModel;
    private RecommendationsAdapter adapter;
    private final String currentUserId = Session.USER_ID;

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

        binding.btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        adapter = new RecommendationsAdapter(new RecommendationsAdapter.OnRecommendationActionListener() {
            @Override
            public void onComplete(RecommendationEntity rec) {
                viewModel.completeRecommendation(rec, currentUserId);
            }

            @Override
            public void onDismiss(RecommendationEntity rec) {
                viewModel.dismissRecommendation(rec, currentUserId);
            }
        });

        binding.recyclerViewRecommendations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewRecommendations.setAdapter(adapter);

        viewModel.getRecommendationsLiveData().observe(getViewLifecycleOwner(), adapter::setRecommendations);
        viewModel.getTotalEstimatedSavings().observe(getViewLifecycleOwner(), savings ->
                binding.tvTotalSavings.setText(String.format(Locale.getDefault(), "%.0f L a week", savings)));
        viewModel.getCompletedCount().observe(getViewLifecycleOwner(), n ->
                binding.tvCompletedCount.setText(n == 0 ? "No tips completed yet"
                        : n == 1 ? "From 1 completed tip" : "From " + n + " completed tips"));

        viewModel.loadRecommendations(currentUserId);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
