package com.MrGhittu.fittrack;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

public class WorkoutDetailFragment extends Fragment {

    // Componenti intestazione
    private TextView tvWorkoutDetailTitle;
    private TextView tvWorkoutDetailSubtitle;

    // Componenti esercizi
    private TextView tvExercise1Name;
    private TextView tvExercise2Name;
    private TextView tvExercise3Name;
    private TextView tvExercise1Info;
    private TextView tvExercise2Info;
    private TextView tvExercise3Info;

    // Componenti parametri
    private TextView tvWorkValue;
    private TextView tvRestValue;
    private TextView tvSeriesValue;
    private TextView tvSetValue;
    private TextView tvSetRest;

    // Componenti note e bottoni
    private TextView tvWorkoutNoteText;
    private MaterialButton btnExecution;
    private MaterialButton btnHistory;

    // Dati ricevuti
    private String workoutName = "";
    private String workoutSubtitle = "";

    // Dati esercizi
    private String exercise1Name = "";
    private String exercise2Name = "";
    private String exercise3Name = "";

    // Varianti esercizi
    private String exercise1Variants = "";
    private String exercise2Variants = "";
    private String exercise3Variants = "";

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    public WorkoutDetailFragment() {
        // Costruttore vuoto richiesto
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Collego il layout al fragment
        View view = inflater.inflate(R.layout.fragment_workout_detail, container, false);

        // Inizializzo i componenti grafici
        initViews(view);

        // Inizializzo Firebase
        setupFirebase();

        // Leggo i dati ricevuti dal fragment precedente
        readArguments();

        // Imposto titolo e sottotitolo
        setupHeader();

        // Imposto i parametri comuni Tabata
        setupFixedValues();

        // Imposto esercizi e varianti
        setupWorkoutContent();

        // Gestisco i click
        setupClicks();

        return view;
    }

