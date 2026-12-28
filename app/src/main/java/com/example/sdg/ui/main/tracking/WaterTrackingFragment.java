package com.example.sdg.ui.main.tracking;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.sdg.data.local.entity.WaterActivityEntity;
import com.example.sdg.databinding.DialogLogWaterBinding;
import com.example.sdg.databinding.FragmentWaterTrackingBinding;
import com.example.sdg.domain.engine.WaterCalculationService.Activity;
import com.example.sdg.domain.model.GameEvent;
import com.example.sdg.utils.DayUtils;
import com.example.sdg.utils.Session;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.UUID;

public class WaterTrackingFragment extends Fragment {
    private FragmentWaterTrackingBinding binding;
    private WaterViewModel viewModel;
    private WaterLogAdapter adapter;
    private final String currentUserId = Session.USER_ID;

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

        adapter = new WaterLogAdapter(activity -> new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete this log?")
                .setMessage(activity.getNotes())
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (d, w) -> viewModel.deleteActivity(activity, currentUserId))
                .show());

        binding.recyclerViewLogs.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewLogs.setAdapter(adapter);
        viewModel.getActivitiesLiveData().observe(getViewLifecycleOwner(), adapter::setActivities);
        viewModel.loadActivities(currentUserId);

        binding.btnAdd250.setOnClickListener(v -> log(Activity.DRINKING, 1, "MEASURED"));
        binding.btnAdd500.setOnClickListener(v -> log(Activity.SHOWER, 5, "ESTIMATED"));
        binding.btnAdd1000.setOnClickListener(v -> log(Activity.LAUNDRY, 1, "MEASURED"));
        binding.btnLogOther.setOnClickListener(v -> showLogDialog());
    }

    private void log(Activity activity, int quantity, String sourceType) {
        WaterActivityEntity entity = new WaterActivityEntity(
                UUID.randomUUID().toString(),
                currentUserId,
                activity.category,
                activity.litres(quantity),
                System.currentTimeMillis(),
                sourceType);
        entity.setNotes(activity.describe(quantity));
        int minutes = activity == Activity.SHOWER ? quantity : 0;
        viewModel.addActivity(entity, GameEvent.water(activity.category, minutes, quantity), currentUserId);
    }

    /** Log any of the 11 activity types with a quantity in its natural unit. */
    private void showLogDialog() {
        DialogLogWaterBinding d = DialogLogWaterBinding.inflate(getLayoutInflater());
        Activity[] all = Activity.values();
        String[] labels = new String[all.length];
        for (int i = 0; i < all.length; i++) labels[i] = all[i].label;
        final Activity[] selected = {Activity.SHOWER};

        Runnable refresh = () -> {
            d.tilQuantity.setHint(capitalize(selected[0].unit));
            int q = DayUtils.safeInt(String.valueOf(d.etQuantity.getText()), 0);
            d.tvEstimate.setText("≈ " + WaterViewModel.formatLitres(selected[0].litres(q)));
        };
        d.etActivity.setSimpleItems(labels);
        d.etActivity.setText(selected[0].label, false);
        d.etActivity.setOnItemClickListener((parent, v, position, id) -> {
            selected[0] = all[position];
            refresh.run();
        });
        d.etQuantity.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { refresh.run(); }
        });
        refresh.run();

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Log water use")
                .setView(d.getRoot())
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Log", null)
                .show();
        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            int q = DayUtils.safeInt(String.valueOf(d.etQuantity.getText()), 0);
            if (q <= 0) {
                d.tilQuantity.setError("Enter how many " + selected[0].unit);
                return;
            }
            log(selected[0], q, "USER_REPORTED");
            dialog.dismiss();
        });
    }

    private static String capitalize(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
