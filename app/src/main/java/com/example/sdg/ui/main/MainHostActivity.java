package com.example.sdg.ui.main;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.example.sdg.R;
import com.example.sdg.databinding.ActivityMainHostBinding;
import com.example.sdg.ui.main.challenges.ChallengesFragment;
import com.example.sdg.ui.main.dashboard.DashboardFragment;
import com.example.sdg.ui.main.insights.InsightsFragment;
import com.example.sdg.ui.main.profile.ProfileFragment;
import com.example.sdg.ui.main.recommendations.RecommendationsFragment;
import com.example.sdg.ui.main.tracking.WaterTrackingFragment;
import com.example.sdg.ui.welcome.WelcomeActivity;
import com.example.sdg.utils.Session;

public class MainHostActivity extends AppCompatActivity {
    private ActivityMainHostBinding binding;

    private final ActivityResultLauncher<String> notificationPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> { });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Session.isOnboarded(this)) {
            startActivity(new Intent(this, WelcomeActivity.class));
            finish();
            return;
        }
        binding = ActivityMainHostBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (savedInstanceState == null) {
            loadFragment(new DashboardFragment());
        }

        binding.bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                fragment = new DashboardFragment();
            } else if (id == R.id.nav_track) {
                fragment = new WaterTrackingFragment();
            } else if (id == R.id.nav_insights) {
                fragment = new InsightsFragment();
            } else if (id == R.id.nav_challenges) {
                fragment = new ChallengesFragment();
            } else if (id == R.id.nav_profile) {
                fragment = new ProfileFragment();
            }
            getSupportFragmentManager().popBackStack(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);
            return loadFragment(fragment);
        });

        askForNotificationPermissionOnce();
    }

    /** The full list of tips, opened from the Home screen's tip card. Back returns to Home. */
    public void openRecommendations() {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, new RecommendationsFragment())
                .addToBackStack("tips")
                .commit();
    }

    private void askForNotificationPermissionOnce() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) return;
        if (Session.askedNotificationPermission(this)) return;
        Session.setAskedNotificationPermission(this);
        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .commit();
            return true;
        }
        return false;
    }
}