    // Inizializzo Firebase Auth e Firestore
    private void setupFirebase() {
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    // Collego i componenti XML al codice Java
    private void initViews(View view) {

        tvWorkoutDetailTitle = view.findViewById(R.id.tvWorkoutDetailTitle);
        tvWorkoutDetailSubtitle = view.findViewById(R.id.tvWorkoutDetailSubtitle);

        tvExercise1Name = view.findViewById(R.id.tvExercise1Name);
        tvExercise2Name = view.findViewById(R.id.tvExercise2Name);
        tvExercise3Name = view.findViewById(R.id.tvExercise3Name);

        tvExercise1Info = view.findViewById(R.id.tvExercise1Info);
        tvExercise2Info = view.findViewById(R.id.tvExercise2Info);
        tvExercise3Info = view.findViewById(R.id.tvExercise3Info);

        tvWorkValue = view.findViewById(R.id.tvWorkValue);
        tvRestValue = view.findViewById(R.id.tvRestValue);
        tvSeriesValue = view.findViewById(R.id.tvSeriesValue);
        tvSetValue = view.findViewById(R.id.tvSetValue);
        tvSetRest = view.findViewById(R.id.tvSetRest);

        tvWorkoutNoteText = view.findViewById(R.id.tvWorkoutNoteText);
        btnExecution = view.findViewById(R.id.btnExecution);
        btnHistory = view.findViewById(R.id.btnHistory);
    }

    // Leggo gli argomenti ricevuti
    private void readArguments() {
        if (getArguments() != null) {
            workoutName = getArguments().getString("workout_name", "");
            workoutSubtitle = getArguments().getString("workout_subtitle", "");
        }
    }

    // Imposto intestazione schermata
    private void setupHeader() {

        // Titolo fisso richiesto
        tvWorkoutDetailTitle.setText("Allenamento a 3 esercizi");

        // Sottotitolo con nome workout selezionato
        if (TextUtils.isEmpty(workoutName)) {
            tvWorkoutDetailSubtitle.setText("Sistema Tabata");
        } else {
            tvWorkoutDetailSubtitle.setText(workoutName);
        }
    }

    // Imposto valori fissi Tabata
    private void setupFixedValues() {
        tvWorkValue.setText("20 sec");
        tvRestValue.setText("25 sec");
        tvSeriesValue.setText("9/12");
        tvSetValue.setText("4");
        tvSetRest.setText("Recupero tra i set: 1 minuto");
    }

    // Imposto esercizi diversi in base al workout selezionato
    private void setupWorkoutContent() {

        if (workoutName.equalsIgnoreCase("Push")) {
            setWorkoutExercises(
                    "A.1 Dip parallele",
                    "A.2 Push up",
                    "A.3 Addominali",
                    "Varianti:\n• Dip assistite\n• Dip su panca\n• Dip parallele complete",
                    "Varianti:\n• Push up su ginocchia\n• Push up classico\n• Push up declinato",
                    "Varianti:\n• Crunch\n• Plank\n• Leg raise",
                    "Esegui il circuito mantenendo controllo tecnico e ritmo costante."
            );
            return;
        }

        if (workoutName.equalsIgnoreCase("Pull")) {
            setWorkoutExercises(
                    "A.1 Rematore",
                    "A.2 Curl bicipiti",
                    "A.3 Addominali",
                    "Varianti:\n• Rematore elastico\n• Rematore manubri\n• Rematore bilanciere",
                    "Varianti:\n• Curl elastico\n• Curl manubri\n• Curl martello",
                    "Varianti:\n• Crunch inverso\n• Plank\n• Dead bug",
                    "Controlla la tirata e non usare slanci inutili."
            );
            return;
        }

        if (workoutName.equalsIgnoreCase("Legs")) {
            setWorkoutExercises(
                    "A.1 Squat",
                    "A.2 Affondi",
                    "A.3 Addominali",
                    "Varianti:\n• Squat a corpo libero\n• Goblet squat\n• Squat jump",
                    "Varianti:\n• Affondi indietro\n• Affondi alternati\n• Affondi camminati",
                    "Varianti:\n• Plank\n• Mountain climber\n• Leg raise",
                    "Mantieni controllo su ginocchia, bacino e appoggio dei piedi."
            );
            return;
        }

        if (workoutName.equalsIgnoreCase("Full Body Metabolico")) {
            setWorkoutExercises(
                    "A.1 Jumping Jack",
                    "A.2 Squat + Press",
                    "A.3 Mountain Climber",
                    "Varianti:\n• Step jack\n• Jumping jack classico\n• Jumping jack veloce",
                    "Varianti:\n• Squat a corpo libero\n• Squat + press leggero\n• Thruster",
                    "Varianti:\n• Mountain climber lento\n• Mountain climber classico\n• Mountain climber rapido",
                    "Mantieni ritmo alto ma senza perdere la tecnica."
            );
            return;
        }

        if (workoutName.equalsIgnoreCase("Upper + Core")) {
            setWorkoutExercises(
                    "A.1 Push up",
                    "A.2 Plank Shoulder Tap",
                    "A.3 Crunch",
                    "Varianti:\n• Push up inclinato\n• Push up su ginocchia\n• Push up classico",
                    "Varianti:\n• Shoulder tap lento\n• Shoulder tap classico\n• Shoulder tap in plank alto",
                    "Varianti:\n• Crunch base\n• Crunch con pausa\n• Crunch inverso",
                    "Tieni addome attivo e busto stabile."
            );
            return;
        }

        if (workoutName.equalsIgnoreCase("Lower + Cardio")) {
            setWorkoutExercises(
                    "A.1 Squat Jump",
                    "A.2 Mountain Climber",
                    "A.3 Plank",
                    "Varianti:\n• Squat controllato\n• Squat jump\n• Squat jump rapido",
                    "Varianti:\n• Mountain climber lento\n• Mountain climber classico\n• Mountain climber incrociato",
                    "Varianti:\n• Plank ginocchia\n• Plank classico\n• Plank con shoulder tap",
                    "Lavora su gambe e fiato mantenendo buona postura."
            );
            return;
        }

        if (workoutName.equalsIgnoreCase("Full Body A")) {
            setWorkoutExercises(
                    "A.1 Squat",
                    "A.2 Push up inclinati",
                    "A.3 Plank",
                    "Varianti:\n• Squat assistito\n• Squat classico\n• Goblet squat",
                    "Varianti:\n• Push up al muro\n• Push up inclinato\n• Push up su ginocchia",
                    "Varianti:\n• Plank ginocchia\n• Plank classico\n• Plank laterale",
                    "Allenamento completo e controllato."
            );
            return;
        }

        if (workoutName.equalsIgnoreCase("Full Body B")) {
            setWorkoutExercises(
                    "A.1 Affondi indietro",
                    "A.2 Rematore elastico",
                    "A.3 Dead Bug",
                    "Varianti:\n• Affondi assistiti\n• Affondi indietro\n• Affondi alternati",
                    "Varianti:\n• Rematore elastico leggero\n• Rematore elastico medio\n• Rematore manubrio",
                    "Varianti:\n• Dead bug base\n• Dead bug alternato\n• Dead bug lento",
                    "Mantieni controllo e respirazione regolare."
            );
            return;
        }

        if (workoutName.equalsIgnoreCase("Core + Mobilità")) {
            setWorkoutExercises(
                    "A.1 Dead Bug",
                    "A.2 Bird Dog",
                    "A.3 Plank",
                    "Varianti:\n• Dead bug base\n• Dead bug alternato\n• Dead bug con pausa",
                    "Varianti:\n• Bird dog base\n• Bird dog con pausa\n• Bird dog lento",
                    "Varianti:\n• Plank ginocchia\n• Plank classico\n• Plank laterale",
                    "Concentrati su controllo, postura e mobilità."
            );
            return;
        }

        // Fallback generico
        setWorkoutExercises(
                "A.1 Dip parallele",
                "A.2 Push up",
                "A.3 Addominali",
                "Varianti:\n• Variante facilitata\n• Variante standard\n• Variante avanzata",
                "Varianti:\n• Variante facilitata\n• Variante standard\n• Variante avanzata",
                "Varianti:\n• Variante facilitata\n• Variante standard\n• Variante avanzata",
                "Completa il circuito mantenendo tecnica e ritmo costante."
        );
    }

    // Imposto esercizi, varianti e note
    private void setWorkoutExercises(String exercise1,
                                     String exercise2,
                                     String exercise3,
                                     String variants1,
                                     String variants2,
                                     String variants3,
                                     String note) {

        exercise1Name = exercise1;
        exercise2Name = exercise2;
        exercise3Name = exercise3;

        exercise1Variants = variants1;
        exercise2Variants = variants2;
        exercise3Variants = variants3;

        tvExercise1Name.setText(exercise1Name);
        tvExercise2Name.setText(exercise2Name);
        tvExercise3Name.setText(exercise3Name);

        tvWorkoutNoteText.setText(note);
    }

    // Gestisco click su info e bottoni
    private void setupClicks() {

        tvExercise1Info.setOnClickListener(v ->
                showExerciseInfoDialog(exercise1Name, exercise1Variants)
        );

        tvExercise2Info.setOnClickListener(v ->
                showExerciseInfoDialog(exercise2Name, exercise2Variants)
        );

        tvExercise3Info.setOnClickListener(v ->
                showExerciseInfoDialog(exercise3Name, exercise3Variants)
        );

        // Apro il timer passando il nome del workout selezionato
        btnExecution.setOnClickListener(v -> {

            // Creo i dati da passare al timer
            Bundle bundle = new Bundle();
            bundle.putString("workout_name", workoutName);

            // Apro la schermata Timer Tabata
            androidx.navigation.Navigation.findNavController(v)
                    .navigate(R.id.tabataTimerFragment, bundle);
        });

        // Mostro lo storico dei pesi degli esercizi dell'allenamento
        btnHistory.setOnClickListener(v -> showWeightHistoryDialog());
    }

    // Mostro popup con varianti esercizio
    private void showExerciseInfoDialog(String title, String message) {
        new AlertDialog.Builder(requireContext())
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Chiudi", null)
                .show();
    }

    // Leggo e mostro lo storico pesi degli esercizi
    private void showWeightHistoryDialog() {

        // Recupero utente autenticato
        FirebaseUser currentUser = mAuth.getCurrentUser();

        // Controllo utente nullo
        if (currentUser == null) {
            Toast.makeText(requireContext(), "Utente non autenticato", Toast.LENGTH_SHORT).show();
            return;
        }

        // Nomi esercizi del workout corrente
        String[] exerciseNames = {
                exercise1Name,
                exercise2Name,
                exercise3Name
        };

        // Valori iniziali se Firestore non ha ancora dati
        String[] weights = {
                getDefaultWeightText(exercise1Name),
                getDefaultWeightText(exercise2Name),
                getDefaultWeightText(exercise3Name)
        };

        // Contatore richieste completate
        int[] completedRequests = {0};

        // Leggo i 3 documenti da Firestore
        for (int i = 0; i < exerciseNames.length; i++) {

            int index = i;

            db.collection("users")
                    .document(currentUser.getUid())
                    .collection("weight_history")
                    .document(createWeightHistoryId(exerciseNames[index]))
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {

                        // Recupero peso salvato
                        String savedWeight = documentSnapshot.getString("lastWeight");

                        // Uso il valore salvato solo se valido
                        if (savedWeight != null && !savedWeight.trim().isEmpty()) {
                            weights[index] = savedWeight;
                        }

                        // Controllo se tutte le letture sono finite
                        completedRequests[0]++;
                        if (completedRequests[0] == exerciseNames.length) {
                            showWeightHistoryResultDialog(currentUser, weights);
                        }
                    })
                    .addOnFailureListener(e -> {

                        // Anche in caso di errore continuo con i valori di default
                        completedRequests[0]++;
                        if (completedRequests[0] == exerciseNames.length) {
                            showWeightHistoryResultDialog(currentUser, weights);
                        }
                    });
        }
    }

