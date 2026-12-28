package com.example.sdg.ui.main.challenges;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.sdg.databinding.FragmentChallengesBinding;
import com.example.sdg.ui.main.gamification.GamificationViewModel;
import com.example.sdg.utils.Session;
import java.util.Locale;

public class ChallengesFragment extends Fragment {
    private FragmentChallengesBinding binding;
    private GamificationViewModel viewModel;
    private ChallengesAdapter challengesAdapter;
    private AchievementsAdapter achievementsAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentChallengesBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(this).get(GamificationViewModel.class);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        challengesAdapter = new ChallengesAdapter();
        achievementsAdapter = new AchievementsAdapter();
        binding.recyclerViewChallenges.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewChallenges.setAdapter(challengesAdapter);
        binding.recyclerViewAchievements.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewAchievements.setAdapter(achievementsAdapter);

        viewModel.getSnapshot().observe(getViewLifecycleOwner(), s -> {
            int xp = s.stats.getTotalXp();
            int next = viewModel.xpForNextLevel(xp);
            binding.tvLevelName.setText(s.stats.getCurrentLevel());
            binding.tvXpCount.setText(String.format(Locale.getDefault(), "%d / %d XP", xp, next));
            binding.progressBarXp.setMax(next);
            binding.progressBarXp.setProgress(xp);
            binding.tvCurrentStreak.setText(days(s.stats.getCurrentStreak()));
            binding.tvLongestStreak.setText(days(s.stats.getLongestStreak()));
            binding.tvBadgeCount.setText(String.format(Locale.getDefault(), "%d of %d", s.unlockedCount, s.badges.size()));
            challengesAdapter.setChallenges(s.challenges);
            achievementsAdapter.setAchievements(s.badges);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        viewModel.load(Session.USER_ID);
    }

    private static String days(int n) {
        return n == 1 ? "1 day" : n + " days";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
