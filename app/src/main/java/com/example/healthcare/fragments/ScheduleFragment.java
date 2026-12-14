package com.example.healthcare.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.healthcare.adapters.AppointmentAdapter;
import com.example.healthcare.databinding.FragmentScheduleBinding;
import com.example.healthcare.models.Appointment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ScheduleFragment extends Fragment {

    private FragmentScheduleBinding binding;
    private FirebaseFirestore db;
    private final List<Appointment> appointments = new ArrayList<>();
    private AppointmentAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentScheduleBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = FirebaseFirestore.getInstance();

        adapter = new AppointmentAdapter(appointments, true, this::confirmCancel);
        binding.rvSchedule.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSchedule.setAdapter(adapter);

        loadAppointments();
    }

    private void loadAppointments() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        binding.progressBar.setVisibility(View.VISIBLE);
        db.collection("appointments")
                .whereEqualTo("userId", user.getUid())
                .get()
                .addOnSuccessListener(snapshots -> {
                    if (binding == null) return;
                    binding.progressBar.setVisibility(View.GONE);
                    appointments.clear();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Appointment appt = doc.toObject(Appointment.class);
                        if (appt != null) {
                            appointments.add(appt);
                        }
                    }
                    Collections.sort(appointments, (a, b) ->
                            Long.compare(b.getCreatedAt(), a.getCreatedAt()));
                    adapter.notifyDataSetChanged();
                    binding.tvEmptySchedule.setVisibility(
                            appointments.isEmpty() ? View.VISIBLE : View.GONE);
                })
                .addOnFailureListener(e -> {
                    if (binding != null) binding.progressBar.setVisibility(View.GONE);
                });
    }

    private void confirmCancel(Appointment appointment) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Cancel Appointment")
                .setMessage("Cancel your appointment with " + appointment.getDoctorName() + "?")
                .setNegativeButton("Keep", null)
                .setPositiveButton("Cancel Appointment", (dialog, which) ->
                        db.collection("appointments").document(appointment.getId())
                                .update("status", "Cancelled")
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(requireContext(), "Appointment cancelled", Toast.LENGTH_SHORT).show();
                                    loadAppointments();
                                }))
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