    // Mostro dialog con storico pesi letto da Firestore
    private void showWeightHistoryResultDialog(FirebaseUser currentUser, String[] weights) {

        // Creo messaggio storico
        String historyMessage =
                exercise1Name + "\n" +
                        "Ultimo peso: " + weights[0] + "\n\n" +

                        exercise2Name + "\n" +
                        "Ultimo peso: " + weights[1] + "\n\n" +

                        exercise3Name + "\n" +
                        "Ultimo peso: " + weights[2];

        // Mostro dialog storico
        new AlertDialog.Builder(requireContext())
                .setTitle("Storico dei pesi")
                .setMessage(historyMessage)
                .setPositiveButton("Chiudi", null)
                .setNegativeButton("Aggiorna", (dialog, which) -> {
                    showUpdateWeightsDialog(currentUser, weights);
                })
                .show();
    }

    // Mostro dialog per aggiornare i pesi
    private void showUpdateWeightsDialog(FirebaseUser currentUser, String[] currentWeights) {

        // Contenitore verticale del dialog
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(20), dp(10), dp(20), dp(4));

        // Input esercizio 1
        EditText etWeight1 = createWeightEditText(currentWeights[0]);
        addWeightInputBlock(container, exercise1Name, etWeight1);

        // Input esercizio 2
        EditText etWeight2 = createWeightEditText(currentWeights[1]);
        addWeightInputBlock(container, exercise2Name, etWeight2);

