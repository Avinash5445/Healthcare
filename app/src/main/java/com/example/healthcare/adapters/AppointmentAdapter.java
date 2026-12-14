package com.example.healthcare.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.healthcare.R;
import com.example.healthcare.databinding.ItemAppointmentBinding;
import com.example.healthcare.models.Appointment;

import java.util.List;

public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.AppointmentViewHolder> {

    public interface OnAppointmentActionListener {
        void onCancelClick(Appointment appointment);
    }

    private final List<Appointment> appointments;
    private final OnAppointmentActionListener listener;
    private final boolean showCancelButton;

    public AppointmentAdapter(List<Appointment> appointments, boolean showCancelButton,
                              OnAppointmentActionListener listener) {
        this.appointments = appointments;
        this.showCancelButton = showCancelButton;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAppointmentBinding binding = ItemAppointmentBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new AppointmentViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        Appointment appt = appointments.get(position);
        Context context = holder.itemView.getContext();

        holder.binding.tvDoctorName.setText(appt.getDoctorName());
        holder.binding.tvSpecialty.setText(appt.getDoctorSpecialty());
        holder.binding.tvDateTime.setText(appt.getDate() + " • " + appt.getTimeSlot());
        holder.binding.tvStatus.setText(appt.getStatus());

        boolean isUpcoming = "Upcoming".equalsIgnoreCase(appt.getStatus());
        if (isUpcoming) {
            holder.binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.primary_blue));
            holder.binding.tvStatus.getBackground().mutate().setTint(ContextCompat.getColor(context, R.color.primary_blue_soft));
        } else {
            holder.binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.danger_red));
            holder.binding.tvStatus.getBackground().mutate().setTint(ContextCompat.getColor(context, R.color.danger_red_soft));
        }

        if (showCancelButton && isUpcoming) {
            holder.binding.tvCancel.setVisibility(View.VISIBLE);
            holder.binding.tvCancel.setOnClickListener(v -> {
                if (listener != null) listener.onCancelClick(appt);
            });
        } else {
            holder.binding.tvCancel.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return appointments.size();
    }

    static class AppointmentViewHolder extends RecyclerView.ViewHolder {
        final ItemAppointmentBinding binding;

        AppointmentViewHolder(ItemAppointmentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
