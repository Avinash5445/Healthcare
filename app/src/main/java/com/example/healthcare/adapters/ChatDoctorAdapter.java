package com.example.healthcare.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.healthcare.R;
import com.example.healthcare.databinding.ItemChatDoctorBinding;
import com.example.healthcare.models.Doctor;

import java.util.List;

public class ChatDoctorAdapter extends RecyclerView.Adapter<ChatDoctorAdapter.ChatDoctorViewHolder> {

    public interface OnChatDoctorClickListener {
        void onDoctorSelected(Doctor doctor);
    }

    private final List<Doctor> doctors;
    private final OnChatDoctorClickListener listener;

    public ChatDoctorAdapter(List<Doctor> doctors, OnChatDoctorClickListener listener) {
        this.doctors = doctors;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ChatDoctorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemChatDoctorBinding binding = ItemChatDoctorBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ChatDoctorViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatDoctorViewHolder holder, int position) {
        Doctor doctor = doctors.get(position);
        holder.binding.tvDoctorName.setText(doctor.getName());
        holder.binding.tvDoctorSpecialty.setText(doctor.getSpecialty() + " • Tap to message");

        Glide.with(holder.itemView.getContext())
                .load(doctor.getImageUrl())
                .placeholder(R.drawable.ic_doctor_placeholder)
                .error(R.drawable.ic_doctor_placeholder)
                .circleCrop()
                .into(holder.binding.ivDoctorAvatar);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onDoctorSelected(doctor);
        });
    }

    @Override
    public int getItemCount() {
        return doctors.size();
    }

    static class ChatDoctorViewHolder extends RecyclerView.ViewHolder {
        final ItemChatDoctorBinding binding;

        ChatDoctorViewHolder(ItemChatDoctorBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