        // Input esercizio 3
        EditText etWeight3 = createWeightEditText(currentWeights[2]);
        addWeightInputBlock(container, exercise3Name, etWeight3);

        // Dialog aggiornamento
        new AlertDialog.Builder(requireContext())
                .setTitle("Aggiorna pesi")
                .setView(container)
                .setPositiveButton("Salva", (dialog, which) -> {

                    // Salvo i nuovi pesi su Firestore
                    saveWeightsHistory(
                            currentUser,
                            etWeight1.getText().toString(),
                            etWeight2.getText().toString(),
                            etWeight3.getText().toString()
                    );
                })
                .setNegativeButton("Annulla", null)
                .show();
    }

    // Creo campo input peso
    private EditText createWeightEditText(String currentValue) {

        EditText editText = new EditText(requireContext());
        editText.setText(currentValue);
        editText.setHint("Es. corpo libero, 10 kg, 2 manubri da 8 kg");
        editText.setSingleLine(true);
        editText.setInputType(InputType.TYPE_CLASS_TEXT);

        return editText;
    }

    // Aggiungo label e input al dialog
    private void addWeightInputBlock(LinearLayout container, String exerciseName, EditText editText) {

        // Label esercizio
        TextView label = new TextView(requireContext());
        label.setText(exerciseName);
        label.setTextSize(16);
        label.setTypeface(label.getTypeface(), android.graphics.Typeface.BOLD);

        // Margini label
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        labelParams.setMargins(0, dp(12), 0, dp(4));

        container.addView(label, labelParams);

        // Margini input
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );

        container.addView(editText, inputParams);
    }

    // Salvo i pesi su Firestore con batch
    private void saveWeightsHistory(FirebaseUser currentUser,
                                    String weight1,
                                    String weight2,
                                    String weight3) {

        // Normalizzo i valori inseriti
        String finalWeight1 = normalizeWeightText(weight1, exercise1Name);
        String finalWeight2 = normalizeWeightText(weight2, exercise2Name);
        String finalWeight3 = normalizeWeightText(weight3, exercise3Name);

        // Creo batch Firestore
        WriteBatch batch = db.batch();

        // Aggiungo i 3 salvataggi al batch
        addWeightToBatch(batch, currentUser, exercise1Name, finalWeight1);
        addWeightToBatch(batch, currentUser, exercise2Name, finalWeight2);
        addWeightToBatch(batch, currentUser, exercise3Name, finalWeight3);

        // Eseguo il salvataggio
        batch.commit()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(requireContext(), "Storico pesi aggiornato", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(requireContext(), "Errore salvataggio pesi", Toast.LENGTH_SHORT).show();
                });
    }

    // Aggiungo un singolo esercizio al batch Firestore
    private void addWeightToBatch(WriteBatch batch,
                                  FirebaseUser currentUser,
                                  String exerciseName,
                                  String weight) {

        // Riferimento documento storico peso
        DocumentReference documentReference = db.collection("users")
                .document(currentUser.getUid())
                .collection("weight_history")
                .document(createWeightHistoryId(exerciseName));

        // Dati da salvare
        Map<String, Object> data = new HashMap<>();
        data.put("workoutName", workoutName);
        data.put("exerciseName", exerciseName);
        data.put("lastWeight", weight);
        data.put("timestamp", System.currentTimeMillis());

        // Salvataggio nel batch
        batch.set(documentReference, data);
    }

    // Creo id documento sicuro per Firestore
    private String createWeightHistoryId(String exerciseName) {

        // Base id con workout ed esercizio
        String baseId = workoutName + "_" + exerciseName;

        // Fallback se il nome è vuoto
        if (baseId.trim().isEmpty()) {
            baseId = "generic_workout_exercise";
        }

        // Normalizzo caratteri speciali
        return baseId
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_");
    }

    // Normalizzo testo peso
    private String normalizeWeightText(String weightText, String exerciseName) {

        // Se il campo è vuoto, uso valore di default
        if (weightText == null || weightText.trim().isEmpty()) {
            return getDefaultWeightText(exerciseName);
        }

        return weightText.trim();
    }

    // Valore default se non esiste storico
    private String getDefaultWeightText(String exerciseName) {

        // Controllo valore nullo
        if (exerciseName == null) {
            return "non registrato";
        }

        // Normalizzo nome esercizio
        String normalizedName = exerciseName.toLowerCase(Locale.ROOT);

        // Esercizi principalmente a corpo libero
        if (normalizedName.contains("push")
                || normalizedName.contains("dip")
                || normalizedName.contains("addominali")
                || normalizedName.contains("crunch")
                || normalizedName.contains("plank")
                || normalizedName.contains("jumping")
                || normalizedName.contains("mountain")
                || normalizedName.contains("squat")
                || normalizedName.contains("affondi")
                || normalizedName.contains("dead bug")
                || normalizedName.contains("bird dog")) {
            return "corpo libero";
        }

        // Esercizi con elastico
        if (normalizedName.contains("elastico")) {
            return "elastico";
        }

        // Fallback generale
        return "non registrato";
    }

    // Conversione dp in pixel
    private int dp(int value) {
        return (int) (value * requireContext().getResources().getDisplayMetrics().density);
    }
}