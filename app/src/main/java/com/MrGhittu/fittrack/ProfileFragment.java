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

    // Valori originali caricati dal profilo
    private String originalSex = "";
    private String originalAge = "";
    private String originalHeight = "";
    private String originalWeight = "";
    private String originalActivityLevel = "";
    private String originalWeeklyWorkoutGoal = "";

    public ProfileFragment() {
        // Costruttore vuoto richiesto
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
                // Non serve gestire questa fase
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                markProfileChanged();
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Non serve gestire questa fase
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

        spinnerSex = view.findViewById(R.id.spinnerSex);
        etAge = view.findViewById(R.id.etAge);
        etHeight = view.findViewById(R.id.etHeight);
        etWeight = view.findViewById(R.id.etWeight);
        spinnerActivityLevel = view.findViewById(R.id.spinnerActivityLevel);

        spinnerWeeklyWorkoutGoal = view.findViewById(R.id.spinnerWeeklyWorkoutGoal);
        tvWeeklyWorkoutProgress = view.findViewById(R.id.tvWeeklyWorkoutProgress);
        tvWeeklyReward = view.findViewById(R.id.tvWeeklyReward);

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

                    updateWeeklyRewardText();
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
}