package com.MrGhittu.fittrack;

import android.app.AlertDialog;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.speech.tts.TextToSpeech;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TabataTimerFragment extends Fragment {

    // Layout cliccabili
    private LinearLayout layoutSeriesPicker;
    private LinearLayout layoutWorkPicker;
    private LinearLayout layoutRestPicker;
    private LinearLayout layoutSetPicker;
    private LinearLayout layoutSetRestPicker;

    // Valori mostrati
    private TextView tvSeriesValue;
    private TextView tvWorkValue;
    private TextView tvRestValue;
    private TextView tvSetValue;
    private TextView tvSetRestValue;
    private TextView tvTotalTime;
    private TextView tvTimerStatus;
    private TextView tvCountdown;

    // Bottone timer
    private MaterialButton btnStartTimer;

    // Valori timer
    private int seriesCount = 12;
    private int workSeconds = 20;
    private int restSeconds = 25;
    private int setCount = 4;
    private int setRestSeconds = 60;

    // Stato timer
    private int currentSeries = 1;
    private int currentSet = 1;
    private boolean timerRunning = false;
    private CountDownTimer countDownTimer;

    // Audio e voce
    private TextToSpeech textToSpeech;
    private boolean isTextToSpeechReady = false;
    private ToneGenerator toneGenerator;
    // Handler per riprodurre beep ravvicinati
    private Handler soundHandler = new Handler(Looper.getMainLooper());

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    // Nome workout ricevuto dal dettaglio allenamento
    private String workoutName = "";

    public TabataTimerFragment() {
        // Costruttore vuoto richiesto
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Collego il layout al fragment
        View view = inflater.inflate(R.layout.fragment_tabata_timer, container, false);

        // Inizializzo componenti grafici
        initViews(view);

        // Inizializzo audio e voce
        setupAudio();

        // Inizializzo Firebase
        setupFirebase();

        // Leggo eventuali dati ricevuti dal workout
        readArguments();

        // Aggiorno i valori iniziali
        updateDisplayedValues();

        // Gestisco click sui selettori
        setupPickers();

        // Gestisco bottone avvio/stop
        setupTimerButton();

        return view;
    }

    // Inizializzo Firebase Auth e Firestore
    private void setupFirebase() {
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    // Leggo i dati ricevuti dal fragment precedente
    private void readArguments() {
        if (getArguments() != null) {
            workoutName = getArguments().getString("workout_name", "");
        }
    }

    // Collego componenti XML
    private void initViews(View view) {
        layoutSeriesPicker = view.findViewById(R.id.layoutSeriesPicker);
        layoutWorkPicker = view.findViewById(R.id.layoutWorkPicker);
        layoutRestPicker = view.findViewById(R.id.layoutRestPicker);
        layoutSetPicker = view.findViewById(R.id.layoutSetPicker);
        layoutSetRestPicker = view.findViewById(R.id.layoutSetRestPicker);

        tvSeriesValue = view.findViewById(R.id.tvSeriesValue);
        tvWorkValue = view.findViewById(R.id.tvWorkValue);
        tvRestValue = view.findViewById(R.id.tvRestValue);
        tvSetValue = view.findViewById(R.id.tvSetValue);
        tvSetRestValue = view.findViewById(R.id.tvSetRestValue);
        tvTotalTime = view.findViewById(R.id.tvTotalTime);
        tvTimerStatus = view.findViewById(R.id.tvTimerStatus);
        tvCountdown = view.findViewById(R.id.tvCountdown);

        btnStartTimer = view.findViewById(R.id.btnStartTimer);
    }

    // Inizializzo TextToSpeech e suoni beep
    private void setupAudio() {

        // Generatore suoni per beep e fine fase
        toneGenerator = new ToneGenerator(AudioManager.STREAM_ALARM, 90);

        // Voce per annunciare "10 secondi"
        textToSpeech = new TextToSpeech(requireContext(), status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = textToSpeech.setLanguage(Locale.ITALIAN);
                isTextToSpeechReady = result != TextToSpeech.LANG_MISSING_DATA
                        && result != TextToSpeech.LANG_NOT_SUPPORTED;
            }
        });
    }

    // Imposto click sui valori
    private void setupPickers() {

        layoutSeriesPicker.setOnClickListener(v -> {
            showIntegerPickerDialog(
                    "Serie",
                    1,
                    100,
                    seriesCount,
                    selectedValue -> {
                        seriesCount = selectedValue;
                        updateDisplayedValues();
                    }
            );
        });

        layoutWorkPicker.setOnClickListener(v -> {
            int[] values = generateTimeValues(10, 900);
            showTimePickerDialog(
                    "Lavoro",
                    values,
                    workSeconds,
                    selectedValue -> {
                        workSeconds = selectedValue;
                        updateDisplayedValues();
                    }
            );
        });

        layoutRestPicker.setOnClickListener(v -> {
            int[] values = generateTimeValues(0, 600);
            showTimePickerDialog(
                    "Riposo",
                    values,
                    restSeconds,
                    selectedValue -> {
                        restSeconds = selectedValue;
                        updateDisplayedValues();
                    }
            );
        });

        layoutSetPicker.setOnClickListener(v -> {
            showIntegerPickerDialog(
                    "Set",
                    2,
                    10,
                    setCount,
                    selectedValue -> {
                        setCount = selectedValue;
                        updateDisplayedValues();
                    }
            );
        });

        layoutSetRestPicker.setOnClickListener(v -> {
            int[] values = generateTimeValues(0, 600);
            showTimePickerDialog(
                    "Riposo tra set",
                    values,
                    setRestSeconds,
                    selectedValue -> {
                        setRestSeconds = selectedValue;
                        updateDisplayedValues();
                    }
            );
        });
    }

    // Gestisco bottone avvio/ferma
    private void setupTimerButton() {
        btnStartTimer.setOnClickListener(v -> {
            if (timerRunning) {
                stopTimer();
            } else {
                startTabataTimer();
            }
        });
    }

    // Aggiorno testi dei valori
    private void updateDisplayedValues() {
        tvSeriesValue.setText(String.valueOf(seriesCount));
        tvWorkValue.setText(formatTime(workSeconds));
        tvRestValue.setText(formatTime(restSeconds));
        tvSetValue.setText(String.valueOf(setCount));
        tvSetRestValue.setText(formatTime(setRestSeconds));

        tvTotalTime.setText("Tempo totale: " + formatTotalTime(calculateTotalSeconds()));
    }

    // Genero valori temporali con incrementi personalizzati
    private int[] generateTimeValues(int minSeconds, int maxSeconds) {
        List<Integer> values = new ArrayList<>();

        int current = minSeconds;

        while (current <= maxSeconds) {
            values.add(current);

            if (current < 60) {
                current += 5;
            } else if (current < 120) {
                current += 10;
            } else {
                current += 30;
            }
        }

        int[] result = new int[values.size()];

        for (int i = 0; i < values.size(); i++) {
            result[i] = values.get(i);
        }

        return result;
    }

    // Dialog per valori numerici semplici
    private void showIntegerPickerDialog(String title,
                                         int minValue,
                                         int maxValue,
                                         int currentValue,
                                         OnValueSelectedListener listener) {

        NumberPicker numberPicker = new NumberPicker(requireContext());
        numberPicker.setMinValue(minValue);
        numberPicker.setMaxValue(maxValue);
        numberPicker.setValue(currentValue);
        numberPicker.setWrapSelectorWheel(false);

        new AlertDialog.Builder(requireContext())
                .setTitle(title)
                .setView(numberPicker)
                .setPositiveButton("OK", (dialog, which) -> {
                    listener.onValueSelected(numberPicker.getValue());
                })
                .setNegativeButton("Annulla", null)
                .show();
    }

    // Dialog per tempi
    private void showTimePickerDialog(String title,
                                      int[] secondsValues,
                                      int currentSeconds,
                                      OnValueSelectedListener listener) {

        NumberPicker numberPicker = new NumberPicker(requireContext());

        String[] displayedValues = new String[secondsValues.length];

        int selectedIndex = 0;

        for (int i = 0; i < secondsValues.length; i++) {
            displayedValues[i] = formatTimeLabel(secondsValues[i]);

            if (secondsValues[i] == currentSeconds) {
                selectedIndex = i;
            }
        }

        numberPicker.setMinValue(0);
        numberPicker.setMaxValue(displayedValues.length - 1);
        numberPicker.setDisplayedValues(displayedValues);
        numberPicker.setValue(selectedIndex);
        numberPicker.setWrapSelectorWheel(false);

        new AlertDialog.Builder(requireContext())
                .setTitle(title)
                .setView(numberPicker)
                .setPositiveButton("OK", (dialog, which) -> {
                    int selectedSeconds = secondsValues[numberPicker.getValue()];
                    listener.onValueSelected(selectedSeconds);
                })
                .setNegativeButton("Annulla", null)
                .show();
    }

    // Avvio timer Tabata
    private void startTabataTimer() {
        timerRunning = true;
        currentSet = 1;
        currentSeries = 1;

        btnStartTimer.setText("FERMA TIMER");

        // Prima dell'allenamento parte una preparazione di 10 secondi
        startPreparationPhase();
    }

    // Fase preparazione iniziale
    private void startPreparationPhase() {
        tvTimerStatus.setText("Preparazione");

        startCountdown(10, () -> {
            speakMessage("Iniziamo");
            startWorkPhase();
        });
    }

    // Fase lavoro
    private void startWorkPhase() {
        tvTimerStatus.setText("Set " + currentSet + "/" + setCount
                + " - Serie " + currentSeries + "/" + seriesCount
                + " - Lavoro");

        // Il terzo parametro abilita il doppio beep a metà lavoro
        startCountdown(workSeconds, this::afterWorkPhase, true);
    }

    // Fine fase lavoro
    private void afterWorkPhase() {
        if (currentSeries < seriesCount) {
            startRestPhase();
            return;
        }

        if (currentSet < setCount) {
            startSetRestPhase();
            return;
        }

        finishTimer();
    }

    // Fase riposo tra serie
    private void startRestPhase() {
        tvTimerStatus.setText("Set " + currentSet + "/" + setCount
                + " - Serie " + currentSeries + "/" + seriesCount
                + " - Riposo");

        startCountdown(restSeconds, () -> {
            currentSeries++;
            startWorkPhase();
        });
    }

    // Fase riposo tra set
    private void startSetRestPhase() {
        tvTimerStatus.setText("Recupero tra set");

        // Avviso vocale per pausa tra set
        speakMessage("Pausa set");

        startCountdown(setRestSeconds, () -> {
            currentSet++;
            currentSeries = 1;
            startWorkPhase();
        });
    }

    // Countdown standard senza beep di metà lavoro
    private void startCountdown(int seconds, Runnable onFinishAction) {
        startCountdown(seconds, onFinishAction, false);
    }

    // Countdown generico con voce, beep finali e doppio beep a metà lavoro
    private void startCountdown(int seconds, Runnable onFinishAction, boolean enableHalfWorkBeep) {
        if (seconds <= 0) {
            playEndSound();
            onFinishAction.run();
            return;
        }

        tvCountdown.setText(formatTime(seconds));

        // Annuncio iniziale se la fase dura esattamente 10 secondi
        if (seconds == 10) {
            speakTenSeconds();
        }

        // Flag per evitare più doppi beep nella stessa fase lavoro
        final boolean[] halfWorkBeepPlayed = {false};

        countDownTimer = new CountDownTimer(seconds * 1000L, 1000L) {

            @Override
            public void onTick(long millisUntilFinished) {

                int secondsLeft = (int) Math.ceil(millisUntilFinished / 1000.0);
                int secondsElapsed = seconds - secondsLeft;

                tvCountdown.setText(formatTime(secondsLeft));

                // Voce quando mancano 10 secondi
                if (secondsLeft == 10) {
                    speakTenSeconds();
                }

                // Doppio beep quando passa metà del tempo di lavoro
                if (enableHalfWorkBeep
                        && !halfWorkBeepPlayed[0]
                        && secondsElapsed >= seconds / 2) {

                    playDoubleBeep();
                    halfWorkBeepPlayed[0] = true;
                }

                // Beep singolo a 3, 2 e 1 secondi
                if (secondsLeft == 3 || secondsLeft == 2 || secondsLeft == 1) {
                    playCountdownBeep();
                }
            }

            @Override
            public void onFinish() {
                tvCountdown.setText("00:00");

                // Suono diverso quando la fase arriva a zero
                playEndSound();

                onFinishAction.run();
            }
        };

        countDownTimer.start();
    }

    // Voce "10 secondi"
    private void speakTenSeconds() {
        if (textToSpeech != null && isTextToSpeechReady) {
            textToSpeech.speak(
                    "10 secondi",
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "ten_seconds_warning"
            );
        }
    }

    // Voce generica per messaggi del timer
    private void speakMessage(String message) {
        if (textToSpeech != null && isTextToSpeechReady) {
            textToSpeech.speak(
                    message,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "timer_voice_message"
            );
        }
    }

    // Doppio beep per metà fase lavoro
    private void playDoubleBeep() {
        if (toneGenerator != null) {
            toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 140);

            soundHandler.postDelayed(() -> {
                if (toneGenerator != null) {
                    toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 140);
                }
            }, 220);
        }
    }

    // Beep per 3, 2, 1
    private void playCountdownBeep() {
        if (toneGenerator != null) {
            toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 160);
        }
    }

    // Suono diverso a zero
    private void playEndSound() {
        if (toneGenerator != null) {
            toneGenerator.startTone(ToneGenerator.TONE_PROP_ACK, 300);
        }
    }

    // Stop timer manuale
    private void stopTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        timerRunning = false;
        btnStartTimer.setText("AVVIA IL TIMER");
        tvTimerStatus.setText("Timer fermato");
        tvCountdown.setText("00:00");
    }

    // Fine timer completo
    private void finishTimer() {
        timerRunning = false;
        btnStartTimer.setText("AVVIA IL TIMER");
        tvTimerStatus.setText("Allenamento completato");
        tvCountdown.setText("00:00");

        // Avviso vocale finale
        speakMessage("Ben fatto");

        // Salvo lo storico dell'allenamento completato
        saveCompletedWorkout();
    }

    // Calcolo tempo totale
    private int calculateTotalSeconds() {
        int secondsPerSet = (seriesCount * workSeconds) + ((seriesCount - 1) * restSeconds);
        int totalSetRest = (setCount - 1) * setRestSeconds;

        return (setCount * secondsPerSet) + totalSetRest;
    }

    // Formato per box tempo
    private String formatTime(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;

        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }

    // Formato per rotella
    private String formatTimeLabel(int totalSeconds) {
        if (totalSeconds < 60) {
            return totalSeconds + " secondi";
        }

        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;

        if (seconds == 0) {
            return minutes + " min";
        }

        return minutes + " min " + seconds + " sec";
    }

    // Formato tempo totale
    private String formatTotalTime(int totalSeconds) {
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;

        if (hours > 0) {
            return String.format(Locale.getDefault(), "%d:%02d:%02d", hours, minutes, seconds);
        }

        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        soundHandler.removeCallbacksAndMessages(null);

        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }

        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
            textToSpeech = null;
        }
    }

    // Salvo allenamento completato su Firestore
    private void saveCompletedWorkout() {

        // Recupero utente autenticato
        FirebaseUser currentUser = mAuth.getCurrentUser();

        // Controllo utente nullo
        if (currentUser == null) {
            Toast.makeText(requireContext(), "Utente non autenticato: allenamento non salvato", Toast.LENGTH_SHORT).show();
            return;
        }

        // Se il timer è stato aperto dalla toolbar, uso nome generico
        String finalWorkoutName;
        if (TextUtils.isEmpty(workoutName)) {
            finalWorkoutName = "Timer Tabata libero";
        } else {
            finalWorkoutName = workoutName;
        }

        // Creo dati allenamento completato
        Map<String, Object> completedWorkout = new HashMap<>();
        completedWorkout.put("workoutName", finalWorkoutName);
        completedWorkout.put("seriesCount", seriesCount);
        completedWorkout.put("workSeconds", workSeconds);
        completedWorkout.put("restSeconds", restSeconds);
        completedWorkout.put("setCount", setCount);
        completedWorkout.put("setRestSeconds", setRestSeconds);
        completedWorkout.put("preparationSeconds", 10);
        completedWorkout.put("totalSeconds", calculateTotalSeconds());
        completedWorkout.put("completedAt", System.currentTimeMillis());

        // Salvo nella sotto-collezione utente
        db.collection("users")
                .document(currentUser.getUid())
                .collection("completed_workouts")
                .add(completedWorkout)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(requireContext(), "Allenamento salvato nello storico", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(requireContext(), "Errore salvataggio allenamento", Toast.LENGTH_SHORT).show();
                });
    }

    // Listener interno per leggere il valore selezionato
    private interface OnValueSelectedListener {
        void onValueSelected(int selectedValue);
    }
}