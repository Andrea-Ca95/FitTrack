package com.MrGhittu.fittrack;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.app.AlertDialog;
import android.widget.ImageView;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.Date;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

public class ProfileFragment extends Fragment {

    // Testi dati account
    private TextView tvProfileName;
    private TextView tvProfileEmail;
    private TextView tvProfileGoal;

    // Campi dati personali
    private Spinner spinnerSex;
    private EditText etAge;
    private EditText etHeight;
    private EditText etWeight;
    private Spinner spinnerActivityLevel;

    // Campi obiettivo settimanale
    private Spinner spinnerWeeklyWorkoutGoal;
    private TextView tvWeeklyWorkoutProgress;
    private TextView tvWeeklyReward;

    // Bottoni
    private Button btnSaveProfile;
    private Button btnLogout;

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    // Dati utente
    private String currentGoal = "";
    private int weeklyCompletedWorkouts = 0;
    // Controllo modifiche profilo
    private boolean isLoadingProfile = true;
    private boolean hasProfileChanges = false;

    // Icona profilo corrente
    private String selectedProfileIcon = "default";

    // Card icona profilo
    private MaterialCardView cardProfileIcon;

    // Stato premio Costanza settimanale
    private boolean hasConsistencyBadge = false;

    // Valori originali caricati dal profilo
    private String originalSex = "";
    private String originalAge = "";
    private String originalHeight = "";
    private String originalWeight = "";
    private String originalActivityLevel = "";
    private String originalWeeklyWorkoutGoal = "";

    // Sezione premi ottenuti
    private TextView tvBadgesEmpty;
    private LinearLayout layoutBadgesList;

    // Icona profilo selezionata
    private ImageView imgSelectedProfileIcon;
    private TextView tvSelectedProfileIconInfo;

    public ProfileFragment() {
        // Costruttore
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Collego il layout al fragment
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // Collego i componenti XML
        initViews(view);

        // Inizializzo Firebase
        setupFirebase();

        // Imposto valori spinner
        setupSpinners();

        // Preparo il rilevamento delle modifiche
        setupChangeListeners();

        // Carico dati profilo
        loadProfileData();

        // Gestisco click bottoni
        setupClicks();

        return view;
    }

    // Imposto listener per mostrare il bottone salva solo dopo modifiche
    private void setupChangeListeners() {

        // Modifiche campi testuali
        addTextWatcher(etAge);
        addTextWatcher(etHeight);
        addTextWatcher(etWeight);

        // Modifiche spinner
        setupSpinnerChangeListener(spinnerSex);
        setupSpinnerChangeListener(spinnerActivityLevel);
        setupSpinnerChangeListener(spinnerWeeklyWorkoutGoal);
    }

