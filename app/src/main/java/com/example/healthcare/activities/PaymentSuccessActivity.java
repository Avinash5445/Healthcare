package com.example.healthcare.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.healthcare.databinding.ActivityPaymentSuccessBinding;

import java.util.Locale;

public class PaymentSuccessActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityPaymentSuccessBinding binding = ActivityPaymentSuccessBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String doctorName = getIntent().getStringExtra("doctor_name");
        String date = getIntent().getStringExtra("date");
        String time = getIntent().getStringExtra("time");
        double amount = getIntent().getDoubleExtra("amount", 0.0);
        String method = getIntent().getStringExtra("payment_method");

        String summary = String.format(Locale.US,
                "%s\n%s at %s\nPaid: $%.2f (%s)",
                doctorName != null ? doctorName : "Doctor",
                date != null ? date : "",
                time != null ? time : "",
                amount,
                method != null ? method : "Card"
        );
        binding.tvBookingSummary.setText(summary);

        binding.btnBackHome.setOnClickListener(v -> {
            Intent intent = new Intent(PaymentSuccessActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
