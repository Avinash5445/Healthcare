package com.example.healthcare.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.healthcare.adapters.ChatMessageAdapter;
import com.example.healthcare.databinding.ActivityChatDetailBinding;
import com.example.healthcare.models.ChatMessage;
import com.example.healthcare.models.Doctor;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChatDetailActivity extends AppCompatActivity {

    private ActivityChatDetailBinding binding;
    private Doctor doctor;
    private String currentUserId;
    private String chatRoomId;
    private FirebaseFirestore db;
    private final List<ChatMessage> messageList = new ArrayList<>();
    private ChatMessageAdapter adapter;
    private ListenerRegistration messageListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChatDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        doctor = (Doctor) getIntent().getSerializableExtra(DoctorDetailActivity.EXTRA_DOCTOR);
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (doctor == null || currentUser == null) {
            finish();
            return;
        }

        currentUserId = currentUser.getUid();
        chatRoomId = currentUserId + "_" + doctor.getId();
        db = FirebaseFirestore.getInstance();

        binding.ivBack.setOnClickListener(v -> finish());
        binding.tvDoctorName.setText(doctor.getName());
        binding.tvDoctorSpecialty.setText(doctor.getSpecialty() + " • Online");

        adapter = new ChatMessageAdapter(messageList, currentUserId);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        binding.rvMessages.setLayoutManager(layoutManager);
        binding.rvMessages.setAdapter(adapter);

        listenForMessages();

        binding.btnSend.setOnClickListener(v -> sendMessage());
    }

    private void listenForMessages() {
        messageListener = db.collection("messages")
                .whereEqualTo("chatRoomId", chatRoomId)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) return;

                    messageList.clear();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        ChatMessage msg = doc.toObject(ChatMessage.class);
                        if (msg != null) {
                            messageList.add(msg);
                        }
                    }

                    Collections.sort(messageList, (m1, m2) ->
                            Long.compare(m1.getTimestamp(), m2.getTimestamp()));
                    adapter.notifyDataSetChanged();

                    if (!messageList.isEmpty()) {
                        binding.rvMessages.scrollToPosition(messageList.size() - 1);
                    }
                });
    }

    private void sendMessage() {
        String text = binding.etMessage.getText().toString().trim();
        if (TextUtils.isEmpty(text)) return;

        binding.etMessage.setText("");
        String msgId = db.collection("messages").document().getId();
        ChatMessage message = new ChatMessage(
                msgId,
                chatRoomId,
                currentUserId,
                doctor.getId(),
                text,
                System.currentTimeMillis()
        );

        db.collection("messages").document(msgId).set(message)
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to send: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (messageListener != null) {
            messageListener.remove();
        }
    }
}
