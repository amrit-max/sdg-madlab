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
import com.example.sdg.data.local.entity.RecommendationEntity;
import com.example.sdg.databinding.FragmentDashboardBinding;
import com.example.sdg.ui.main.MainHostActivity;
import com.example.sdg.ui.main.gamification.GamificationViewModel;
import com.example.sdg.ui.main.insights.AiFootprintViewModel;
import com.example.sdg.ui.main.recommendations.RecommendationViewModel;
import com.example.sdg.ui.main.tracking.WaterViewModel;
import com.example.sdg.utils.Session;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends Fragment {
    private FragmentDashboardBinding binding;
    private WaterViewModel waterViewModel;
    private AiFootprintViewModel aiViewModel;
    private RecommendationViewModel recommendationViewModel;
    private GamificationViewModel gamificationViewModel;
    private DashboardViewModel dashboardViewModel;
    private final String currentUserId = Session.USER_ID;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        ViewModelProvider provider = new ViewModelProvider(this);
        waterViewModel = provider.get(WaterViewModel.class);
        aiViewModel = provider.get(AiFootprintViewModel.class);
        recommendationViewModel = provider.get(RecommendationViewModel.class);
        gamificationViewModel = provider.get(GamificationViewModel.class);
        dashboardViewModel = provider.get(DashboardViewModel.class);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String name = Session.getName(requireContext());
        binding.tvUserName.setText(name.isEmpty() ? "there" : name.split(" ")[0]);

        binding.swipeRefreshLayout.setOnRefreshListener(this::loadAllData);

        waterViewModel.getTotalDailyConsumption().observe(getViewLifecycleOwner(), direct -> updateTotals());
        aiViewModel.getTotalAiWaterLitres().observe(getViewLifecycleOwner(), ai -> updateTotals());

        gamificationViewModel.getSnapshot().observe(getViewLifecycleOwner(), s -> {
            binding.tvUserLevel.setText(String.format(Locale.getDefault(), "%s · %d XP",
                    s.stats.getCurrentLevel(), s.stats.getTotalXp()));
            int streak = s.stats.getCurrentStreak();
            binding.tvStreak.setText(String.format(Locale.getDefault(), streak == 1 ? "%d day" : "%d days", streak));
        });

        recommendationViewModel.getRecommendationsLiveData().observe(getViewLifecycleOwner(), recs -> {
            if (recs != null && !recs.isEmpty()) {
                RecommendationEntity top = recs.get(0);
                binding.tvTopRecommendation.setText(String.format(Locale.getDefault(),
                        "%s — saves about %.0f L a week.", top.getTitle(), top.getEstimatedSavingLitres()));
            } else {
                binding.tvTopRecommendation.setText("You've worked through every tip. Nice work.");
            }
        });
        binding.cardRecommendationPreview.setOnClickListener(v -> {
            if (getActivity() instanceof MainHostActivity) ((MainHostActivity) getActivity()).openRecommendations();
        });

        dashboardViewModel.getInsight().observe(getViewLifecycleOwner(), text -> binding.tvSmartInsight.setText(text));
        dashboardViewModel.getWeek().observe(getViewLifecycleOwner(), this::showWeek);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAllData();
    }

    private void updateTotals() {
        Double d = waterViewModel.getTotalDailyConsumption().getValue();
        Double a = aiViewModel.getTotalAiWaterLitres().getValue();
        double direct = d == null ? 0 : d, ai = a == null ? 0 : a;
        binding.tvDirectWaterVal.setText(String.format(Locale.getDefault(), "%.1f L", direct));
        binding.tvAiWaterVal.setText(String.format(Locale.getDefault(), "%.1f L", ai));
        binding.tvCombinedFootprint.setText(String.format(Locale.getDefault(), "%.1f L", direct + ai));
    }

    private void loadAllData() {
        waterViewModel.loadActivities(currentUserId);
        aiViewModel.loadAiUsages(currentUserId);
        recommendationViewModel.loadRecommendations(currentUserId);
        gamificationViewModel.load(currentUserId);
        dashboardViewModel.load(currentUserId);
        binding.swipeRefreshLayout.setRefreshing(false);
    }

    private void showWeek(DashboardViewModel.Week week) {
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < 7; i++) entries.add(new Entry(i, week.litres[i]));

        LineDataSet dataSet = new LineDataSet(entries, "Litres per day");
        int teal = Color.parseColor("#0F8B7E");
        int ink = Color.parseColor("#123A5A");
        int muted = Color.parseColor("#55606E");
        int grid = Color.parseColor("#ECE9E2");
        dataSet.setColor(teal);
        dataSet.setLineWidth(2.5f);
        dataSet.setMode(LineDataSet.Mode.HORIZONTAL_BEZIER);
        dataSet.setCircleColor(ink);
        dataSet.setCircleRadius(3.5f);
        dataSet.setDrawCircleHole(false);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(teal);
        dataSet.setFillAlpha(28);
        dataSet.setDrawValues(false);
        dataSet.setHighlightEnabled(false);

        final String[] labels = week.labels;
        LineChart chart = binding.lineChartDashboard;
        chart.setData(new LineData(dataSet));
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.setTouchEnabled(false);
        chart.setNoDataText("No logs yet");
        chart.getAxisRight().setEnabled(false);
        XAxis x = chart.getXAxis();
        x.setPosition(XAxis.XAxisPosition.BOTTOM);
        x.setDrawGridLines(false);
        x.setDrawAxisLine(false);
        x.setTextColor(muted);
        x.setGranularity(1f);
        x.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int i = Math.round(value);
                return i >= 0 && i < 7 ? labels[i] : "";
            }
        });
        YAxis y = chart.getAxisLeft();
        y.setTextColor(muted);
        y.setGridColor(grid);
        y.setDrawAxisLine(false);
        y.setAxisMinimum(0f);
        if (!week.hasData) y.setAxisMaximum(10f); else y.resetAxisMaximum();
        y.setLabelCount(4, false);
        chart.invalidate();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
