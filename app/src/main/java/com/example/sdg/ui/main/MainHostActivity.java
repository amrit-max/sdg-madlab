package com.example.sdg.ui.main;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.example.sdg.R;
import com.example.sdg.databinding.ActivityMainHostBinding;
import com.example.sdg.ui.main.challenges.ChallengesFragment;
import com.example.sdg.ui.main.dashboard.DashboardFragment;
import com.example.sdg.ui.main.insights.InsightsFragment;
import com.example.sdg.ui.main.profile.ProfileFragment;
import com.example.sdg.ui.main.tracking.WaterTrackingFragment;

public class MainHostActivity extends AppCompatActivity {
    private ActivityMainHostBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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
            return loadFragment(fragment);
        });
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
