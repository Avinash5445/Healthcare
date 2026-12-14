package com.example.healthcare.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.healthcare.R;
import com.example.healthcare.databinding.ActivityDoctorDetailBinding;
import com.example.healthcare.models.Doctor;

import java.util.Locale;

public class DoctorDetailActivity extends AppCompatActivity {

    public static final String EXTRA_DOCTOR = "extra_doctor";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityDoctorDetailBinding binding = ActivityDoctorDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Doctor doctor = (Doctor) getIntent().getSerializableExtra(EXTRA_DOCTOR);
        if (doctor == null) {
            finish();
            return;
        }

        binding.ivBack.setOnClickListener(v -> finish());
        binding.tvDoctorName.setText(doctor.getName());
        binding.tvDoctorSpecialty.setText(doctor.getSpecialty());
        binding.tvDoctorHospital.setText(doctor.getHospital());
        binding.tvDoctorLocation.setText(doctor.getLocation());
        binding.tvPatients.setText(doctor.getPatients());
        binding.tvExperience.setText(doctor.getExperience());
        binding.tvRating.setText(String.format(Locale.US, "%.1f", doctor.getRating()));
        binding.tvAbout.setText(doctor.getAbout());
        binding.tvFee.setText(String.format(Locale.US, "$%.2f", doctor.getFee()));

        Glide.with(this)
                .load(doctor.getImageUrl())
                .placeholder(R.drawable.ic_doctor_placeholder)
                .error(R.drawable.ic_doctor_placeholder)
                .circleCrop()
                .into(binding.ivDoctorAvatar);

        binding.btnBookAppointment.setOnClickListener(v -> {
            Intent intent = new Intent(this, BookAppointmentActivity.class);
            intent.putExtra(EXTRA_DOCTOR, doctor);
            startActivity(intent);
        });

        binding.btnChatDoctor.setOnClickListener(v -> {
            Intent intent = new Intent(this, ChatDetailActivity.class);
            intent.putExtra(EXTRA_DOCTOR, doctor);
            startActivity(intent);
        });
    }
}
