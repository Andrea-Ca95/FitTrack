package com.MrGhittu.fittrack;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CompletedWorkoutsFragment extends Fragment {

    // Componenti grafici
    private TextView tvEmptyCompletedWorkouts;
    private LinearLayout layoutCompletedWorkoutsList;

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    public CompletedWorkoutsFragment() {
        // Costruttore vuoto richiesto
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Collego il layout al fragment
        View view = inflater.inflate(R.layout.fragment_completed_workouts, container, false);

        // Collego componenti XML
        tvEmptyCompletedWorkouts = view.findViewById(R.id.tvEmptyCompletedWorkouts);
        layoutCompletedWorkoutsList = view.findViewById(R.id.layoutCompletedWorkoutsList);

        // Inizializzo Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Recupero utente autenticato
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            loadCompletedWorkouts(currentUser);
        } else {
            showEmptyState();
        }

        return view;
    }

    // Carico allenamenti completati da Firestore
    private void loadCompletedWorkouts(FirebaseUser currentUser) {
        db.collection("users")
                .document(currentUser.getUid())
                .collection("completed_workouts")
                .orderBy("completedAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    // Pulisco lista prima di ricrearla
                    layoutCompletedWorkoutsList.removeAllViews();

                    // Lista vuota
                    if (queryDocumentSnapshots.isEmpty()) {
                        showEmptyState();
                        return;
                    }

                    // Nascondo messaggio vuoto
                    tvEmptyCompletedWorkouts.setVisibility(View.GONE);

                    // Creo una card per ogni allenamento completato
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        addCompletedWorkoutCard(currentUser, document);
                    }
                })
                .addOnFailureListener(e -> {
                    showEmptyState();
                });
    }

    // Aggiungo una card allenamento completato
    private void addCompletedWorkoutCard(FirebaseUser currentUser, QueryDocumentSnapshot document) {

        // Recupero dati Firestore
        String documentId = document.getId();
        String workoutName = document.getString("workoutName");
        Long completedAt = document.getLong("completedAt");
        Long seriesCount = document.getLong("seriesCount");
        Long workSeconds = document.getLong("workSeconds");
        Long restSeconds = document.getLong("restSeconds");
        Long setCount = document.getLong("setCount");
        Long setRestSeconds = document.getLong("setRestSeconds");
        Long preparationSeconds = document.getLong("preparationSeconds");
        Long totalSeconds = document.getLong("totalSeconds");

        // Fallback dati mancanti
        if (workoutName == null || workoutName.trim().isEmpty()) {
            workoutName = "Allenamento";
        }

        String dateText = "Data non disponibile";
        if (completedAt != null) {
            dateText = formatWorkoutDate(completedAt);
        }

        String detailsText =
                "Serie: " + safeLong(seriesCount) + "\n" +
                        "Lavoro: " + formatTime(safeLong(workSeconds)) + "\n" +
                        "Riposo: " + formatTime(safeLong(restSeconds)) + "\n" +
                        "Set: " + safeLong(setCount) + "\n" +
                        "Riposo tra set: " + formatTime(safeLong(setRestSeconds)) + "\n" +
                        "Tempo totale: " + formatTotalTime(safeLong(totalSeconds));

        // Creo card
        MaterialCardView cardView = new MaterialCardView(requireContext());
        cardView.setRadius(dp(16));
        cardView.setCardElevation(dp(4));
        cardView.setUseCompatPadding(true);
        cardView.setClickable(true);
        cardView.setFocusable(true);

        // Margini card
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, dp(12));
        cardView.setLayoutParams(cardParams);

        // Contenitore interno card
        LinearLayout cardContent = new LinearLayout(requireContext());
        cardContent.setOrientation(LinearLayout.VERTICAL);
        cardContent.setPadding(dp(20), dp(18), dp(20), dp(18));

        // Titolo workout
        TextView tvWorkoutName = new TextView(requireContext());
        tvWorkoutName.setText(workoutName);
        tvWorkoutName.setTextSize(20);
        tvWorkoutName.setTypeface(tvWorkoutName.getTypeface(), android.graphics.Typeface.BOLD);

        // Data workout
        TextView tvWorkoutDate = new TextView(requireContext());
        tvWorkoutDate.setText(dateText);
        tvWorkoutDate.setTextSize(14);

        // Dettagli workout
        TextView tvWorkoutDetails = new TextView(requireContext());
        tvWorkoutDetails.setText(detailsText);
        tvWorkoutDetails.setTextSize(15);
        tvWorkoutDetails.setLineSpacing(dp(3), 1.0f);

        // Nota click
        TextView tvOpenHint = new TextView(requireContext());
        tvOpenHint.setText("Tocca per vedere dettaglio o eliminare");
        tvOpenHint.setTextSize(13);
        tvOpenHint.setTypeface(tvOpenHint.getTypeface(), android.graphics.Typeface.ITALIC);

        // Margini testi
        LinearLayout.LayoutParams dateParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        dateParams.setMargins(0, dp(8), 0, 0);

        LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        detailsParams.setMargins(0, dp(12), 0, 0);

        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        hintParams.setMargins(0, dp(12), 0, 0);

        // Aggiungo testi alla card
        cardContent.addView(tvWorkoutName);
        cardContent.addView(tvWorkoutDate, dateParams);
        cardContent.addView(tvWorkoutDetails, detailsParams);
        cardContent.addView(tvOpenHint, hintParams);

        // Aggiungo contenuto alla card
        cardView.addView(cardContent);

        // Dati finali per click card
        String finalWorkoutName = workoutName;
        String finalDateText = dateText;
        long finalSeriesCount = safeLong(seriesCount);
        long finalWorkSeconds = safeLong(workSeconds);
        long finalRestSeconds = safeLong(restSeconds);
        long finalSetCount = safeLong(setCount);
        long finalSetRestSeconds = safeLong(setRestSeconds);
        long finalPreparationSeconds = safeLong(preparationSeconds);
        long finalTotalSeconds = safeLong(totalSeconds);

        // Click card per dettaglio
        cardView.setOnClickListener(v -> {
            showWorkoutDetailDialog(
                    currentUser,
                    documentId,
                    finalWorkoutName,
                    finalDateText,
                    finalSeriesCount,
                    finalWorkSeconds,
                    finalRestSeconds,
                    finalSetCount,
                    finalSetRestSeconds,
                    finalPreparationSeconds,
                    finalTotalSeconds
            );
        });

        // Aggiungo card alla lista
        layoutCompletedWorkoutsList.addView(cardView);
    }

    // Mostro dettaglio allenamento storico
    private void showWorkoutDetailDialog(FirebaseUser currentUser,
                                         String documentId,
                                         String workoutName,
                                         String dateText,
                                         long seriesCount,
                                         long workSeconds,
                                         long restSeconds,
                                         long setCount,
                                         long setRestSeconds,
                                         long preparationSeconds,
                                         long totalSeconds) {

        String detailMessage =
                "Data: " + dateText + "\n\n" +
                        "Serie: " + seriesCount + "\n" +
                        "Lavoro: " + formatTime(workSeconds) + "\n" +
                        "Riposo: " + formatTime(restSeconds) + "\n" +
                        "Set: " + setCount + "\n" +
                        "Riposo tra set: " + formatTime(setRestSeconds) + "\n" +
                        "Preparazione iniziale: " + formatTime(preparationSeconds) + "\n\n" +
                        "Tempo totale: " + formatTotalTime(totalSeconds);

        new AlertDialog.Builder(requireContext())
                .setTitle(workoutName)
                .setMessage(detailMessage)
                .setPositiveButton("Chiudi", null)
                .setNegativeButton("Elimina", (dialog, which) -> {
                    showDeleteConfirmationDialog(currentUser, documentId, workoutName);
                })
                .show();
    }

    // Conferma eliminazione allenamento
    private void showDeleteConfirmationDialog(FirebaseUser currentUser,
                                              String documentId,
                                              String workoutName) {

        new AlertDialog.Builder(requireContext())
                .setTitle("Eliminare allenamento?")
                .setMessage("Vuoi eliminare \"" + workoutName + "\" dallo storico?")
                .setPositiveButton("Elimina", (dialog, which) -> {
                    deleteCompletedWorkout(currentUser, documentId);
                })
                .setNegativeButton("Annulla", null)
                .show();
    }

    // Elimino allenamento completato da Firestore
    private void deleteCompletedWorkout(FirebaseUser currentUser, String documentId) {
        db.collection("users")
                .document(currentUser.getUid())
                .collection("completed_workouts")
                .document(documentId)
                .delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(requireContext(), "Allenamento eliminato", Toast.LENGTH_SHORT).show();

                    // Ricarico lo storico aggiornato
                    loadCompletedWorkouts(currentUser);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(requireContext(), "Errore eliminazione allenamento", Toast.LENGTH_SHORT).show();
                });
    }

    // Stato vuoto
    private void showEmptyState() {
        tvEmptyCompletedWorkouts.setVisibility(View.VISIBLE);
        layoutCompletedWorkoutsList.removeAllViews();
    }

    // Fallback Long nullo
    private long safeLong(Long value) {
        if (value == null) {
            return 0;
        }

        return value;
    }

    // Format data
    private String formatWorkoutDate(long timestamp) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        return dateFormat.format(new Date(timestamp));
    }

    // Format mm:ss
    private String formatTime(long totalSeconds) {
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;

        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }

    // Format tempo totale
    private String formatTotalTime(long totalSeconds) {
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        if (hours > 0) {
            return String.format(Locale.getDefault(), "%d:%02d:%02d", hours, minutes, seconds);
        }

        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }

    // Conversione dp in pixel
    private int dp(int value) {
        return (int) (value * requireContext().getResources().getDisplayMetrics().density);
    }
}