package com.example.healthcare.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.healthcare.R;
import com.example.healthcare.databinding.ActivityBookAppointmentBinding;
import com.example.healthcare.models.Appointment;
import com.example.healthcare.models.Doctor;
import com.google.android.material.chip.Chip;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class BookAppointmentActivity extends AppCompatActivity {

    private ActivityBookAppointmentBinding binding;
    private Doctor doctor;
    private String selectedDate;
    private double discountAmount = 0.0;
    private double finalTotal = 0.0;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBookAppointmentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        doctor = (Doctor) getIntent().getSerializableExtra(DoctorDetailActivity.EXTRA_DOCTOR);
        if (doctor == null) {
            finish();
            return;
        }

        binding.ivBack.setOnClickListener(v -> finish());
        binding.tvDoctorName.setText(doctor.getName());
        binding.tvDoctorSpecialty.setText(doctor.getSpecialty());

        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_MONTH, 1);
        selectedDate = dateFormat.format(tomorrow.getTime());
        binding.tvSelectedDate.setText(selectedDate);

        binding.layoutDatePicker.setOnClickListener(v -> openDatePicker());

        updatePricing();

        binding.btnApplyPromo.setOnClickListener(v -> applyPromoCode());
        binding.btnPayNow.setOnClickListener(v -> submitAppointment());
    }

    private void openDatePicker() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar picked = Calendar.getInstance();
                    picked.set(year, month, dayOfMonth);
                    selectedDate = dateFormat.format(picked.getTime());
                    binding.tvSelectedDate.setText(selectedDate);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    private void applyPromoCode() {
        String code = binding.etPromoCode.getText().toString().trim();
        if ("SAVE20".equalsIgnoreCase(code)) {
            discountAmount = doctor.getFee() * 0.20;
            binding.tvPromoStatus.setText("Promo SAVE20 applied! 20% discount added.");
            binding.tvPromoStatus.setTextColor(getColor(R.color.success_green));
            binding.tvPromoStatus.setVisibility(View.VISIBLE);
        } else {
            discountAmount = 0.0;
            binding.tvPromoStatus.setText("Invalid promo code. Try SAVE20.");
            binding.tvPromoStatus.setTextColor(getColor(R.color.danger_red));
            binding.tvPromoStatus.setVisibility(View.VISIBLE);
        }
        updatePricing();
    }

    private void updatePricing() {
        double fee = doctor.getFee();
        finalTotal = Math.max(0.0, fee - discountAmount);
        binding.tvSubtotal.setText(String.format(Locale.US, "$%.2f", fee));
        binding.tvDiscount.setText(String.format(Locale.US, "-$%.2f", discountAmount));
        binding.tvTotal.setText(String.format(Locale.US, "$%.2f", finalTotal));
    }

    private String getSelectedTimeSlot() {
        int checkedId = binding.chipGroupTime.getCheckedChipId();
        if (checkedId != View.NO_ID) {
            Chip chip = findViewById(checkedId);
            if (chip != null) return chip.getText().toString();
        }
        return "09:00 AM";
    }

    private void submitAppointment() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Please log in again.", Toast.LENGTH_SHORT).show();
            return;
        }

        String timeSlot = getSelectedTimeSlot();
        String paymentMethod = binding.rbCard.isChecked() ? "Card" : "Cash";

        binding.btnPayNow.setEnabled(false);
        binding.btnPayNow.setText("Processing...");

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String docId = db.collection("appointments").document().getId();

        Appointment appointment = new Appointment(
                docId,
                user.getUid(),
                doctor.getId(),
                doctor.getName(),
                doctor.getSpecialty(),
                selectedDate,
                timeSlot,
                doctor.getFee(),
                discountAmount,
                finalTotal,
                paymentMethod,
                "Upcoming",
                System.currentTimeMillis()
        );

        db.collection("appointments").document(docId).set(appointment)
                .addOnSuccessListener(unused -> {
                    Intent intent = new Intent(this, PaymentSuccessActivity.class);
                    intent.putExtra("doctor_name", doctor.getName());
                    intent.putExtra("date", selectedDate);
                    intent.putExtra("time", timeSlot);
                    intent.putExtra("amount", finalTotal);
                    intent.putExtra("payment_method", paymentMethod);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    binding.btnPayNow.setEnabled(true);
                    binding.btnPayNow.setText(getString(R.string.pay_now));
                    Toast.makeText(this, "Booking failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
