package com.example.healthcare.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.healthcare.R;
import com.example.healthcare.databinding.ActivityMainBinding;
import com.example.healthcare.fragments.ChatListFragment;
import com.example.healthcare.fragments.DoctorsFragment;
import com.example.healthcare.fragments.HomeFragment;
import com.example.healthcare.fragments.ProfileFragment;
import com.example.healthcare.fragments.ScheduleFragment;
import com.example.healthcare.utils.DatabaseSeeder;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        DatabaseSeeder.seedDoctorsIfNeeded(null);

        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                loadFragment(new HomeFragment());
                return true;
            } else if (id == R.id.nav_doctors) {
                loadFragment(DoctorsFragment.newInstance(""));
                return true;
            } else if (id == R.id.nav_schedule) {
                loadFragment(new ScheduleFragment());
                return true;
            } else if (id == R.id.nav_chat) {
                loadFragment(new ChatListFragment());
                return true;
            } else if (id == R.id.nav_profile) {
                loadFragment(new ProfileFragment());
                return true;
            }
            return false;
        });
    }

    public void navigateToDoctors(String specialtyFilter) {
        binding.bottomNavigation.getMenu().findItem(R.id.nav_doctors).setChecked(true);
        loadFragment(DoctorsFragment.newInstance(specialtyFilter));
    }

    public void navigateToSchedule() {
        binding.bottomNavigation.setSelectedItemId(R.id.nav_schedule);
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
