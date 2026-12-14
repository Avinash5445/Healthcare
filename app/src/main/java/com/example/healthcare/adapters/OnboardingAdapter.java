package com.example.healthcare.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.healthcare.databinding.ItemOnboardingSlideBinding;
import com.example.healthcare.models.OnboardingSlide;

import java.util.List;

public class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.SlideViewHolder> {

    private final List<OnboardingSlide> slides;

    public OnboardingAdapter(List<OnboardingSlide> slides) {
        this.slides = slides;
    }

    @NonNull
    @Override
    public SlideViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemOnboardingSlideBinding binding = ItemOnboardingSlideBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new SlideViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SlideViewHolder holder, int position) {
        OnboardingSlide slide = slides.get(position);
        holder.binding.tvSlideTitle.setText(slide.getTitle());
        holder.binding.tvSlideDescription.setText(slide.getDescription());
        holder.binding.ivSlideIcon.setImageResource(slide.getIconResId());
    }

    @Override
    public int getItemCount() {
        return slides.size();
    }

    static class SlideViewHolder extends RecyclerView.ViewHolder {
        final ItemOnboardingSlideBinding binding;

        SlideViewHolder(ItemOnboardingSlideBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
