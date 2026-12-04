package com.example.sdg.ui.main.dashboard;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.sdg.databinding.FragmentDashboardBinding;
import com.example.sdg.ui.main.gamification.GamificationViewModel;
import com.example.sdg.ui.main.insights.AiFootprintViewModel;
import com.example.sdg.ui.main.recommendations.RecommendationViewModel;
import com.example.sdg.ui.main.tracking.WaterViewModel;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends Fragment {
    private FragmentDashboardBinding binding;
    private WaterViewModel waterViewModel;
    private AiFootprintViewModel aiViewModel;
    private RecommendationViewModel recommendationViewModel;
    private GamificationViewModel gamificationViewModel;
    private final String currentUserId = "default_user";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        waterViewModel = new ViewModelProvider(this).get(WaterViewModel.class);
        aiViewModel = new ViewModelProvider(this).get(AiFootprintViewModel.class);
        recommendationViewModel = new ViewModelProvider(this).get(RecommendationViewModel.class);
        gamificationViewModel = new ViewModelProvider(this).get(GamificationViewModel.class);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.swipeRefreshLayout.setOnRefreshListener(this::loadAllData);

        waterViewModel.getTotalDailyConsumption().observe(getViewLifecycleOwner(), directWater -> {
            double aiWater = aiViewModel.getTotalAiWaterLitres().getValue() != null ? aiViewModel.getTotalAiWaterLitres().getValue() : 0.0;
            double combined = directWater + aiWater;
            binding.tvDirectWaterVal.setText(String.format(Locale.getDefault(), "%.1f L", directWater));
            binding.tvCombinedFootprint.setText(String.format(Locale.getDefault(), "%.1f L", combined));
        });

        aiViewModel.getTotalAiWaterLitres().observe(getViewLifecycleOwner(), aiWater -> {
            double directWater = waterViewModel.getTotalDailyConsumption().getValue() != null ? waterViewModel.getTotalDailyConsumption().getValue() : 0.0;
            double combined = directWater + aiWater;
            binding.tvAiWaterVal.setText(String.format(Locale.getDefault(), "%.1f L", aiWater));
            binding.tvCombinedFootprint.setText(String.format(Locale.getDefault(), "%.1f L", combined));
        });

        gamificationViewModel.getGamificationLiveData().observe(getViewLifecycleOwner(), ug -> {
            if (ug != null) {
                binding.tvUserLevel.setText(String.format(Locale.getDefault(), "%s • %d XP", ug.getCurrentLevel(), ug.getTotalXp()));
                binding.tvStreak.setText(String.format(Locale.getDefault(), "🔥 %d Days", ug.getCurrentStreak()));
            }
        });

        recommendationViewModel.getRecommendationsLiveData().observe(getViewLifecycleOwner(), recs -> {
            if (recs != null && !recs.isEmpty()) {
                binding.tvTopRecommendation.setText(recs.get(0).getTitle() + ": " + recs.get(0).getDescription());
            }
        });

        setupChart();
        loadAllData();
    }

    private void loadAllData() {
        binding.swipeRefreshLayout.setRefreshing(true);
        waterViewModel.loadActivities(currentUserId);
        aiViewModel.loadAiUsages(currentUserId);
        recommendationViewModel.loadRecommendations(currentUserId);
        gamificationViewModel.loadGamificationData(currentUserId);
        binding.swipeRefreshLayout.setRefreshing(false);
    }

    private void setupChart() {
        List<Entry> entries = new ArrayList<>();
        entries.add(new Entry(1f, 130f));
        entries.add(new Entry(2f, 145f));
        entries.add(new Entry(3f, 120f));
        entries.add(new Entry(4f, 110f));
        entries.add(new Entry(5f, 125f));
        entries.add(new Entry(6f, 115f));
        entries.add(new Entry(7f, 112f));

        LineDataSet dataSet = new LineDataSet(entries, "Weekly Trend (L)");
        dataSet.setColor(Color.parseColor("#00A896"));
        dataSet.setLineWidth(3f);
        dataSet.setCircleColor(Color.parseColor("#0D3B66"));
        dataSet.setCircleRadius(5f);
        dataSet.setDrawValues(false);

        LineData lineData = new LineData(dataSet);
        binding.lineChartDashboard.setData(lineData);
        binding.lineChartDashboard.getDescription().setEnabled(false);
        binding.lineChartDashboard.getLegend().setEnabled(false);
        binding.lineChartDashboard.invalidate();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
