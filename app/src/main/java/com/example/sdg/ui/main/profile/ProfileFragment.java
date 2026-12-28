package com.example.sdg.ui.main.profile;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.sdg.data.local.AquaWiseDatabase;
import com.example.sdg.data.local.entity.UserEntity;
import com.example.sdg.databinding.FragmentProfileBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.concurrent.Executors;
import com.example.sdg.ui.main.gamification.GamificationViewModel;
import com.example.sdg.ui.main.recommendations.RecommendationViewModel;
import com.example.sdg.ui.welcome.WelcomeActivity;
import com.example.sdg.utils.Session;
import com.example.sdg.utils.WorkScheduler;
import java.util.Locale;

public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private GamificationViewModel gamificationViewModel;
    private RecommendationViewModel recommendationViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        gamificationViewModel = new ViewModelProvider(this).get(GamificationViewModel.class);
        recommendationViewModel = new ViewModelProvider(this).get(RecommendationViewModel.class);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String name = Session.getName(requireContext());
        binding.tvName.setText(name.isEmpty() ? "You" : name);
        Executors.newSingleThreadExecutor().execute(() -> {
            UserEntity u = AquaWiseDatabase.getInstance(requireContext().getApplicationContext())
                    .userDao().getUserById(Session.USER_ID);
            if (u == null) return;
            String home = u.getHouseholdSize() == 1 ? "1 person at home" : u.getHouseholdSize() + " people at home";
            String place = u.getCity() == null || u.getCity().isEmpty() ? "" : " · " + u.getCity();
            binding.getRoot().post(() -> { if (binding != null) binding.tvEmail.setText(home + place); });
        });
        binding.tvInitials.setText(initials(name));

        gamificationViewModel.getSnapshot().observe(getViewLifecycleOwner(), s -> {
            binding.tvStatXp.setText(String.valueOf(s.stats.getTotalXp()));
            binding.tvStatBadges.setText(s.unlockedCount + "/" + s.badges.size());
        });
        recommendationViewModel.getTotalEstimatedSavings().observe(getViewLifecycleOwner(), litres ->
                binding.tvStatSaved.setText(String.format(Locale.getDefault(), "%.0f L", litres)));

        binding.switchReminders.setChecked(Session.remindersEnabled(requireContext()));
        binding.switchReminders.setOnCheckedChangeListener((b, on) -> {
            Session.setRemindersEnabled(requireContext(), on);
            if (on) WorkScheduler.scheduleDailyReminder(requireContext());
            else WorkScheduler.cancelDailyReminder(requireContext());
        });

        binding.btnTestReminder.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    && ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(requireContext(), "Allow notifications for AquaWise in Settings first", Toast.LENGTH_LONG).show();
                return;
            }
            WorkScheduler.sendTestReminder(requireContext());
            Toast.makeText(requireContext(), "Reminder sent: check your notifications", Toast.LENGTH_SHORT).show();
        });

        binding.btnReset.setOnClickListener(v -> new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Reset AquaWise?")
                .setMessage("This deletes your profile, all logs, XP, streaks, badges and tips on this phone. You'll start again from the welcome screen.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reset", (d, w) -> {
                    android.content.Context app = requireContext().getApplicationContext();
                    Executors.newSingleThreadExecutor().execute(() -> {
                        Session.resetEverything(app);
                        Intent intent = new Intent(app, WelcomeActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        app.startActivity(intent);
                    });
                })
                .show());
    }

    @Override
    public void onResume() {
        super.onResume();
        gamificationViewModel.load(Session.USER_ID);
        recommendationViewModel.loadRecommendations(Session.USER_ID);
    }

    private static String initials(String name) {
        StringBuilder sb = new StringBuilder();
        for (String part : name.trim().split("\\s+")) {
            if (!part.isEmpty() && sb.length() < 2) sb.append(Character.toUpperCase(part.charAt(0)));
        }
        return sb.length() == 0 ? "?" : sb.toString();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
