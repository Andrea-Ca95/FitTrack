package com.MrGhittu.fittrack;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class TrainingCalendarFragment extends Fragment {

    // Componenti grafici
    private TextView tvCurrentMonth;
    private Button btnPreviousMonth;
    private Button btnNextMonth;
    private LinearLayout layoutCalendarGrid;

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    // Calendario corrente
    private Calendar currentMonthCalendar;

    // Date marcate
    private final Set<String> appWorkoutDates = new HashSet<>();
    private final Set<String> manualActivityDates = new HashSet<>();
    private final Map<String, String> manualActivityDocumentIds = new HashMap<>();

    // Formatter date
    private final SimpleDateFormat dateKeyFormat =
            new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    private final SimpleDateFormat monthTitleFormat =
            new SimpleDateFormat("MMMM yyyy", Locale.getDefault());

    public TrainingCalendarFragment() {
        // Costruttore
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Collego il layout al fragment
        View view = inflater.inflate(R.layout.fragment_training_calendar, container, false);

        // Collego componenti XML
        tvCurrentMonth = view.findViewById(R.id.tvCurrentMonth);
        btnPreviousMonth = view.findViewById(R.id.btnPreviousMonth);
        btnNextMonth = view.findViewById(R.id.btnNextMonth);
        layoutCalendarGrid = view.findViewById(R.id.layoutCalendarGrid);

        // Inizializzo Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Imposto mese corrente
        currentMonthCalendar = Calendar.getInstance();
        currentMonthCalendar.set(Calendar.DAY_OF_MONTH, 1);

        // Gestisco cambio mese
        setupMonthButtons();

        // Carico dati calendario
        loadCalendarData();

        return view;
    }

    // Gestisco pulsanti mese precedente e successivo
    private void setupMonthButtons() {

        btnPreviousMonth.setOnClickListener(v -> {
            currentMonthCalendar.add(Calendar.MONTH, -1);
            loadCalendarData();
        });

        btnNextMonth.setOnClickListener(v -> {
            currentMonthCalendar.add(Calendar.MONTH, 1);
            loadCalendarData();
        });
    }

    // Carico allenamenti app e attività manuali
    private void loadCalendarData() {

        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(requireContext(), "Utente non autenticato", Toast.LENGTH_SHORT).show();
            renderCalendar();
            return;
        }

        // Pulisco dati locali
        appWorkoutDates.clear();
        manualActivityDates.clear();
        manualActivityDocumentIds.clear();

        // Aggiorno titolo mese
        tvCurrentMonth.setText(capitalize(monthTitleFormat.format(currentMonthCalendar.getTime())));

        // Carico allenamenti completati dall'app
        db.collection("users")
                .document(currentUser.getUid())
                .collection("completed_workouts")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    String currentMonthKey = getCurrentMonthKey();

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Long completedAt = document.getLong("completedAt");

                        if (completedAt == null) {
                            continue;
                        }

                        String dateKey = dateKeyFormat.format(new Date(completedAt));

                        if (dateKey.startsWith(currentMonthKey)) {
                            appWorkoutDates.add(dateKey);
                        }
                    }

                    // Dopo gli allenamenti carico le attività manuali
                    loadManualActivities(currentUser);
                })
                .addOnFailureListener(e -> {
                    loadManualActivities(currentUser);
                });
    }

    // Carico attività manuali
    private void loadManualActivities(FirebaseUser currentUser) {

        db.collection("users")
                .document(currentUser.getUid())
                .collection("manual_activities")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    String currentMonthKey = getCurrentMonthKey();

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        String dateKey = document.getString("dateKey");

                        if (dateKey == null || !dateKey.startsWith(currentMonthKey)) {
                            continue;
                        }

                        manualActivityDates.add(dateKey);
                        manualActivityDocumentIds.put(dateKey, document.getId());
                    }

                    renderCalendar();
                })
                .addOnFailureListener(e -> {
                    renderCalendar();
                });
    }

    // Disegno calendario mensile
    private void renderCalendar() {

        layoutCalendarGrid.removeAllViews();

        addWeekHeader();

        Calendar monthCalendar = (Calendar) currentMonthCalendar.clone();
        int maxDay = monthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH);

        int firstDayOfWeek = monthCalendar.get(Calendar.DAY_OF_WEEK);
        int blankCells = firstDayOfWeek - Calendar.MONDAY;

        if (blankCells < 0) {
            blankCells += 7;
        }

        LinearLayout currentRow = createCalendarRow();

        // Celle vuote prima del giorno 1
        for (int i = 0; i < blankCells; i++) {
            currentRow.addView(createEmptyDayCell());
        }

        // Celle dei giorni
        for (int day = 1; day <= maxDay; day++) {

            if (currentRow.getChildCount() == 7) {
                layoutCalendarGrid.addView(currentRow);
                currentRow = createCalendarRow();
            }

            currentRow.addView(createDayCell(day));
        }

        // Celle vuote finali
        while (currentRow.getChildCount() < 7) {
            currentRow.addView(createEmptyDayCell());
        }

        layoutCalendarGrid.addView(currentRow);
    }

    // Aggiungo intestazione giorni settimana
    private void addWeekHeader() {

        LinearLayout headerRow = createCalendarRow();

        String[] days = {"Lun", "Mar", "Mer", "Gio", "Ven", "Sab", "Dom"};

        for (String day : days) {
            TextView textView = new TextView(requireContext());
            textView.setText(day);
            textView.setGravity(Gravity.CENTER);
            textView.setTextSize(13);
            textView.setTypeface(textView.getTypeface(), android.graphics.Typeface.BOLD);

            headerRow.addView(textView, createCellParams(dp(34)));
        }

        layoutCalendarGrid.addView(headerRow);
    }

    // Creo riga calendario
    private LinearLayout createCalendarRow() {
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        return row;
    }

    // Creo cella vuota con le stesse dimensioni delle celle giorno
    private View createEmptyDayCell() {
        TextView emptyView = new TextView(requireContext());
        emptyView.setText("");
        emptyView.setBackgroundColor(Color.parseColor("#F4F4F4"));
        emptyView.setLayoutParams(createCellParams(dp(72)));
        return emptyView;
    }

    // Creo cella giorno
    private View createDayCell(int day) {

        String dateKey = createDateKey(day);

        boolean hasAppWorkout = appWorkoutDates.contains(dateKey);
        boolean hasManualActivity = manualActivityDates.contains(dateKey);

        LinearLayout dayCell = new LinearLayout(requireContext());
        dayCell.setOrientation(LinearLayout.VERTICAL);
        dayCell.setGravity(Gravity.CENTER);
        dayCell.setPadding(dp(2), dp(4), dp(2), dp(4));
        dayCell.setBackgroundColor(Color.parseColor("#F4F4F4"));

        dayCell.setLayoutParams(createCellParams(dp(72)));

        // Numero giorno
        TextView dayNumber = new TextView(requireContext());
        dayNumber.setText(String.valueOf(day));
        dayNumber.setGravity(Gravity.CENTER);
        dayNumber.setTextSize(14);
        dayNumber.setTextColor(Color.BLACK);

        dayCell.addView(dayNumber);

        // Riga marker
        LinearLayout markerRow = new LinearLayout(requireContext());
        markerRow.setGravity(Gravity.CENTER);
        markerRow.setOrientation(LinearLayout.HORIZONTAL);

        if (hasAppWorkout) {
            markerRow.addView(createMarker("X", "#1FC896"));
        }

        if (hasManualActivity) {
            markerRow.addView(createMarker("X", "#2196F3"));
        }

        dayCell.addView(markerRow);

        // Click giorno
        dayCell.setOnClickListener(v -> handleDayClick(dateKey, hasAppWorkout, hasManualActivity));

        return dayCell;
    }

    // Creo marker X
    private TextView createMarker(String text, String color) {
        TextView marker = new TextView(requireContext());
        marker.setText(text);
        marker.setTextColor(Color.parseColor(color));
        marker.setTextSize(18);
        marker.setTypeface(marker.getTypeface(), android.graphics.Typeface.BOLD);
        marker.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(dp(2), 0, dp(2), 0);
        marker.setLayoutParams(params);

        return marker;
    }

    // Gestisco tap sul giorno
    private void handleDayClick(String dateKey, boolean hasAppWorkout, boolean hasManualActivity) {

        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(requireContext(), "Utente non autenticato", Toast.LENGTH_SHORT).show();
            return;
        }

        // Se esiste attività manuale, la rimuovo senza conferma
        if (hasManualActivity) {
            removeManualActivity(currentUser, dateKey);
            return;
        }

        // Se esiste solo allenamento app, non lo rimuovo dal calendario
        if (hasAppWorkout) {
            Toast.makeText(
                    requireContext(),
                    "Allenamento registrato dall'app. Per rimuoverlo, elimina l'allenamento dallo storico.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        // Se giorno vuoto, aggiungo attività manuale
        addManualActivity(currentUser, dateKey);
    }

    // Aggiungo attività manuale
    private void addManualActivity(FirebaseUser currentUser, String dateKey) {

        Map<String, Object> data = new HashMap<>();
        data.put("dateKey", dateKey);
        data.put("activityName", "Attività esterna");
        data.put("createdAt", System.currentTimeMillis());

        db.collection("users")
                .document(currentUser.getUid())
                .collection("manual_activities")
                .add(data)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(requireContext(), "Attività manuale aggiunta", Toast.LENGTH_SHORT).show();
                    loadCalendarData();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(requireContext(), "Errore aggiunta attività", Toast.LENGTH_SHORT).show();
                });
    }

    // Rimuovo attività manuale senza conferma
    private void removeManualActivity(FirebaseUser currentUser, String dateKey) {

        String documentId = manualActivityDocumentIds.get(dateKey);

        if (documentId == null) {
            Toast.makeText(requireContext(), "Attività manuale non trovata", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("users")
                .document(currentUser.getUid())
                .collection("manual_activities")
                .document(documentId)
                .delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(requireContext(), "Attività manuale rimossa", Toast.LENGTH_SHORT).show();
                    loadCalendarData();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(requireContext(), "Errore rimozione attività", Toast.LENGTH_SHORT).show();
                });
    }

    // Creo id data yyyy-MM-dd
    private String createDateKey(int day) {
        int year = currentMonthCalendar.get(Calendar.YEAR);
        int month = currentMonthCalendar.get(Calendar.MONTH) + 1;

        return String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month, day);
    }

    // Chiave mese yyyy-MM
    private String getCurrentMonthKey() {
        int year = currentMonthCalendar.get(Calendar.YEAR);
        int month = currentMonthCalendar.get(Calendar.MONTH) + 1;

        return String.format(Locale.getDefault(), "%04d-%02d", year, month);
    }

    // Parametri cella
    private LinearLayout.LayoutParams createCellParams(int height) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                0,
                height,
                1
        );

        params.setMargins(dp(2), dp(2), dp(2), dp(2));

        return params;
    }

    // Prima lettera maiuscola
    private String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }

        return text.substring(0, 1).toUpperCase(Locale.ROOT) + text.substring(1);
    }

    // Conversione dp in pixel
    private int dp(int value) {
        return (int) (value * requireContext().getResources().getDisplayMetrics().density);
    }
}