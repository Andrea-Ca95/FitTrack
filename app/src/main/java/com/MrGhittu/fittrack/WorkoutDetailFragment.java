package com.MrGhittu.fittrack;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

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

        // Apro la schermata timer
        btnExecution.setOnClickListener(v ->
                androidx.navigation.Navigation.findNavController(v).navigate(R.id.tabataTimerFragment)
        );

        btnHistory.setOnClickListener(v ->
                Toast.makeText(requireContext(), "Storico da completare", Toast.LENGTH_SHORT).show()
        );
    }

    // Mostro popup con varianti esercizio
    private void showExerciseInfoDialog(String title, String message) {
        new AlertDialog.Builder(requireContext())
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Chiudi", null)
                .show();
    }
}