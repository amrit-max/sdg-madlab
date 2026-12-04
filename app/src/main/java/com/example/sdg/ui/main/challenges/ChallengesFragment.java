package com.example.sdg.ui.main.challenges;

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
import com.example.sdg.databinding.FragmentChallengesBinding;
import com.example.sdg.ui.main.gamification.GamificationViewModel;
import java.util.Locale;

public class ChallengesFragment extends Fragment {
    private FragmentChallengesBinding binding;
    private GamificationViewModel viewModel;
    private ChallengesAdapter challengesAdapter;
    private AchievementsAdapter achievementsAdapter;
    private final String currentUserId = "default_user";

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

        challengesAdapter = new ChallengesAdapter(challenge -> {
            viewModel.rewardXp(currentUserId, challenge.getRewardXp(), () -> {
                Toast.makeText(requireContext(), "Claimed +" + challenge.getRewardXp() + " XP!", Toast.LENGTH_SHORT).show();
            });
        });

        achievementsAdapter = new AchievementsAdapter();

        binding.recyclerViewChallenges.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewChallenges.setAdapter(challengesAdapter);

        binding.recyclerViewAchievements.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewAchievements.setAdapter(achievementsAdapter);

        viewModel.getGamificationLiveData().observe(getViewLifecycleOwner(), ug -> {
            if (ug != null) {
                binding.tvLevelName.setText(ug.getCurrentLevel());
                binding.tvXpCount.setText(String.format(Locale.getDefault(), "%d XP", ug.getTotalXp()));
                binding.tvCurrentStreak.setText(String.format(Locale.getDefault(), "🔥 %d Days", ug.getCurrentStreak()));
                binding.tvLongestStreak.setText(String.format(Locale.getDefault(), "🏆 %d Days", ug.getLongestStreak()));
            }
        });

        viewModel.getChallengesLiveData().observe(getViewLifecycleOwner(), list -> {
            challengesAdapter.setChallenges(list);
        });

        viewModel.getAchievementsLiveData().observe(getViewLifecycleOwner(), list -> {
            achievementsAdapter.setAchievements(list);
        });

        viewModel.loadGamificationData(currentUserId);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
