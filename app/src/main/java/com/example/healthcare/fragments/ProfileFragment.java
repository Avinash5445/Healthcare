package com.example.healthcare.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.healthcare.activities.LoginActivity;
import com.example.healthcare.databinding.DialogEditProfileBinding;
import com.example.healthcare.databinding.FragmentProfileBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ProfileFragment extends Fragment {

    private static final String PREFS_NAME = "healthcare_prefs";
    private static final String KEY_NOTIFICATIONS = "notifications_enabled";

    private FragmentProfileBinding binding;
    private FirebaseFirestore db;
    private String currentName = "";
    private String currentPhone = "";
    private String currentLocation = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = FirebaseFirestore.getInstance();

        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        binding.switchNotifications.setChecked(prefs.getBoolean(KEY_NOTIFICATIONS, true));
        binding.switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) ->
                prefs.edit().putBoolean(KEY_NOTIFICATIONS, isChecked).apply());

        loadUserProfile();

        binding.layoutAccountInfo.setOnClickListener(v -> showEditProfileDialog());
        binding.btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void loadUserProfile() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        binding.tvProfileEmail.setText(user.getEmail());

        db.collection("users").document(user.getUid()).get()
                .addOnSuccessListener(doc -> {
                    if (binding == null) return;
                    if (doc.exists()) {
                        currentName = doc.getString("name") != null ? doc.getString("name") : "User";
                        currentPhone = doc.getString("phone") != null ? doc.getString("phone") : "";
                        currentLocation = doc.getString("location") != null ? doc.getString("location") : "Not set";

                        binding.tvProfileName.setText(currentName);
                        binding.tvProfileLocation.setText(currentLocation);
                        if (!currentPhone.isEmpty()) {
                            binding.tvProfilePhone.setText(currentPhone + " • Tap to edit");
                        }
                    }
                });
    }

    private void showEditProfileDialog() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        DialogEditProfileBinding dialogBinding = DialogEditProfileBinding.inflate(getLayoutInflater());
        dialogBinding.etEditName.setText(currentName);
        dialogBinding.etEditPhone.setText(currentPhone);
        dialogBinding.etEditLocation.setText(currentLocation);

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit Account Info")
                .setView(dialogBinding.getRoot())
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName = dialogBinding.etEditName.getText().toString().trim();
                    String newPhone = dialogBinding.etEditPhone.getText().toString().trim();
                    String newLocation = dialogBinding.etEditLocation.getText().toString().trim();

                    if (newName.isEmpty()) {
                        Toast.makeText(requireContext(), "Name cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Map<String, Object> updates = new HashMap<>();
                    updates.put("name", newName);
                    updates.put("phone", newPhone);
                    updates.put("location", newLocation);

                    db.collection("users").document(user.getUid())
                            .update(updates)
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(requireContext(), "Profile updated", Toast.LENGTH_SHORT).show();
                                loadUserProfile();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(requireContext(), "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .show();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("LOG OUT")
                .setMessage("Are you sure you want to log out?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("OK", (dialog, which) -> {
                    FirebaseAuth.getInstance().signOut();
                    Intent intent = new Intent(requireContext(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
