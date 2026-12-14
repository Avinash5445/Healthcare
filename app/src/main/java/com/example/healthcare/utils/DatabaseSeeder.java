package com.example.healthcare.utils;

import com.example.healthcare.models.Doctor;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.Arrays;
import java.util.List;

public class DatabaseSeeder {

    public interface OnSeedCompleteListener {
        void onComplete();
    }

    public static void seedDoctorsIfNeeded(OnSeedCompleteListener listener) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("doctors").limit(1).get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot.isEmpty()) {
                        List<Doctor> initialDoctors = Arrays.asList(
                                new Doctor(
                                        "doc_1",
                                        "Dr. Sarah Jenkins",
                                        "Cardiology",
                                        "Mount Sinai Heart Center",
                                        "New York, USA",
                                        "1,200+",
                                        "10 Years",
                                        4.9,
                                        "Dr. Sarah Jenkins is a board-certified cardiologist specializing in preventive cardiology, arrhythmias, and non-invasive cardiac diagnostics.",
                                        65.00,
                                        ""
                                ),
                                new Doctor(
                                        "doc_2",
                                        "Dr. Saba Karim",
                                        "Dental",
                                        "Seoul National Dental Clinic",
                                        "Chicago, USA",
                                        "850+",
                                        "7 Years",
                                        4.8,
                                        "Dr. Saba Karim is a cosmetic and restorative dentist experienced in painless root canals, dental implants, and digital smile design.",
                                        45.00,
                                        ""
                                ),
                                new Doctor(
                                        "doc_3",
                                        "Dr. Adam Smith",
                                        "General",
                                        "City Care Medical Center",
                                        "Boston, USA",
                                        "2,100+",
                                        "12 Years",
                                        4.9,
                                        "Dr. Adam Smith is a senior general physician providing comprehensive primary care, acute illness treatment, and chronic disease management.",
                                        40.00,
                                        ""
                                ),
                                new Doctor(
                                        "doc_4",
                                        "Dr. Priya Nair",
                                        "Cardiology",
                                        "Metro Heart Institute",
                                        "San Francisco, USA",
                                        "940+",
                                        "9 Years",
                                        4.7,
                                        "Dr. Priya Nair focuses on hypertension management, echocardiography, and personalized heart-healthy lifestyle programs.",
                                        60.00,
                                        ""
                                ),
                                new Doctor(
                                        "doc_5",
                                        "Dr. Marcus Chen",
                                        "Dental",
                                        "BrightSmile Orthodontics",
                                        "Seattle, USA",
                                        "670+",
                                        "6 Years",
                                        4.8,
                                        "Dr. Marcus Chen specializes in orthodontics, clear aligner therapy, and pediatric preventive dentistry.",
                                        50.00,
                                        ""
                                ),
                                new Doctor(
                                        "doc_6",
                                        "Dr. Elena Rostova",
                                        "General",
                                        "Harborview Telehealth Clinic",
                                        "Austin, USA",
                                        "1,500+",
                                        "11 Years",
                                        4.9,
                                        "Dr. Elena Rostova offers virtual primary care consultations, e-prescriptions, and holistic family medicine.",
                                        35.00,
                                        ""
                                )
                        );

                        WriteBatch batch = db.batch();
                        for (Doctor doc : initialDoctors) {
                            batch.set(db.collection("doctors").document(doc.getId()), doc);
                        }
                        batch.commit().addOnCompleteListener(task -> {
                            if (listener != null) listener.onComplete();
                        });
                    } else {
                        if (listener != null) listener.onComplete();
                    }
                })
                .addOnFailureListener(e -> {
                    if (listener != null) listener.onComplete();
                });
    }
}
