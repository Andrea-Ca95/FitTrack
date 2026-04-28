package com.MrGhittu.fittrack;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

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

        // Aggiorno i valori iniziali
        updateDisplayedValues();

        // Gestisco click sui selettori
        setupPickers();

        // Gestisco bottone avvio/stop
        setupTimerButton();

        return view;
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

        btnStartTimer.setText("Ferma timer");

        startWorkPhase();
    }

    // Fase lavoro
    private void startWorkPhase() {
        tvTimerStatus.setText("Set " + currentSet + "/" + setCount
                + " - Serie " + currentSeries + "/" + seriesCount
                + " - Lavoro");

        startCountdown(workSeconds, this::afterWorkPhase);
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

        startCountdown(setRestSeconds, () -> {
            currentSet++;
            currentSeries = 1;
            startWorkPhase();
        });
    }

    // Countdown generico
    private void startCountdown(int seconds, Runnable onFinishAction) {
        if (seconds <= 0) {
            onFinishAction.run();
            return;
        }

        tvCountdown.setText(formatTime(seconds));

        countDownTimer = new CountDownTimer(seconds * 1000L, 1000L) {

            @Override
            public void onTick(long millisUntilFinished) {
                int secondsLeft = (int) (millisUntilFinished / 1000L);
                tvCountdown.setText(formatTime(secondsLeft));
            }

            @Override
            public void onFinish() {
                tvCountdown.setText("00:00");
                onFinishAction.run();
            }
        };

        countDownTimer.start();
    }

    // Stop timer manuale
    private void stopTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        timerRunning = false;
        btnStartTimer.setText("Avvia il timer");
        tvTimerStatus.setText("Timer fermato");
        tvCountdown.setText("00:00");
    }

    // Fine timer
    private void finishTimer() {
        timerRunning = false;
        btnStartTimer.setText("Avvia il timer");
        tvTimerStatus.setText("Allenamento completato");
        tvCountdown.setText("00:00");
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

        return String.format("%02d:%02d", minutes, seconds);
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
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        }

        return String.format("%02d:%02d", minutes, seconds);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }

    // Listener interno per leggere il valore selezionato
    private interface OnValueSelectedListener {
        void onValueSelected(int selectedValue);
    }
}