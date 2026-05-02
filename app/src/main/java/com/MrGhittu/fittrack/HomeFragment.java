package com.MrGhittu.fittrack;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class HomeFragment extends Fragment {

    // Componenti grafici
    private TextView tvHomeWelcome;
    private TextView tvTotalCompletedWorkouts;
    private TextView tvInviteCode;
    private ImageView imgInviteQr;
    private TextView tvNewsEmpty;
    private LinearLayout layoutNewsList;

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    public HomeFragment() {
        // Costruttore vuoto richiesto
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Collego layout al fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Collego componenti XML
        initViews(view);

        // Inizializzo Firebase
        setupFirebase();

        // Carico dati Home
        loadHomeData();

        return view;
    }

    // Collego componenti XML
    private void initViews(View view) {
        tvHomeWelcome = view.findViewById(R.id.tvHomeWelcome);
        tvTotalCompletedWorkouts = view.findViewById(R.id.tvTotalCompletedWorkouts);
        tvInviteCode = view.findViewById(R.id.tvInviteCode);
        imgInviteQr = view.findViewById(R.id.imgInviteQr);
        tvNewsEmpty = view.findViewById(R.id.tvNewsEmpty);
        layoutNewsList = view.findViewById(R.id.layoutNewsList);
    }

    // Inizializzo Firebase Auth e Firestore
    private void setupFirebase() {
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    // Carico tutti i dati della Home
    private void loadHomeData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(requireContext(), "Utente non autenticato", Toast.LENGTH_SHORT).show();
            return;
        }

        loadUserInfo(currentUser);
        loadTotalCompletedWorkouts(currentUser);
        loadOrCreateInviteCode(currentUser);
        loadNewsBoard();
    }

    // Carico nome utente
    private void loadUserInfo(FirebaseUser currentUser) {
        db.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    String name = documentSnapshot.getString("name");
                    String goal = documentSnapshot.getString("goal");

                    if (name == null || name.trim().isEmpty()) {
                        name = "utente";
                    }

                    if (goal == null || goal.trim().isEmpty()) {
                        tvHomeWelcome.setText("Bentornato, " + name);
                    } else {
                        tvHomeWelcome.setText("Bentornato, " + name + " · Obiettivo: " + goal);
                    }
                })
                .addOnFailureListener(e -> {
                    tvHomeWelcome.setText("Bentornato");
                });
    }

    // Carico totale allenamenti completati
    private void loadTotalCompletedWorkouts(FirebaseUser currentUser) {
        db.collection("users")
                .document(currentUser.getUid())
                .collection("completed_workouts")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    tvTotalCompletedWorkouts.setText(String.valueOf(queryDocumentSnapshots.size()));
                })
                .addOnFailureListener(e -> {
                    tvTotalCompletedWorkouts.setText("0");
                });
    }

    // Carico o creo codice invito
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

    // Salvo codice invito su user e invite_codes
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
                .addOnFailureListener(e -> {
                    showInviteCode(inviteCode);
                });
    }

    // Mostro codice e QR
    private void showInviteCode(String inviteCode) {
        tvInviteCode.setText("Codice invito: " + inviteCode);

        String inviteLink = "https://fittrack.app/invite?ref=" + inviteCode;
        Bitmap qrBitmap = generateQrBitmap(inviteLink, 640, 640);

        if (qrBitmap != null) {
            imgInviteQr.setImageBitmap(qrBitmap);
        }
    }

    // Genero codice invito stabile
    private String generateInviteCode(String uid) {
        long hash = Math.abs((long) uid.hashCode());
        return "FT" + String.format(Locale.getDefault(), "%06d", hash % 1000000);
    }

    // Genero Bitmap QR
    private Bitmap generateQrBitmap(String content, int width, int height) {
        try {
            BitMatrix bitMatrix = new MultiFormatWriter()
                    .encode(content, BarcodeFormat.QR_CODE, width, height);

            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);

            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    bitmap.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }

            return bitmap;
        } catch (Exception e) {
            return null;
        }
    }

    // Carico bacheca da Firestore
    private void loadNewsBoard() {
        db.collection("app_news")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    layoutNewsList.removeAllViews();

                    boolean hasActiveNews = false;

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {

                        Boolean isActive = document.getBoolean("isActive");

                        // Mostro solo le news attive
                        if (isActive == null || !isActive) {
                            continue;
                        }

                        String title = document.getString("title");
                        String message = document.getString("message");

                        addNewsItem(title, message);
                        hasActiveNews = true;
                    }

                    if (hasActiveNews) {
                        tvNewsEmpty.setVisibility(View.GONE);
                    } else {
                        showDefaultNews();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(
                            requireContext(),
                            "Errore lettura bacheca: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                    showDefaultNews();
                });
    }

    // News locali di fallback
    private void showDefaultNews() {
        layoutNewsList.removeAllViews();
        tvNewsEmpty.setVisibility(View.GONE);

        addNewsItem(
                "Nuova Home Dashboard",
                "Ora puoi vedere allenamenti completati, invito amico e bacheca aggiornamenti."
        );

        addNewsItem(
                "In arrivo",
                "Sistema inviti con premio amicizia e icona profilo dedicata."
        );
    }

    // Aggiungo una news alla bacheca
    private void addNewsItem(String title, String message) {
        if (title == null || title.trim().isEmpty()) {
            title = "Aggiornamento";
        }

        if (message == null || message.trim().isEmpty()) {
            message = "Nuova comunicazione disponibile.";
        }

        MaterialCardView newsCard = new MaterialCardView(requireContext());
        newsCard.setRadius(dp(14));
        newsCard.setCardElevation(dp(2));
        newsCard.setUseCompatPadding(true);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, dp(10));
        newsCard.setLayoutParams(cardParams);

        LinearLayout content = new LinearLayout(requireContext());
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(14), dp(16), dp(14));

        TextView tvTitle = new TextView(requireContext());
        tvTitle.setText(title);
        tvTitle.setTextSize(17);
        tvTitle.setTypeface(tvTitle.getTypeface(), android.graphics.Typeface.BOLD);

        TextView tvMessage = new TextView(requireContext());
        tvMessage.setText(message);
        tvMessage.setTextSize(15);

        LinearLayout.LayoutParams messageParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        messageParams.setMargins(0, dp(6), 0, 0);

        content.addView(tvTitle);
        content.addView(tvMessage, messageParams);

        newsCard.addView(content);
        layoutNewsList.addView(newsCard);
    }

    // Conversione dp in pixel
    private int dp(int value) {
        return (int) (value * requireContext().getResources().getDisplayMetrics().density);
    }
}