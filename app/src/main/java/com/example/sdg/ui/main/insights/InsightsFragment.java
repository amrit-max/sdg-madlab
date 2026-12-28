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
import com.example.sdg.ui.main.tracking.WaterViewModel;
import com.example.sdg.databinding.FragmentInsightsBinding;
import java.util.Locale;
import java.util.UUID;

public class InsightsFragment extends Fragment {
    private FragmentInsightsBinding binding;
    private AiFootprintViewModel viewModel;
    private AiUsageAdapter adapter;
    private final String currentUserId = com.example.sdg.utils.Session.USER_ID;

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

        adapter = new AiUsageAdapter(usage -> new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete this AI log?")
                .setMessage(usage.getPlatform() + " · " + usage.getPromptCount() + " prompts")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, w) -> viewModel.deleteAiUsage(usage, currentUserId))
                .show());

        binding.recyclerViewAiLogs.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewAiLogs.setAdapter(adapter);

        viewModel.getAiUsagesLiveData().observe(getViewLifecycleOwner(), list -> {
            adapter.setUsages(list);
        });

        viewModel.getTotalAiWaterLitres().observe(getViewLifecycleOwner(), totalLitres -> {
            binding.tvIndirectAiWater.setText(String.format(Locale.getDefault(), "%.1f L", totalLitres));
        });

        viewModel.loadAiUsages(currentUserId);

        // Real "at home" total for the comparison card (was a hard-coded placeholder)
        WaterViewModel waterViewModel = new ViewModelProvider(this).get(WaterViewModel.class);
        waterViewModel.getTotalDailyConsumption().observe(getViewLifecycleOwner(), litres ->
                binding.tvDirectWater.setText(String.format(Locale.getDefault(), "%.1f L", litres)));
        waterViewModel.loadActivities(currentUserId);

        // Task types must match AiFootprintCalculator exactly, so offer them as a dropdown
        String[] taskTypes = {"Text generation", "Coding assistance", "Image generation",
                "Video generation", "Voice generation"};
        binding.etTaskType.setSimpleItems(taskTypes);
        binding.etTaskType.setText(taskTypes[0], false);

        binding.btnLogAi.setOnClickListener(v -> {
            String platform = binding.etAiPlatform.getText() != null ? binding.etAiPlatform.getText().toString().trim() : "";
            String taskType = binding.etTaskType.getText() != null ? binding.etTaskType.getText().toString().trim() : "";
            String promptsStr = binding.etPrompts.getText() != null ? binding.etPrompts.getText().toString().trim() : "";

            if (platform.isEmpty()) {
                binding.etAiPlatform.setError("Which AI tool did you use?");
                return;
            }

            int prompts = com.example.sdg.utils.DayUtils.safeInt(promptsStr, 0);
            if (prompts <= 0) {
                binding.etPrompts.setError("How many?");
                return;
            }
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

            binding.etAiPlatform.setText("");
            binding.etTaskType.setText(taskTypes[0], false);
            binding.etPrompts.setText("");
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
