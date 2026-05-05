package com.MrGhittu.fittrack;

import android.os.Bundle;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.widget.ImageButton;
import android.widget.Button;
import android.widget.Toast;
import android.widget.LinearLayout;
import android.widget.TextView;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;


import androidx.navigation.Navigation;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;


import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class HomeFragment extends Fragment {

    // Componenti grafici
    private TextView tvHomeWelcome;
    private TextView tvTotalCompletedWorkouts;
    private TextView tvNewsEmpty;
    private LinearLayout layoutNewsList;
    private ImageButton btnOpenInviteFriend;
    private MaterialCardView cardInviteFriend;

    // Pulsanti promemoria allenamento
    private Button btnEnableWorkoutReminder;
    private Button btnDisableWorkoutReminder;
    private Button btnTestWorkoutReminder;

    // Premio amicizia in Home
    private MaterialCardView cardFriendReward;
    private TextView tvFriendRewardMessage;

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    public HomeFragment() {
        // Costruttore
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        // Collego layout al fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Collego componenti XML
        initViews(view);

        // Inizializzo Firebase
        setupFirebase();

        // Carico dati Home
        loadHomeData();

        // Gestisco click card invito
        setupInviteCardClick(view);

        // Gestisco i pulsanti del promemoria allenamento
        setupWorkoutReminderButtons();

        return view;
    }

    // Apro la schermata dedicata all'invito amico
    private void setupInviteCardClick(View rootView) {

        cardInviteFriend.setOnClickListener(v -> {
            Navigation.findNavController(rootView).navigate(R.id.inviteFriendFragment);
        });

        btnOpenInviteFriend.setOnClickListener(v -> {
            Navigation.findNavController(rootView).navigate(R.id.inviteFriendFragment);
        });
    }

    // Collego tutti i componenti XML della Home
    private void initViews(View view) {

        // Testo di benvenuto con nome utente e obiettivo
        tvHomeWelcome = view.findViewById(R.id.tvHomeWelcome);

        // Numero totale degli allenamenti completati
        tvTotalCompletedWorkouts = view.findViewById(R.id.tvTotalCompletedWorkouts);

        // Testo mostrato quando non ci sono news nella bacheca
        tvNewsEmpty = view.findViewById(R.id.tvNewsEmpty);

        // Contenitore verticale dove vengono aggiunte le news della bacheca
        layoutNewsList = view.findViewById(R.id.layoutNewsList);

        // Card mostrata quando l'utente ha ottenuto il premio Amicizia
        cardFriendReward = view.findViewById(R.id.cardFriendReward);

        // Messaggio descrittivo del premio Amicizia ottenuto
        tvFriendRewardMessage = view.findViewById(R.id.tvFriendRewardMessage);

        // Card della Home che apre la schermata Invita un amico
        cardInviteFriend = view.findViewById(R.id.cardInviteFriend);

        // Pulsante con icona omino + per aprire la schermata Invita un amico
        btnOpenInviteFriend = view.findViewById(R.id.btnOpenInviteFriend);

        // Pulsante che attiva il promemoria giornaliero tramite WorkManager
        btnEnableWorkoutReminder = view.findViewById(R.id.btnEnableWorkoutReminder);

        // Pulsante che disattiva il promemoria giornaliero programmato
        btnDisableWorkoutReminder = view.findViewById(R.id.btnDisableWorkoutReminder);

        // Pulsante che programma una notifica di test dopo 15 secondi
        btnTestWorkoutReminder = view.findViewById(R.id.btnTestWorkoutReminder);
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
        loadFriendRewardBanner(currentUser);
        loadNewsBoard();
    }

    // Mostro banner se l'utente ha ottenuto il premio Amico invitato
    private void loadFriendRewardBanner(FirebaseUser currentUser) {
        db.collection("users")
                .document(currentUser.getUid())
                .collection("badges")
                .document("friend_invite")
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    if (documentSnapshot.exists()) {
                        cardFriendReward.setVisibility(View.VISIBLE);
                        tvFriendRewardMessage.setText(
                                "Hai ottenuto il premio Amico invitato. Ora puoi usare l'icona Amicizia dal profilo."
                        );
                    } else {
                        cardFriendReward.setVisibility(View.GONE);
                    }
                })
                .addOnFailureListener(e -> {
                    cardFriendReward.setVisibility(View.GONE);
                });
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

    // Genero codice invito stabile
    private String generateInviteCode(String uid) {
        long hash = Math.abs((long) uid.hashCode());
        return "FT" + String.format(Locale.getDefault(), "%06d", hash % 1000000);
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

    // Gestisco i pulsanti del promemoria allenamento
    private void setupWorkoutReminderButtons() {

        // Attiva il promemoria giornaliero tramite WorkManager
        btnEnableWorkoutReminder.setOnClickListener(v -> {
            WorkoutReminderScheduler.scheduleDailyReminder(requireContext());

            Toast.makeText(
                    requireContext(),
                    "Promemoria intelligente attivato",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // Disattiva il promemoria giornaliero programmato
        btnDisableWorkoutReminder.setOnClickListener(v -> {
            WorkoutReminderScheduler.cancelDailyReminder(requireContext());

            Toast.makeText(
                    requireContext(),
                    "Promemoria intelligente disattivato",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // Programma un controllo di test dopo 15 secondi
        btnTestWorkoutReminder.setOnClickListener(v -> {
            WorkoutReminderScheduler.scheduleTestReminder(requireContext());

            Toast.makeText(
                    requireContext(),
                    "Controllo obiettivo programmato tra 15 secondi",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }
}