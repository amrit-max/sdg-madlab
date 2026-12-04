package com.example.sdg.ui.main.tracking;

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
import com.example.sdg.data.local.entity.WaterActivityEntity;
import com.example.sdg.databinding.FragmentWaterTrackingBinding;
import java.util.UUID;

public class WaterTrackingFragment extends Fragment {
    private FragmentWaterTrackingBinding binding;
    private WaterViewModel viewModel;
    private WaterLogAdapter adapter;
    private final String currentUserId = "default_user";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentWaterTrackingBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(this).get(WaterViewModel.class);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new WaterLogAdapter(activity -> {
            viewModel.deleteActivity(activity, currentUserId);
            Toast.makeText(requireContext(), "Deleted activity", Toast.LENGTH_SHORT).show();
        });

        binding.recyclerViewLogs.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewLogs.setAdapter(adapter);

        viewModel.getActivitiesLiveData().observe(getViewLifecycleOwner(), list -> {
            adapter.setActivities(list);
        });

        viewModel.getTotalDailyConsumption().observe(getViewLifecycleOwner(), total -> {
            // Total daily consumption observer
        });

        viewModel.loadActivities(currentUserId);

        binding.btnAdd250.setOnClickListener(v -> {
            double amount = viewModel.getCalculationService().calculateDrinking(1);
            WaterActivityEntity entity = new WaterActivityEntity(
                    UUID.randomUUID().toString(),
                    currentUserId,
                    "Drinking",
                    amount,
                    System.currentTimeMillis(),
                    "MEASURED"
            );
            entity.setNotes("1 glass of water");
            viewModel.addActivity(entity, currentUserId);
            Toast.makeText(requireContext(), "Logged 250 ml Drinking", Toast.LENGTH_SHORT).show();
        });

        binding.btnAdd500.setOnClickListener(v -> {
            double amount = viewModel.getCalculationService().calculateShower(5, 1);
            WaterActivityEntity entity = new WaterActivityEntity(
                    UUID.randomUUID().toString(),
                    currentUserId,
                    "Showering",
                    amount,
                    System.currentTimeMillis(),
                    "ESTIMATED"
            );
            entity.setNotes("5 minute shower");
            viewModel.addActivity(entity, currentUserId);
            Toast.makeText(requireContext(), "Logged Shower (45 L)", Toast.LENGTH_SHORT).show();
        });

        binding.btnAdd1000.setOnClickListener(v -> {
            double amount = viewModel.getCalculationService().calculateLaundry(1);
            WaterActivityEntity entity = new WaterActivityEntity(
                    UUID.randomUUID().toString(),
                    currentUserId,
                    "Laundry",
                    amount,
                    System.currentTimeMillis(),
                    "MEASURED"
            );
            entity.setNotes("1 laundry load");
            viewModel.addActivity(entity, currentUserId);
            Toast.makeText(requireContext(), "Logged Laundry (50 L)", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
