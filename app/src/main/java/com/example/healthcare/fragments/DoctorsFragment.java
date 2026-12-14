package com.example.healthcare.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.healthcare.activities.BookAppointmentActivity;
import com.example.healthcare.activities.DoctorDetailActivity;
import com.example.healthcare.adapters.DoctorAdapter;
import com.example.healthcare.databinding.FragmentDoctorsBinding;
import com.example.healthcare.models.Doctor;
import com.example.healthcare.utils.DatabaseSeeder;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DoctorsFragment extends Fragment {

    private static final String ARG_FILTER = "arg_filter";

    private FragmentDoctorsBinding binding;
    private FirebaseFirestore db;
    private final List<Doctor> allDoctors = new ArrayList<>();
    private final List<Doctor> filteredDoctors = new ArrayList<>();
    private DoctorAdapter adapter;
    private String initialFilter = "";

    public static DoctorsFragment newInstance(String specialtyFilter) {
        DoctorsFragment fragment = new DoctorsFragment();
        Bundle args = new Bundle();
        args.putString(ARG_FILTER, specialtyFilter);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDoctorsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = FirebaseFirestore.getInstance();

        if (getArguments() != null) {
            initialFilter = getArguments().getString(ARG_FILTER, "");
        }

        adapter = new DoctorAdapter(filteredDoctors, new DoctorAdapter.OnDoctorClickListener() {
            @Override
            public void onDoctorClick(Doctor doctor) {
                Intent intent = new Intent(requireContext(), DoctorDetailActivity.class);
                intent.putExtra(DoctorDetailActivity.EXTRA_DOCTOR, doctor);
                startActivity(intent);
            }

            @Override
            public void onBookClick(Doctor doctor) {
                Intent intent = new Intent(requireContext(), BookAppointmentActivity.class);
                intent.putExtra(DoctorDetailActivity.EXTRA_DOCTOR, doctor);
                startActivity(intent);
            }
        });

        binding.rvDoctors.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvDoctors.setAdapter(adapter);

        if (!initialFilter.isEmpty()) {
            binding.etSearchDoctors.setText(initialFilter);
        }

        binding.etSearchDoctors.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterDoctors(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        loadDoctors();
    }

    private void loadDoctors() {
        binding.progressBar.setVisibility(View.VISIBLE);
        DatabaseSeeder.seedDoctorsIfNeeded(() -> db.collection("doctors").get()
                .addOnSuccessListener(snapshots -> {
                    if (binding == null) return;
                    binding.progressBar.setVisibility(View.GONE);
                    allDoctors.clear();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Doctor doctor = doc.toObject(Doctor.class);
                        if (doctor != null) {
                            allDoctors.add(doctor);
                        }
                    }
                    filterDoctors(binding.etSearchDoctors.getText().toString());
                })
                .addOnFailureListener(e -> {
                    if (binding != null) binding.progressBar.setVisibility(View.GONE);
                }));
    }

    private void filterDoctors(String query) {
        String lower = query.trim().toLowerCase(Locale.US);
        filteredDoctors.clear();
        for (Doctor d : allDoctors) {
            if (lower.isEmpty()
                    || d.getName().toLowerCase(Locale.US).contains(lower)
                    || d.getSpecialty().toLowerCase(Locale.US).contains(lower)) {
                filteredDoctors.add(d);
            }
        }
        adapter.notifyDataSetChanged();
        binding.tvEmptyDoctors.setVisibility(filteredDoctors.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
