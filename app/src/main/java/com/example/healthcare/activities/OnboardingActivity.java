package com.example.healthcare.activities;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.example.healthcare.R;
import com.example.healthcare.adapters.OnboardingAdapter;
import com.example.healthcare.databinding.ActivityOnboardingBinding;
import com.example.healthcare.models.OnboardingSlide;

import java.util.Arrays;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    private ActivityOnboardingBinding binding;
    private List<OnboardingSlide> slides;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        slides = Arrays.asList(
                new OnboardingSlide(
                        "Best Doctor Appointment Mobile App",
                        "Find top-rated specialists across cardiology, dental, and general medicine in seconds.",
                        R.drawable.ic_doctors
                ),
                new OnboardingSlide(
                        "Get E-Prescription From a Doctor",
                        "Consult securely online via chat or video and receive digital prescriptions anytime.",
                        R.drawable.ic_service_pharmacy
                ),
                new OnboardingSlide(
                        "Best Medicine Reminder",
                        "Stay on top of your upcoming consultations, schedules, and recovery plans effortlessly.",
                        R.drawable.ic_schedule
                )
        );

        OnboardingAdapter adapter = new OnboardingAdapter(slides);
        binding.viewPagerOnboarding.setAdapter(adapter);
        setupIndicators(slides.size());
        updateIndicator(0);

        binding.viewPagerOnboarding.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateIndicator(position);
                if (position == slides.size() - 1) {
                    binding.btnNext.setText("Get Started");
                } else {
                    binding.btnNext.setText("Next");
                }
            }
        });

        binding.btnNext.setOnClickListener(v -> {
            int current = binding.viewPagerOnboarding.getCurrentItem();
            if (current + 1 < slides.size()) {
                binding.viewPagerOnboarding.setCurrentItem(current + 1);
            } else {
                navigateToLogin();
            }
        });

        binding.tvSkip.setOnClickListener(v -> navigateToLogin());
    }

    private void setupIndicators(int count) {
        binding.layoutIndicators.removeAllViews();
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(8, 0, 8, 0);

        for (int i = 0; i < count; i++) {
            ImageView dot = new ImageView(this);
            dot.setLayoutParams(params);
            binding.layoutIndicators.addView(dot);
        }
    }

    private void updateIndicator(int activeIndex) {
        int count = binding.layoutIndicators.getChildCount();
        for (int i = 0; i < count; i++) {
            ImageView dot = (ImageView) binding.layoutIndicators.getChildAt(i);
            Drawable bg = ContextCompat.getDrawable(this, R.drawable.bg_circle_soft_blue);
            if (bg != null) {
                dot.setImageDrawable(bg.mutate());
            }
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) dot.getLayoutParams();
            if (i == activeIndex) {
                lp.width = 28;
                lp.height = 12;
                dot.setColorFilter(ContextCompat.getColor(this, R.color.primary_blue));
            } else {
                lp.width = 12;
                lp.height = 12;
                dot.setColorFilter(ContextCompat.getColor(this, R.color.border_gray));
            }
            dot.setLayoutParams(lp);
        }
    }

    private void navigateToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
