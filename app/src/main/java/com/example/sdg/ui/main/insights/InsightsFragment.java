package com.example.sdg.ui.main.insights;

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
import com.example.sdg.data.local.entity.AiUsageEntity;
import com.example.sdg.databinding.FragmentInsightsBinding;
import java.util.Locale;
import java.util.UUID;

public class InsightsFragment extends Fragment {
    private FragmentInsightsBinding binding;
    private AiFootprintViewModel viewModel;
    private AiUsageAdapter adapter;
    private final String currentUserId = "default_user";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInsightsBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(this).get(AiFootprintViewModel.class);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new AiUsageAdapter(usage -> {
            viewModel.deleteAiUsage(usage, currentUserId);
            Toast.makeText(requireContext(), "Deleted AI usage log", Toast.LENGTH_SHORT).show();
        });

        binding.recyclerViewAiLogs.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewAiLogs.setAdapter(adapter);

        viewModel.getAiUsagesLiveData().observe(getViewLifecycleOwner(), list -> {
            adapter.setUsages(list);
        });

        viewModel.getTotalAiWaterLitres().observe(getViewLifecycleOwner(), totalLitres -> {
            binding.tvIndirectAiWater.setText(String.format(Locale.getDefault(), "%.1f L", totalLitres));
        });

        viewModel.loadAiUsages(currentUserId);

        binding.btnLogAi.setOnClickListener(v -> {
            String platform = binding.etAiPlatform.getText() != null ? binding.etAiPlatform.getText().toString().trim() : "";
            String taskType = binding.etTaskType.getText() != null ? binding.etTaskType.getText().toString().trim() : "";
            String promptsStr = binding.etPrompts.getText() != null ? binding.etPrompts.getText().toString().trim() : "";

            if (platform.isEmpty()) {
                binding.etAiPlatform.setError("Platform required");
                return;
            }

            int prompts = promptsStr.isEmpty() ? 10 : Integer.parseInt(promptsStr);
            double waterMl = viewModel.getCalculator().calculateWaterFootprintMl(taskType, prompts);

            AiUsageEntity entity = new AiUsageEntity(
                    UUID.randomUUID().toString(),
                    currentUserId,
                    platform,
                    taskType.isEmpty() ? "Text generation" : taskType,
                    prompts,
                    waterMl,
                    System.currentTimeMillis()
            );

            viewModel.addAiUsage(entity, currentUserId);
            Toast.makeText(requireContext(), "Calculated & Logged AI Footprint!", Toast.LENGTH_SHORT).show();

            binding.etAiPlatform.setText("");
            binding.etTaskType.setText("");
            binding.etPrompts.setText("");
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