    // Aggiungo controllo modifiche su EditText
    private void addTextWatcher(EditText editText) {
        editText.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                markProfileChanged();
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    // Aggiungo controllo modifiche su Spinner
    private void setupSpinnerChangeListener(Spinner spinner) {
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                markProfileChanged();

                // Se cambia l'obiettivo settimanale, aggiorno anche il messaggio premio
                if (!isLoadingProfile && spinner == spinnerWeeklyWorkoutGoal) {
                    updateWeeklyRewardText();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Nessuna azione necessaria
            }
        });
    }

    // Controllo se il profilo è stato modificato
    private void markProfileChanged() {

        // Durante il caricamento iniziale non controllo modifiche
        if (isLoadingProfile) {
            return;
        }

        // Mostro il bottone solo se i dati attuali sono diversi da quelli originali
        if (hasCurrentProfileChanged()) {
            hasProfileChanges = true;
            btnSaveProfile.setVisibility(View.VISIBLE);
        } else {
            hideSaveButton();
        }
    }

    // Salvo i valori attualmente presenti nella schermata come valori originali
    private void saveOriginalProfileSnapshot() {
        originalSex = getSpinnerValue(spinnerSex);
        originalAge = etAge.getText().toString().trim();
        originalHeight = etHeight.getText().toString().trim();
        originalWeight = etWeight.getText().toString().trim();
        originalActivityLevel = getSpinnerValue(spinnerActivityLevel);
        originalWeeklyWorkoutGoal = getSpinnerValue(spinnerWeeklyWorkoutGoal);
    }

    // Controllo se i valori attuali sono diversi da quelli originali
    private boolean hasCurrentProfileChanged() {
        return !originalSex.equals(getSpinnerValue(spinnerSex))
                || !originalAge.equals(etAge.getText().toString().trim())
                || !originalHeight.equals(etHeight.getText().toString().trim())
                || !originalWeight.equals(etWeight.getText().toString().trim())
                || !originalActivityLevel.equals(getSpinnerValue(spinnerActivityLevel))
                || !originalWeeklyWorkoutGoal.equals(getSpinnerValue(spinnerWeeklyWorkoutGoal));
    }

    // Recupero valore selezionato da uno spinner
    private String getSpinnerValue(Spinner spinner) {
        if (spinner == null || spinner.getSelectedItem() == null) {
            return "";
        }

        return spinner.getSelectedItem().toString().trim();
    }

    // Concludo il caricamento iniziale del profilo
    private void finishProfileLoading() {
        isLoadingProfile = false;

        // Salvo lo stato iniziale del profilo dopo il caricamento
        saveOriginalProfileSnapshot();

        // Il bottone deve restare nascosto finché non ci sono modifiche reali
        hideSaveButton();
    }

    // Nascondo il bottone salva
    private void hideSaveButton() {
        hasProfileChanges = false;

        if (btnSaveProfile != null) {
            btnSaveProfile.setVisibility(View.GONE);
        }
    }

    // Collego componenti XML
    private void initViews(View view) {

        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        tvProfileGoal = view.findViewById(R.id.tvProfileGoal);

        // Collego icona profilo selezionata
        imgSelectedProfileIcon = view.findViewById(R.id.imgSelectedProfileIcon);
        tvSelectedProfileIconInfo = view.findViewById(R.id.tvSelectedProfileIconInfo);

        // Collego card icona profilo
        cardProfileIcon = view.findViewById(R.id.cardProfileIcon);

        spinnerSex = view.findViewById(R.id.spinnerSex);
        etAge = view.findViewById(R.id.etAge);
        etHeight = view.findViewById(R.id.etHeight);
        etWeight = view.findViewById(R.id.etWeight);
        spinnerActivityLevel = view.findViewById(R.id.spinnerActivityLevel);

        spinnerWeeklyWorkoutGoal = view.findViewById(R.id.spinnerWeeklyWorkoutGoal);
        tvWeeklyWorkoutProgress = view.findViewById(R.id.tvWeeklyWorkoutProgress);
        tvWeeklyReward = view.findViewById(R.id.tvWeeklyReward);

        // Collego sezione premi
        tvBadgesEmpty = view.findViewById(R.id.tvBadgesEmpty);
        layoutBadgesList = view.findViewById(R.id.layoutBadgesList);

        btnSaveProfile = view.findViewById(R.id.btnSaveProfile);
        btnLogout = view.findViewById(R.id.btnLogout);
    }

    // Inizializzo Firebase Auth e Firestore
    private void setupFirebase() {
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    // Imposto i valori degli spinner
    private void setupSpinners() {

        // Valori sesso
        String[] sexValues = {
                "Uomo",
                "Donna",
                "Altro",
                "Preferisco non dirlo"
        };

        // Valori livello attività
        String[] activityValues = {
                "Sedentario",
                "Leggermente attivo",
                "Moderatamente attivo",
                "Molto attivo",
                "Atleta"
        };

        // Valori obiettivo settimanale
        String[] weeklyGoalValues = {
                "1",
                "2",
                "3",
                "4",
                "5",
                "6",
                "7"
        };

        setupSpinnerAdapter(spinnerSex, sexValues);
        setupSpinnerAdapter(spinnerActivityLevel, activityValues);
        setupSpinnerAdapter(spinnerWeeklyWorkoutGoal, weeklyGoalValues);
    }

    // Imposto adapter generico per Spinner
    private void setupSpinnerAdapter(Spinner spinner, String[] values) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                values
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    // Carico dati profilo da Firestore
    private void loadProfileData() {

        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(requireContext(), "Utente non autenticato", Toast.LENGTH_SHORT).show();
            return;
        }

        // Mostro email da Firebase Auth
        String email = currentUser.getEmail();
        if (email == null || email.trim().isEmpty()) {
            email = "-";
        }
        tvProfileEmail.setText("Email: " + email);

        // Carico premi ottenuti
        loadBadges(currentUser);

        // Leggo documento utente
        db.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    // Dati account
                    String name = documentSnapshot.getString("name");
                    String goal = documentSnapshot.getString("goal");

                    if (name == null || name.trim().isEmpty()) {
                        name = "-";
                    }

                    if (goal == null || goal.trim().isEmpty()) {
                        goal = "-";
                    }

                    // Icona profilo selezionata
                    String savedProfileIcon = documentSnapshot.getString("selectedProfileIcon");

                    if (savedProfileIcon != null && !savedProfileIcon.trim().isEmpty()) {
                        selectedProfileIcon = savedProfileIcon;
                    } else {
                        selectedProfileIcon = "default";
                    }

                    // Aggiorno icona profilo mostrata
                    updateSelectedProfileIconView();

                    currentGoal = goal;

                    tvProfileName.setText("Nome: " + name);
                    tvProfileGoal.setText("Obiettivo: " + goal);

                    // Dati personali
                    String sex = documentSnapshot.getString("sex");
                    Long age = documentSnapshot.getLong("age");
                    Double height = documentSnapshot.getDouble("height");
                    Double weight = documentSnapshot.getDouble("weight");
                    String activityLevel = documentSnapshot.getString("activityLevel");
                    Long weeklyWorkoutGoal = documentSnapshot.getLong("weeklyWorkoutGoal");

                    setSpinnerValue(spinnerSex, sex);
                    setSpinnerValue(spinnerActivityLevel, activityLevel);

                    if (age != null && age > 0) {
                        etAge.setText(String.valueOf(age));
                    }

                    if (height != null && height > 0) {
                        etHeight.setText(formatDecimal(height));
                    }

                    if (weight != null && weight > 0) {
                        etWeight.setText(formatDecimal(weight));
                    }

                    if (weeklyWorkoutGoal != null && weeklyWorkoutGoal >= 1 && weeklyWorkoutGoal <= 7) {
                        setSpinnerValue(spinnerWeeklyWorkoutGoal, String.valueOf(weeklyWorkoutGoal));
                    } else {
                        setSpinnerValue(spinnerWeeklyWorkoutGoal, "3");
                    }

                    // Caricamento completato
                    finishProfileLoading();

                    // Carico progresso settimanale dopo aver letto l'obiettivo
                    loadWeeklyWorkoutProgress(currentUser);
                })
                .addOnFailureListener(e -> {
                    finishProfileLoading();

                    Toast.makeText(requireContext(), "Errore caricamento profilo", Toast.LENGTH_SHORT).show();
                    loadWeeklyWorkoutProgress(currentUser);
                });
    }

    // Gestisco click bottoni
    private void setupClicks() {

        btnSaveProfile.setOnClickListener(v -> saveProfileData());

        // Apro scelta icona profilo
        cardProfileIcon.setOnClickListener(v -> showProfileIconSelectionDialog());

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();

            Intent intent = new Intent(requireContext(), StartActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    // Salvo dati profilo su Firestore
    private void saveProfileData() {

        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(requireContext(), "Utente non autenticato", Toast.LENGTH_SHORT).show();
            return;
        }

        String sex = spinnerSex.getSelectedItem().toString();
        String activityLevel = spinnerActivityLevel.getSelectedItem().toString();
        int weeklyWorkoutGoal = parseIntOrDefault(spinnerWeeklyWorkoutGoal.getSelectedItem().toString(), 3);

        int age = parseIntOrDefault(etAge.getText().toString(), 0);
        double height = parseDoubleOrDefault(etHeight.getText().toString(), 0);
        double weight = parseDoubleOrDefault(etWeight.getText().toString(), 0);

        if (age <= 0) {
            Toast.makeText(requireContext(), "Inserisci un'età valida", Toast.LENGTH_SHORT).show();
            return;
        }

        if (height <= 0) {
            Toast.makeText(requireContext(), "Inserisci un'altezza valida", Toast.LENGTH_SHORT).show();
            return;
        }

        if (weight <= 0) {
            Toast.makeText(requireContext(), "Inserisci un peso valido", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> profileUpdates = new HashMap<>();
        profileUpdates.put("sex", sex);
        profileUpdates.put("age", age);
        profileUpdates.put("height", height);
        profileUpdates.put("weight", weight);
        profileUpdates.put("activityLevel", activityLevel);
        profileUpdates.put("weeklyWorkoutGoal", weeklyWorkoutGoal);

        db.collection("users")
                .document(currentUser.getUid())
                .update(profileUpdates)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(requireContext(), "Profilo aggiornato", Toast.LENGTH_SHORT).show();

                    // Aggiorno lo snapshot dopo il salvataggio
                    saveOriginalProfileSnapshot();

                    // Nascondo il bottone dopo il salvataggio
                    hideSaveButton();

                    // Aggiorno il progresso settimanale
                    loadWeeklyWorkoutProgress(currentUser);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(requireContext(), "Errore salvataggio profilo", Toast.LENGTH_SHORT).show();
                });
    }

    // Carico allenamenti completati nella settimana corrente
    private void loadWeeklyWorkoutProgress(FirebaseUser currentUser) {

        long weekStart = getCurrentWeekStartMillis();
        long weekEnd = getCurrentWeekEndMillis();

        db.collection("users")
                .document(currentUser.getUid())
                .collection("completed_workouts")
                .whereGreaterThanOrEqualTo("completedAt", weekStart)
                .whereLessThanOrEqualTo("completedAt", weekEnd)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    weeklyCompletedWorkouts = 0;

                    for (QueryDocumentSnapshot ignored : queryDocumentSnapshots) {
                        weeklyCompletedWorkouts++;
                    }

                    // Aggiorno messaggio premio
                    updateWeeklyRewardText();

                    // Controllo se va assegnato il premio settimanale
                    checkAndSaveWeeklyBadgeIfNeeded(currentUser);
                })
                .addOnFailureListener(e -> {
                    weeklyCompletedWorkouts = 0;
                    updateWeeklyRewardText();
                });
    }

    // Aggiorno testo progresso e premio
    private void updateWeeklyRewardText() {

        int weeklyGoal = parseIntOrDefault(
                spinnerWeeklyWorkoutGoal.getSelectedItem().toString(),
                3
        );

        tvWeeklyWorkoutProgress.setText(
                "Allenamenti completati questa settimana: "
                        + weeklyCompletedWorkouts
                        + " / "
                        + weeklyGoal
        );

        if (weeklyCompletedWorkouts >= weeklyGoal) {
            tvWeeklyReward.setText(
                    "Obiettivo settimanale raggiunto! Ottimo lavoro."
            );
        } else {
            int missingWorkouts = weeklyGoal - weeklyCompletedWorkouts;

            if (missingWorkouts == 1) {
                tvWeeklyReward.setText("Ti manca 1 allenamento per raggiungere l'obiettivo.");
            } else {
                tvWeeklyReward.setText("Ti mancano " + missingWorkouts + " allenamenti per raggiungere l'obiettivo.");
            }
        }
    }

    // Imposto valore selezionato nello spinner
    private void setSpinnerValue(Spinner spinner, String value) {
        if (value == null || value.trim().isEmpty()) {
            return;
        }

        for (int i = 0; i < spinner.getCount(); i++) {
            Object item = spinner.getItemAtPosition(i);

            if (item != null && value.equalsIgnoreCase(item.toString())) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    // Inizio settimana corrente
    private long getCurrentWeekStartMillis() {
        Calendar calendar = Calendar.getInstance(Locale.getDefault());

        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        return calendar.getTimeInMillis();
    }

    // Fine settimana corrente
    private long getCurrentWeekEndMillis() {
        Calendar calendar = Calendar.getInstance(Locale.getDefault());

        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);

        return calendar.getTimeInMillis();
    }

    // Parsing int sicuro
    private int parseIntOrDefault(String value, int defaultValue) {
        if (TextUtils.isEmpty(value)) {
            return defaultValue;
        }

        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    // Parsing double sicuro
    private double parseDoubleOrDefault(String value, double defaultValue) {
        if (TextUtils.isEmpty(value)) {
            return defaultValue;
        }

        try {
            return Double.parseDouble(value.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    // Format decimale semplice
    private String formatDecimal(double value) {
        if (value == (long) value) {
            return String.format(Locale.getDefault(), "%d", (long) value);
        }

        return String.format(Locale.getDefault(), "%.1f", value);
    }

    // Controllo se l'utente ha raggiunto il premio settimanale
    private void checkAndSaveWeeklyBadgeIfNeeded(FirebaseUser currentUser) {

        int weeklyGoal = parseIntOrDefault(
                spinnerWeeklyWorkoutGoal.getSelectedItem().toString(),
                3
        );

        // Se l'obiettivo non è stato raggiunto, non assegno premi
        if (weeklyCompletedWorkouts < weeklyGoal) {
            return;
        }

        String weekKey = getCurrentWeekKey();
        String badgeId = "weekly_goal_" + weekKey;

        DocumentReference badgeReference = db.collection("users")
                .document(currentUser.getUid())
                .collection("badges")
                .document(badgeId);

        // Controllo se il premio esiste già
        badgeReference.get()
                .addOnSuccessListener(documentSnapshot -> {

                    // Evito duplicati nella stessa settimana
                    if (documentSnapshot.exists()) {
                        loadBadges(currentUser);
                        return;
                    }

                    // Creo dati premio
                    Map<String, Object> badgeData = new HashMap<>();
                    badgeData.put("title", "Costanza settimanale");
                    badgeData.put("description", "Hai raggiunto il tuo obiettivo di allenamenti settimanali.");
                    badgeData.put("type", "weekly_goal");
                    badgeData.put("weekKey", weekKey);
                    badgeData.put("earnedAt", System.currentTimeMillis());
                    badgeData.put("iconName", "badge_consistency");
                    badgeData.put("canBeProfileIcon", true);

                    // Salvo premio su Firestore
                    badgeReference.set(badgeData)
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(requireContext(), "Nuovo premio ottenuto: Costanza settimanale", Toast.LENGTH_SHORT).show();
                                loadBadges(currentUser);
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(requireContext(), "Errore salvataggio premio", Toast.LENGTH_SHORT).show();
                            });
                });
    }

    // Carico premi ottenuti da Firestore
    private void loadBadges(FirebaseUser currentUser) {
        db.collection("users")
                .document(currentUser.getUid())
                .collection("badges")
                .orderBy("earnedAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    // Pulisco lista premi
                    layoutBadgesList.removeAllViews();

                    // Stato vuoto
                    if (queryDocumentSnapshots.isEmpty()) {
                        tvBadgesEmpty.setVisibility(View.VISIBLE);
                        return;
                    }

                    // Mostro lista premi
                    tvBadgesEmpty.setVisibility(View.GONE);

                    // Reset stato premio Costanza settimanale
                    hasConsistencyBadge = false;

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        String title = document.getString("title");
                        String description = document.getString("description");
                        String type = document.getString("type");
                        String iconName = document.getString("iconName");
                        Long earnedAt = document.getLong("earnedAt");
                        Boolean canBeProfileIcon = document.getBoolean("canBeProfileIcon");

                        // Verifico se il premio Costanza settimanale è stato ottenuto
                        if ("badge_consistency".equals(iconName)) {
                            hasConsistencyBadge = true;
                        }

                        // I vecchi premi senza campo canBeProfileIcon restano comunque utilizzabili
                        if (canBeProfileIcon == null) {
                            canBeProfileIcon = true;
                        }

                        addBadgeCard(title, description, type, earnedAt, iconName, canBeProfileIcon);
                    }
                })
                .addOnFailureListener(e -> {
                    layoutBadgesList.removeAllViews();
                    tvBadgesEmpty.setVisibility(View.VISIBLE);
                    tvBadgesEmpty.setText("Errore caricamento premi");
                });
    }

    // Aggiungo card premio al profilo
    private void addBadgeCard(String title, String description, String type, Long earnedAt, String iconName, boolean canBeProfileIcon) {

        // Fallback dati
        if (title == null || title.trim().isEmpty()) {
            title = "Premio";
        }

        if (description == null || description.trim().isEmpty()) {
            description = "Premio ottenuto";
        }

        if (iconName == null || iconName.trim().isEmpty()) {
            iconName = "badge_consistency";
        }

        String dateText = "Data non disponibile";
        if (earnedAt != null) {
            dateText = formatBadgeDate(earnedAt);
        }

        // Creo card premio
        MaterialCardView badgeCard = new MaterialCardView(requireContext());
        badgeCard.setRadius(dp(14));
        badgeCard.setCardElevation(dp(3));
        badgeCard.setUseCompatPadding(true);
        badgeCard.setClickable(true);
        badgeCard.setFocusable(true);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, dp(10));
        badgeCard.setLayoutParams(cardParams);

        // Contenitore orizzontale card
        LinearLayout badgeContent = new LinearLayout(requireContext());
        badgeContent.setOrientation(LinearLayout.HORIZONTAL);
        badgeContent.setPadding(dp(16), dp(14), dp(16), dp(14));
        badgeContent.setGravity(android.view.Gravity.CENTER_VERTICAL);

        // Icona premio
        ImageView badgeIcon = new ImageView(requireContext());
        badgeIcon.setImageResource(getProfileIconResource(iconName));

        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                dp(42),
                dp(42)
        );
        iconParams.setMargins(0, 0, dp(14), 0);

        // Contenitore testi
        LinearLayout textContainer = new LinearLayout(requireContext());
        textContainer.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams textContainerParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
        );

        // Titolo premio
        TextView tvBadgeTitle = new TextView(requireContext());
        tvBadgeTitle.setText(title);
        tvBadgeTitle.setTextSize(18);
        tvBadgeTitle.setTypeface(tvBadgeTitle.getTypeface(), android.graphics.Typeface.BOLD);

        // Descrizione premio
        TextView tvBadgeDescription = new TextView(requireContext());
        tvBadgeDescription.setText(description);
        tvBadgeDescription.setTextSize(15);

        // Data premio
        TextView tvBadgeDate = new TextView(requireContext());
        tvBadgeDate.setText("Ottenuto il: " + dateText);
        tvBadgeDate.setTextSize(13);
        tvBadgeDate.setTypeface(tvBadgeDate.getTypeface(), android.graphics.Typeface.ITALIC);

        LinearLayout.LayoutParams descriptionParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        descriptionParams.setMargins(0, dp(6), 0, 0);

        LinearLayout.LayoutParams dateParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        dateParams.setMargins(0, dp(8), 0, 0);

        // Aggiungo testi al contenitore
        textContainer.addView(tvBadgeTitle);
        textContainer.addView(tvBadgeDescription, descriptionParams);
        textContainer.addView(tvBadgeDate, dateParams);

        // Aggiungo icona e testi alla card
        badgeContent.addView(badgeIcon, iconParams);
        badgeContent.addView(textContainer, textContainerParams);

        // Aggiungo contenuto alla card
        badgeCard.addView(badgeContent);

        String finalTitle = title;
        String finalDescription = description;
        String finalDateText = dateText;
        String finalIconName = iconName;

        // Click sul premio
        badgeCard.setOnClickListener(v -> {
            showBadgeDetailDialog(
                    finalTitle,
                    finalDescription,
                    finalDateText,
                    finalIconName,
                    canBeProfileIcon
            );
        });

        // Aggiungo card alla lista
        layoutBadgesList.addView(badgeCard);
    }

    // Mostro dettaglio premio
    private void showBadgeDetailDialog(String title, String description, String dateText, String iconName, boolean canBeProfileIcon) {

        String message =
                description + "\n\n" +
                        "Ottenuto il: " + dateText;

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext())
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Chiudi", null);

        // Se il premio è utilizzabile, mostro il pulsante per usarlo come icona
        if (canBeProfileIcon) {
            builder.setNeutralButton("Usa come icona profilo", (dialog, which) -> {
                saveSelectedProfileIcon(iconName);
            });
        }

        builder.show();
    }

    // Creo chiave settimana corrente
    private String getCurrentWeekKey() {
        Calendar calendar = Calendar.getInstance(Locale.getDefault());
        calendar.setFirstDayOfWeek(Calendar.MONDAY);
        calendar.setMinimalDaysInFirstWeek(4);

        int year = calendar.get(Calendar.YEAR);
        int week = calendar.get(Calendar.WEEK_OF_YEAR);

        return String.format(Locale.getDefault(), "%04d-W%02d", year, week);
    }

    // Format data premio
    private String formatBadgeDate(long timestamp) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        return dateFormat.format(new Date(timestamp));
    }

    // Conversione dp in pixel
    private int dp(int value) {
        return (int) (value * requireContext().getResources().getDisplayMetrics().density);
    }

    // Salvo icona profilo selezionata su Firestore
    private void saveSelectedProfileIcon(String iconName) {

        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(requireContext(), "Utente non autenticato", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("users")
                .document(currentUser.getUid())
                .update("selectedProfileIcon", iconName)
                .addOnSuccessListener(unused -> {

                    // Aggiorno valore locale
                    selectedProfileIcon = iconName;

                    // Aggiorno UI
                    updateSelectedProfileIconView();

                    Toast.makeText(requireContext(), "Icona profilo aggiornata", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(requireContext(), "Errore aggiornamento icona profilo", Toast.LENGTH_SHORT).show();
                });
    }

    // Aggiorno icona profilo mostrata nella schermata
    private void updateSelectedProfileIconView() {

        if (imgSelectedProfileIcon == null || tvSelectedProfileIconInfo == null) {
            return;
        }

        imgSelectedProfileIcon.setImageResource(getProfileIconResource(selectedProfileIcon));
        tvSelectedProfileIconInfo.setText("Icona selezionata: " + getProfileIconLabel(selectedProfileIcon));
    }

    // Recupero drawable corretto in base al nome icona
    private int getProfileIconResource(String iconName) {

        if ("badge_consistency".equals(iconName)) {
            return R.drawable.ic_badge_trophy;
        }

        if ("profile_dumbbell".equals(iconName)) {
            return R.drawable.ic_profile_dumbbell;
        }

        if ("badge_friendship".equals(iconName)) {
            return R.drawable.ic_badge_friendship;
        }

        return android.R.drawable.ic_menu_myplaces;
    }

    // Apro dialog per scegliere icona profilo
    private void showProfileIconSelectionDialog() {

        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(requireContext(), "Utente non autenticato", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> iconLabels = new ArrayList<>();
        List<String> iconValues = new ArrayList<>();

        // Icone base sempre disponibili
        iconLabels.add("Icona predefinita");
        iconValues.add("default");

        iconLabels.add("Manubrio");
        iconValues.add("profile_dumbbell");

        // Leggo i premi ottenuti e aggiungo quelli utilizzabili come icona profilo
        db.collection("users")
                .document(currentUser.getUid())
                .collection("badges")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {

                        String iconName = document.getString("iconName");
                        String title = document.getString("title");
                        Boolean canBeProfileIcon = document.getBoolean("canBeProfileIcon");

                        if (iconName == null || iconName.trim().isEmpty()) {
                            continue;
                        }

                        if (canBeProfileIcon != null && !canBeProfileIcon) {
                            continue;
                        }

                        // Evito doppioni
                        if (iconValues.contains(iconName)) {
                            continue;
                        }

                        if (title == null || title.trim().isEmpty()) {
                            title = getProfileIconLabel(iconName);
                        }

                        iconLabels.add(title);
                        iconValues.add(iconName);
                    }

                    showProfileIconDialog(iconLabels, iconValues);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(requireContext(), "Errore caricamento icone profilo", Toast.LENGTH_SHORT).show();
                    showProfileIconDialog(iconLabels, iconValues);
                });
    }

    // Mostro dialog con le icone disponibili
    private void showProfileIconDialog(List<String> iconLabels, List<String> iconValues) {

        String[] labelsArray = iconLabels.toArray(new String[0]);

        new AlertDialog.Builder(requireContext())
                .setTitle("Scegli icona profilo")
                .setItems(labelsArray, (dialog, which) -> {
                    String selectedIcon = iconValues.get(which);
                    saveSelectedProfileIcon(selectedIcon);
                })
                .setNegativeButton("Annulla", null)
                .show();
    }

    // Restituisce nome leggibile icona
    private String getProfileIconLabel(String iconName) {

        if ("badge_consistency".equals(iconName)) {
            return "Costanza settimanale";
        }

        if ("profile_dumbbell".equals(iconName)) {
            return "Manubrio";
        }

        if ("badge_friendship".equals(iconName)) {
            return "Amicizia";
        }

        return "Predefinita";
    }
}