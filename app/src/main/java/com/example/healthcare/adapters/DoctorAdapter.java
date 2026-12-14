package com.example.healthcare.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.healthcare.R;
import com.example.healthcare.databinding.ItemDoctorBinding;
import com.example.healthcare.models.Doctor;

import java.util.List;
import java.util.Locale;

public class DoctorAdapter extends RecyclerView.Adapter<DoctorAdapter.DoctorViewHolder> {

    public interface OnDoctorClickListener {
        void onDoctorClick(Doctor doctor);
        void onBookClick(Doctor doctor);
    }

    private final List<Doctor> doctors;
    private final OnDoctorClickListener listener;

    public DoctorAdapter(List<Doctor> doctors, OnDoctorClickListener listener) {
        this.doctors = doctors;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DoctorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDoctorBinding binding = ItemDoctorBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new DoctorViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull DoctorViewHolder holder, int position) {
        Doctor doctor = doctors.get(position);
        holder.binding.tvDoctorName.setText(doctor.getName());
        holder.binding.tvDoctorSpecialty.setText(doctor.getSpecialty());
        holder.binding.tvDoctorRating.setText(String.format(Locale.US, "%.1f", doctor.getRating()));
        holder.binding.tvDoctorFee.setText(String.format(Locale.US, "$%.0f", doctor.getFee()));

        Glide.with(holder.itemView.getContext())
                .load(doctor.getImageUrl())
                .placeholder(R.drawable.ic_doctor_placeholder)
                .error(R.drawable.ic_doctor_placeholder)
                .circleCrop()
                .into(holder.binding.ivDoctorAvatar);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onDoctorClick(doctor);
        });
        holder.binding.btnBook.setOnClickListener(v -> {
            if (listener != null) listener.onBookClick(doctor);
        });
    }

    @Override
    public int getItemCount() {
        return doctors.size();
    }

    static class DoctorViewHolder extends RecyclerView.ViewHolder {
        final ItemDoctorBinding binding;

        DoctorViewHolder(ItemDoctorBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
