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
import androidx.appcompat.app.AlertDialog;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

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

    // Componenti grafici della card coaching intelligente
    private MaterialCardView cardSmartCoaching;
    private TextView tvSmartCoachTitle;
    private TextView tvSmartCoachMessage;
    private TextView tvSmartCoachScore;
    private TextView tvSmartCoachInfo;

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

        // Card che mostra il consiglio generato dall'algoritmo adattivo
        cardSmartCoaching = view.findViewById(R.id.cardSmartCoaching);

        // Titolo del consiglio intelligente
        tvSmartCoachTitle = view.findViewById(R.id.tvSmartCoachTitle);

        // Messaggio descrittivo del consiglio intelligente
        tvSmartCoachMessage = view.findViewById(R.id.tvSmartCoachMessage);

        // Punteggio tecnico calcolato dall'algoritmo
        tvSmartCoachScore = view.findViewById(R.id.tvSmartCoachScore);

        // Icona testuale "i" che spiega il significato del punteggio
        tvSmartCoachInfo = view.findViewById(R.id.tvSmartCoachInfo);

        // Mostro una spiegazione quando l'utente tocca la "i"
        tvSmartCoachInfo.setOnClickListener(v -> showSmartCoachScoreInfo());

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

        // Carico nome utente e obiettivo nella Home
        loadUserInfo(currentUser);

        // Carico il numero totale di allenamenti completati
        loadTotalCompletedWorkouts(currentUser);

        // Controllo se mostrare il banner del premio amicizia
        loadFriendRewardBanner(currentUser);

        // Carico il consiglio intelligente basato su storico, obiettivo e costanza
        loadSmartCoachingRecommendation(currentUser);

        // Carico la bacheca aggiornamenti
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

    // Genero codice invito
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

    // Carico i dati necessari per generare il consiglio intelligente
    private void loadSmartCoachingRecommendation(FirebaseUser currentUser) {

        // Mostro un testo temporaneo mentre Firebase carica i dati
        tvSmartCoachTitle.setText("Analisi in corso...");
        tvSmartCoachMessage.setText("FitTrack sta controllando il tuo storico per suggerirti cosa fare oggi.");
        tvSmartCoachScore.setText("Punteggio algoritmo: --");

        // Leggo il profilo utente per recuperare l'obiettivo settimanale
        db.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(userSnapshot -> {

                    // Recupero l'obiettivo settimanale salvato nel profilo
                    int weeklyGoal = getIntValue(userSnapshot, "weeklyWorkoutGoal", 3);

                    // Dopo aver letto il profilo, carico gli allenamenti completati
                    loadTrainingDataForSmartCoach(currentUser, weeklyGoal);
                })
                .addOnFailureListener(e -> {

                    // Se il profilo non viene letto, uso un obiettivo standard
                    loadTrainingDataForSmartCoach(currentUser, 3);
                });
    }

    // Carico gli allenamenti completati dall'app
    private void loadTrainingDataForSmartCoach(FirebaseUser currentUser, int weeklyGoal) {

        // Calcolo l'inizio della settimana corrente
        long weekStartMillis = getCurrentWeekStartMillis();

        // Calcolo la fine della settimana corrente
        long weekEndMillis = weekStartMillis + TimeUnit.DAYS.toMillis(7);

        // Leggo gli allenamenti completati dell'utente
        db.collection("users")
                .document(currentUser.getUid())
                .collection("completed_workouts")
                .get()
                .addOnSuccessListener(workoutSnapshots -> {

                    // Numero di allenamenti completati nella settimana corrente
                    int workoutsThisWeek = 0;

                    // Data dell'ultimo allenamento trovato
                    long lastTrainingMillis = -1;

                    // Giorni in cui l'utente si è allenato, usati per calcolare la costanza
                    Set<String> trainingDays = new HashSet<>();

                    // Analizzo ogni allenamento completato salvato su Firestore
                    for (QueryDocumentSnapshot document : workoutSnapshots) {

                        // Recupero la data dell'allenamento
                        long workoutMillis = getDocumentDateMillis(document);

                        // Se la data non è valida, ignoro questo documento
                        if (workoutMillis <= 0) {
                            continue;
                        }

                        // Aggiorno l'ultimo allenamento se questo documento è più recente
                        if (workoutMillis > lastTrainingMillis) {
                            lastTrainingMillis = workoutMillis;
                        }

                        // Salvo il giorno dell'allenamento per il calcolo dei giorni consecutivi
                        trainingDays.add(getDayKey(workoutMillis));

                        // Conto solo gli allenamenti che appartengono alla settimana corrente
                        if (workoutMillis >= weekStartMillis && workoutMillis < weekEndMillis) {
                            workoutsThisWeek++;
                        }
                    }

                    // Dopo gli allenamenti completati, carico anche le attività manuali del calendario
                    loadManualActivitiesForSmartCoach(
                            currentUser,
                            weeklyGoal,
                            workoutsThisWeek,
                            lastTrainingMillis,
                            trainingDays,
                            weekStartMillis,
                            weekEndMillis
                    );
                })
                .addOnFailureListener(e -> {

                    // Se la lettura degli allenamenti fallisce, provo comunque con le attività manuali
                    loadManualActivitiesForSmartCoach(
                            currentUser,
                            weeklyGoal,
                            0,
                            -1,
                            new HashSet<>(),
                            weekStartMillis,
                            weekEndMillis
                    );
                });
    }

    // Carico le attività manuali del calendario
    private void loadManualActivitiesForSmartCoach(
            FirebaseUser currentUser,
            int weeklyGoal,
            int workoutsThisWeek,
            long lastTrainingMillis,
            Set<String> trainingDays,
            long weekStartMillis,
            long weekEndMillis
    ) {

        // Uso un array per poter aggiornare il valore dentro la lambda
        final long[] latestTrainingMillis = {lastTrainingMillis};

        // Leggo le attività manuali salvate dall'utente
        db.collection("users")
                .document(currentUser.getUid())
                .collection("manual_activities")
                .get()
                .addOnSuccessListener(activitySnapshots -> {

                    // Numero di attività manuali completate nella settimana corrente
                    int manualActivitiesThisWeek = 0;

                    // Analizzo ogni attività manuale salvata su Firestore
                    for (QueryDocumentSnapshot document : activitySnapshots) {

                        // Recupero la data dell'attività manuale
                        long activityMillis = getDocumentDateMillis(document);

                        // Se la data non è valida, ignoro questo documento
                        if (activityMillis <= 0) {
                            continue;
                        }

                        // Aggiorno l'ultimo allenamento se questa attività è più recente
                        if (activityMillis > latestTrainingMillis[0]) {
                            latestTrainingMillis[0] = activityMillis;
                        }

                        // Salvo il giorno dell'attività per il calcolo dei giorni consecutivi
                        trainingDays.add(getDayKey(activityMillis));

                        // Conto solo le attività manuali della settimana corrente
                        if (activityMillis >= weekStartMillis && activityMillis < weekEndMillis) {
                            manualActivitiesThisWeek++;
                        }
                    }

                    // Genero il consiglio finale usando allenamenti app e attività manuali
                    buildAndShowSmartCoachResult(
                            weeklyGoal,
                            workoutsThisWeek,
                            manualActivitiesThisWeek,
                            latestTrainingMillis[0],
                            trainingDays
                    );
                })
                .addOnFailureListener(e -> {

                    // Se fallisce la lettura delle attività manuali, uso solo gli allenamenti app
                    buildAndShowSmartCoachResult(
                            weeklyGoal,
                            workoutsThisWeek,
                            0,
                            latestTrainingMillis[0],
                            trainingDays
                    );
                });
    }

    // Genero il risultato dell'algoritmo e lo mostro nella Home
    private void buildAndShowSmartCoachResult(
            int weeklyGoal,
            int workoutsThisWeek,
            int manualActivitiesThisWeek,
            long lastTrainingMillis,
            Set<String> trainingDays
    ) {

        // Calcolo da quanti giorni l'utente non si allena
        int daysSinceLastTraining = getDaysSinceLastTraining(lastTrainingMillis);

        // Calcolo i giorni consecutivi recenti di attività
        int consecutiveTrainingDays = getRecentConsecutiveTrainingDays(trainingDays);

        // Calcolo quanti giorni mancano alla fine della settimana
        int daysLeftInWeek = getDaysLeftInWeek();

        // Chiamo il motore dell'algoritmo adattivo
        CoachingRecommendation recommendation = SmartCoachingEngine.generateRecommendation(
                weeklyGoal,
                workoutsThisWeek,
                manualActivitiesThisWeek,
                daysSinceLastTraining,
                consecutiveTrainingDays,
                daysLeftInWeek
        );

        // Mostro il titolo generato dall'algoritmo
        tvSmartCoachTitle.setText(recommendation.getTitle());

        // Mostro il messaggio generato dall'algoritmo
        tvSmartCoachMessage.setText(recommendation.getMessage());

        // Mostro il punteggio su scala 0-10 con una descrizione sintetica del range
        tvSmartCoachScore.setText(
                "Punteggio: " + recommendation.getScore() + "/10 · " + getScoreRangeLabel(recommendation.getScore())
        );
    }

    // Restituisce una descrizione breve in base al punteggio calcolato
    private String getScoreRangeLabel(int score) {

        // Range basso: l'utente è in una situazione tranquilla
        if (score <= 2) {
            return "recupero";
        }

        // Range medio-basso: può bastare un allenamento leggero o standard
        if (score <= 5) {
            return "leggero";
        }

        // Range medio-alto: allenamento consigliato
        if (score <= 7) {
            return "consigliato";
        }

        // Range alto: priorità alta, meglio fare un allenamento completo
        return "priorità alta";
    }

    // Recupera un valore intero da Firestore
    private int getIntValue(DocumentSnapshot documentSnapshot, String fieldName, int defaultValue) {

        // Recupero il valore del campo richiesto
        Object value = documentSnapshot.get(fieldName);

        // Se il valore è numerico, lo converto in intero
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }

        // Se il campo non esiste o non è numerico, uso il valore predefinito
        return defaultValue;
    }

    // Recupera la data di un documento Firestore in millisecondi
    private long getDocumentDateMillis(DocumentSnapshot document) {

        // Provo prima con il campo usato dagli allenamenti completati
        Object value = document.get("completedAt");

        // Se completedAt non esiste, provo con createdAt
        if (value == null) {
            value = document.get("createdAt");
        }

        // Se createdAt non esiste, provo con dateMillis
        if (value == null) {
            value = document.get("dateMillis");
        }

        // Se dateMillis non esiste, provo con date
        if (value == null) {
            value = document.get("date");
        }

        // Gestione date Firestore di tipo Timestamp
        if (value instanceof Timestamp) {
            return ((Timestamp) value).toDate().getTime();
        }

        // Gestione date Java di tipo Date
        if (value instanceof Date) {
            return ((Date) value).getTime();
        }

        // Gestione date salvate come numero in millisecondi
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }

        // Gestione date salvate come stringa nel formato yyyy-MM-dd
        if (value instanceof String) {
            return parseDateStringToMillis((String) value);
        }

        // Se nessun formato è valido, restituisco -1
        return -1;
    }

    // Converte una data testuale in millisecondi
    private long parseDateStringToMillis(String dateString) {

        try {
            // Formato previsto per date semplici salvate come stringa
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

            // Converto la stringa in oggetto Date
            Date parsedDate = formatter.parse(dateString);

            // Se la conversione riesce, restituisco i millisecondi
            if (parsedDate != null) {
                return parsedDate.getTime();
            }

        } catch (Exception ignored) {
            // Se la data non è valida, ignoro l'errore e restituisco -1
        }

        // Data non valida
        return -1;
    }

    // Calcola l'inizio della settimana corrente, usando lunedì come primo giorno
    private long getCurrentWeekStartMillis() {

        // Creo un calendario impostato alla data attuale
        Calendar calendar = Calendar.getInstance();

        // Azzero ora, minuti, secondi e millisecondi
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        // Recupero il giorno della settimana secondo il calendario Java
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);

        // Normalizzo il giorno: lunedì = 1, domenica = 7
        int normalizedDay = dayOfWeek == Calendar.SUNDAY ? 7 : dayOfWeek - 1;

        // Torno indietro fino al lunedì della settimana corrente
        calendar.add(Calendar.DAY_OF_MONTH, -(normalizedDay - 1));

        // Restituisco l'inizio della settimana in millisecondi
        return calendar.getTimeInMillis();
    }

    // Calcola quanti giorni sono passati dall'ultimo allenamento
    private int getDaysSinceLastTraining(long lastTrainingMillis) {

        // Se non esiste uno storico valido, restituisco -1
        if (lastTrainingMillis <= 0) {
            return -1;
        }

        // Calcolo la differenza tra oggi e l'ultimo allenamento
        long diffMillis = System.currentTimeMillis() - lastTrainingMillis;

        // Converto la differenza da millisecondi a giorni
        return (int) TimeUnit.MILLISECONDS.toDays(diffMillis);
    }

    // Calcola quanti giorni mancano alla fine della settimana
    private int getDaysLeftInWeek() {

        // Creo un calendario impostato alla data attuale
        Calendar calendar = Calendar.getInstance();

        // Recupero il giorno della settimana
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);

        // Normalizzo il giorno: lunedì = 1, domenica = 7
        int normalizedDay = dayOfWeek == Calendar.SUNDAY ? 7 : dayOfWeek - 1;

        // Restituisco quanti giorni mancano alla domenica
        return 7 - normalizedDay;
    }

    // Calcola i giorni consecutivi recenti di attività
    private int getRecentConsecutiveTrainingDays(Set<String> trainingDays) {

        // Prima provo a contare una serie consecutiva fino a oggi
        int todayStreak = countConsecutiveDaysFromOffset(trainingDays, 0);

        // Se oggi non c'è attività, provo a contare una serie fino a ieri
        if (todayStreak == 0) {
            return countConsecutiveDaysFromOffset(trainingDays, 1);
        }

        // Restituisco la serie consecutiva trovata
        return todayStreak;
    }

    // Conta i giorni consecutivi partendo da oggi o da ieri
    private int countConsecutiveDaysFromOffset(Set<String> trainingDays, int startOffsetDays) {

        // Creo un calendario impostato alla data attuale
        Calendar calendar = Calendar.getInstance();

        // Sposto il punto di partenza indietro di startOffsetDays giorni
        calendar.add(Calendar.DAY_OF_MONTH, -startOffsetDays);

        // Contatore dei giorni consecutivi
        int consecutiveDays = 0;

        // Controllo al massimo gli ultimi 7 giorni
        for (int i = 0; i < 7; i++) {

            // Creo la chiave del giorno corrente
            String dayKey = getDayKey(calendar.getTimeInMillis());

            // Se il giorno è presente nello storico, aumento la serie
            if (trainingDays.contains(dayKey)) {
                consecutiveDays++;

                // Passo al giorno precedente
                calendar.add(Calendar.DAY_OF_MONTH, -1);
            } else {

                // Appena manca un giorno, la serie consecutiva finisce
                break;
            }
        }

        // Restituisco il numero di giorni consecutivi trovati
        return consecutiveDays;
    }

    // Genera una chiave testuale per confrontare i giorni senza considerare l'orario
    private String getDayKey(long millis) {

        // Creo un calendario usando i millisecondi ricevuti
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(millis);

        // Uso anno e giorno dell'anno per identificare il giorno in modo semplice
        return calendar.get(Calendar.YEAR) + "-" + calendar.get(Calendar.DAY_OF_YEAR);
    }

    // Mostra una spiegazione del punteggio del coaching intelligente
    private void showSmartCoachScoreInfo() {

        // Creo una finestra informativa semplice per spiegare il calcolo
        new AlertDialog.Builder(requireContext())
                .setTitle("Come viene calcolato il punteggio")
                .setMessage(
                        "Il punteggio indica quanto FitTrack ti consiglia di allenarti oggi.\n\n" +
                                "Viene calcolato considerando:\n" +
                                "- obiettivo settimanale;\n" +
                                "- allenamenti completati questa settimana;\n" +
                                "- attività manuali inserite nel calendario;\n" +
                                "- giorni di inattività;\n" +
                                "- giorni consecutivi di allenamento;\n" +
                                "- giorni rimasti nella settimana.\n\n" +
                                "Range del punteggio:\n" +
                                "0-2: recupero o situazione tranquilla;\n" +
                                "3-5: allenamento leggero o standard;\n" +
                                "6-7: allenamento consigliato;\n" +
                                "8-10: priorità alta, meglio un allenamento completo.\n\n"
                )
                .setPositiveButton("OK", null)
                .show();
    }
}