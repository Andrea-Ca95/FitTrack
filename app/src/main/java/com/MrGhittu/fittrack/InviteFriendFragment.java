package com.MrGhittu.fittrack;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class InviteFriendFragment extends Fragment {

    private TextView tvInviteFriendCode;
    private TextView tvInviteFriendLink;
    private TextView tvInviteRewardStatus;
    private ImageButton btnInviteFriendCopy;
    private ImageButton btnInviteFriendShare;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private String currentInviteCode = "";
    private String currentInviteLink = "";

    public InviteFriendFragment() {
        // Costruttore vuoto richiesto
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_invite_friend, container, false);

        initViews(view);
        setupFirebase();
        setupClicks();
        loadInviteData();

        return view;
    }

    private void initViews(View view) {
        tvInviteFriendCode = view.findViewById(R.id.tvInviteFriendCode);
        tvInviteFriendLink = view.findViewById(R.id.tvInviteFriendLink);
        tvInviteRewardStatus = view.findViewById(R.id.tvInviteRewardStatus);
        btnInviteFriendCopy = view.findViewById(R.id.btnInviteFriendCopy);
        btnInviteFriendShare = view.findViewById(R.id.btnInviteFriendShare);
    }

    private void setupFirebase() {
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    private void setupClicks() {
        btnInviteFriendCopy.setOnClickListener(v -> copyInviteLinkToClipboard());
        btnInviteFriendShare.setOnClickListener(v -> shareInviteLink());
    }

    private void loadInviteData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(requireContext(), "Utente non autenticato", Toast.LENGTH_SHORT).show();
            return;
        }

        loadOrCreateInviteCode(currentUser);
        loadFriendRewardStatus(currentUser);
    }

    private void loadOrCreateInviteCode(FirebaseUser currentUser) {
        db.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    String inviteCode = documentSnapshot.getString("inviteCode");

                    if (inviteCode == null || inviteCode.trim().isEmpty()) {
                        inviteCode = generateInviteCode(currentUser.getUid());
                        saveInviteCode(currentUser, inviteCode);
                    } else {
                        showInviteCode(inviteCode);
                    }
                })
                .addOnFailureListener(e -> {
                    String fallbackCode = generateInviteCode(currentUser.getUid());
                    showInviteCode(fallbackCode);
                });
    }

    private void saveInviteCode(FirebaseUser currentUser, String inviteCode) {

        Map<String, Object> inviteCodeData = new HashMap<>();
        inviteCodeData.put("ownerUid", currentUser.getUid());
        inviteCodeData.put("createdAt", System.currentTimeMillis());
        inviteCodeData.put("usedCount", 0);

        db.collection("invite_codes")
                .document(inviteCode)
                .set(inviteCodeData)
                .addOnSuccessListener(unused -> {
                    db.collection("users")
                            .document(currentUser.getUid())
                            .update("inviteCode", inviteCode)
                            .addOnSuccessListener(userUpdate -> showInviteCode(inviteCode))
                            .addOnFailureListener(e -> showInviteCode(inviteCode));
                })
                .addOnFailureListener(e -> showInviteCode(inviteCode));
    }

    private void showInviteCode(String inviteCode) {
        currentInviteCode = inviteCode;
        currentInviteLink = "https://fittrack.app/invite?ref=" + inviteCode;

        tvInviteFriendCode.setText("Codice: " + inviteCode);
        tvInviteFriendLink.setText("Link: " + currentInviteLink);
    }

    private void loadFriendRewardStatus(FirebaseUser currentUser) {
        db.collection("users")
                .document(currentUser.getUid())
                .collection("badges")
                .document("friend_invite")
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        tvInviteRewardStatus.setText("Premio già ottenuto. Puoi usare l'icona Amicizia dal profilo.");
                    } else {
                        tvInviteRewardStatus.setText("Invita un amico per sbloccare questa icona profilo.");
                    }
                })
                .addOnFailureListener(e -> {
                    tvInviteRewardStatus.setText("Stato premio non disponibile.");
                });
    }

    private void copyInviteLinkToClipboard() {
        if (currentInviteLink == null || currentInviteLink.trim().isEmpty()) {
            Toast.makeText(requireContext(), "Codice invito non ancora disponibile", Toast.LENGTH_SHORT).show();
            return;
        }

        ClipboardManager clipboardManager =
                (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);

        ClipData clipData = ClipData.newPlainText("Link invito FitTrack", currentInviteLink);
        clipboardManager.setPrimaryClip(clipData);

        Toast.makeText(requireContext(), "Link invito copiato", Toast.LENGTH_SHORT).show();
    }

    private void shareInviteLink() {
        if (currentInviteLink == null || currentInviteLink.trim().isEmpty()) {
            Toast.makeText(requireContext(), "Codice invito non ancora disponibile", Toast.LENGTH_SHORT).show();
            return;
        }

        String shareText =
                "Unisciti a FitTrack con il mio codice invito: "
                        + currentInviteCode
                        + "\n"
                        + currentInviteLink;

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);

        startActivity(Intent.createChooser(shareIntent, "Condividi invito"));
    }

    private String generateInviteCode(String uid) {
        long hash = Math.abs((long) uid.hashCode());
        return "FT" + String.format(Locale.getDefault(), "%06d", hash % 1000000);
    }
}