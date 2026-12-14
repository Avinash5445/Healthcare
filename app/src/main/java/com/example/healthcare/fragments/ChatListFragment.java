package com.example.healthcare.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.healthcare.activities.ChatDetailActivity;
import com.example.healthcare.activities.DoctorDetailActivity;
import com.example.healthcare.adapters.ChatDoctorAdapter;
import com.example.healthcare.databinding.FragmentChatListBinding;
import com.example.healthcare.models.Doctor;
import com.example.healthcare.utils.DatabaseSeeder;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ChatListFragment extends Fragment {

    private FragmentChatListBinding binding;
    private final List<Doctor> doctors = new ArrayList<>();
    private ChatDoctorAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentChatListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new ChatDoctorAdapter(doctors, doctor -> {
            Intent intent = new Intent(requireContext(), ChatDetailActivity.class);
            intent.putExtra(DoctorDetailActivity.EXTRA_DOCTOR, doctor);
            startActivity(intent);
        });

        binding.rvChatDoctors.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvChatDoctors.setAdapter(adapter);

        loadDoctors();
    }

    private void loadDoctors() {
        binding.progressBar.setVisibility(View.VISIBLE);
        DatabaseSeeder.seedDoctorsIfNeeded(() -> FirebaseFirestore.getInstance()
                .collection("doctors")
                .get()
                .addOnSuccessListener(snapshots -> {
                    if (binding == null) return;
                    binding.progressBar.setVisibility(View.GONE);
                    doctors.clear();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Doctor doctor = doc.toObject(Doctor.class);
                        if (doctor != null) {
                            doctors.add(doctor);
                        }
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    if (binding != null) binding.progressBar.setVisibility(View.GONE);
                }));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
