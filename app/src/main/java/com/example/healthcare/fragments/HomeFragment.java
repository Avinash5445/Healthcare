package com.example.healthcare.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.healthcare.R;
import com.example.healthcare.activities.MainActivity;
import com.example.healthcare.adapters.AppointmentAdapter;
import com.example.healthcare.adapters.ServiceAdapter;
import com.example.healthcare.databinding.FragmentHomeBinding;
import com.example.healthcare.models.Appointment;
import com.example.healthcare.models.ServiceItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private FirebaseFirestore db;
    private final List<Appointment> nextAppointments = new ArrayList<>();
    private AppointmentAdapter appointmentAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = FirebaseFirestore.getInstance();

        setupServices();
        setupNextAppointments();
        loadUserGreeting();

        binding.btnMeetOnline.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToDoctors("");
            }
        });

        binding.tvSeeMoreServices.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToDoctors("");
            }
        });

        binding.tvSeeMoreAppointments.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToSchedule();
            }
        });

        binding.ivNotifications.setOnClickListener(v ->
                Toast.makeText(requireContext(), "No new notifications", Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onResume() {
        super.onResume();
        loadNextAppointments();
    }

    private void loadUserGreeting() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        db.collection("users").document(user.getUid()).get()
                .addOnSuccessListener(doc -> {
                    if (binding == null) return;
                    if (doc.exists() && doc.getString("name") != null) {
                        String fullName = doc.getString("name").trim();
                        String firstName = fullName.isEmpty() ? "User" : fullName.split("\\s+")[0];
                        binding.tvGreeting.setText("Hi, " + firstName + "!");
                    }
                });
    }

    private void setupServices() {
        List<ServiceItem> services = Arrays.asList(
                new ServiceItem("Cardiology", R.drawable.ic_service_cardiology),
                new ServiceItem("Dental", R.drawable.ic_service_dental),
                new ServiceItem("General", R.drawable.ic_service_general),
                new ServiceItem("Pharmacy", R.drawable.ic_service_pharmacy),
                new ServiceItem("Ambulance", R.drawable.ic_service_ambulance)
        );

        ServiceAdapter adapter = new ServiceAdapter(services, item -> {
            String title = item.getTitle();
            if ("Pharmacy".equals(title)) {
                Toast.makeText(requireContext(), "24/7 Pharmacy delivery coming soon!", Toast.LENGTH_SHORT).show();
            } else if ("Ambulance".equals(title)) {
                Toast.makeText(requireContext(), "Emergency Ambulance Dispatch: Dial 911", Toast.LENGTH_LONG).show();
            } else if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToDoctors(title);
            }
        });

        binding.rvServices.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvServices.setAdapter(adapter);
    }

    private void setupNextAppointments() {
        appointmentAdapter = new AppointmentAdapter(nextAppointments, false, null);
        binding.rvNextAppointments.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvNextAppointments.setAdapter(appointmentAdapter);
    }

    private void loadNextAppointments() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        db.collection("appointments")
                .whereEqualTo("userId", user.getUid())
                .get()
                .addOnSuccessListener(snapshots -> {
                    if (binding == null) return;
                    nextAppointments.clear();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Appointment appt = doc.toObject(Appointment.class);
                        if (appt != null && "Upcoming".equalsIgnoreCase(appt.getStatus())) {
                            nextAppointments.add(appt);
                        }
                    }
                    Collections.sort(nextAppointments, (a, b) ->
                            Long.compare(b.getCreatedAt(), a.getCreatedAt()));

                    if (nextAppointments.size() > 3) {
                        nextAppointments.subList(3, nextAppointments.size()).clear();
                    }

                    appointmentAdapter.notifyDataSetChanged();
                    binding.tvEmptyAppointments.setVisibility(
                            nextAppointments.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
