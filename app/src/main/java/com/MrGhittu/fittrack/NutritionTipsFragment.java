package com.MrGhittu.fittrack;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class NutritionTipsFragment extends Fragment {

    // Componenti grafici
    TextView tvGoalFocusText, tvPrinciplesText, tvHabitsText, tvTrackingText;

    // Firebase
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    // Goal utente
    String currentGoal = "";

    public NutritionTipsFragment() {
        // Costruttore vuoto richiesto
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Collego il layout al fragment
        View view = inflater.inflate(R.layout.fragment_nutrition_tips, container, false);

        // Collego i componenti XML al codice Java
        tvGoalFocusText = view.findViewById(R.id.tvGoalFocusText);
        tvPrinciplesText = view.findViewById(R.id.tvPrinciplesText);
        tvHabitsText = view.findViewById(R.id.tvHabitsText);
        tvTrackingText = view.findViewById(R.id.tvTrackingText);

        // Inizializzo Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Recupero utente autenticato
        FirebaseUser currentUser = mAuth.getCurrentUser();

        // Se l'utente esiste, leggo il goal
        if (currentUser != null) {
            loadGoalAndSetupTexts(currentUser);
        } else {
            // Se non trovo l'utente, imposto testi generici
            setupTexts("");
        }

        return view;
    }

    // Metodo per leggere il goal da Firestore
    private void loadGoalAndSetupTexts(FirebaseUser currentUser) {
        db.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    // Recupero il goal utente
                    String goal = documentSnapshot.getString("goal");

                    // Salvo il goal corrente
                    if (goal != null) {
                        currentGoal = goal;
                    }

                    // Imposto i testi della schermata
                    setupTexts(currentGoal);
                })
                .addOnFailureListener(e -> {
                    // In caso di errore uso testi generici
                    setupTexts("");
                });
    }

    // Metodo per impostare tutti i testi
    private void setupTexts(String goal) {

        // Testo focus obiettivo
        tvGoalFocusText.setText(getGoalFocusText(goal));

        // Testo principi base
        tvPrinciplesText.setText(
                "• Non vivere il piano alimentare come schema rigido giorno per giorno\n\n" +
                        "• Scegli alimenti semplici e combinazioni sostenibili nel tempo\n\n" +
                        "• Le quantità sono indicative: conta anche sazietà e gestione personale\n\n" +
                        "• Conta più la qualità e la costanza che la perfezione di un singolo pasto"
        );

        // Testo abitudini utili
        tvHabitsText.setText(
                "• Alterna le fonti proteiche durante la settimana\n\n" +
                        "• Evita monotonia alimentare e pasti sempre identici\n\n" +
                        "• Organizza gli spuntini tra i pasti in modo regolare\n\n" +
                        "• Mantieni una routine semplice che riesci davvero a seguire"
        );

        // Testo monitoraggio
        tvTrackingText.setText(
                "• Monitora i progressi con foto periodiche in condizioni simili\n\n" +
                        "• Controlla andamento fisico e costanza nel tempo\n\n" +
                        "• Valuta i risultati settimana dopo settimana, non giorno per giorno\n\n" +
                        "• Adatta il percorso in modo graduale senza cambiare tutto subito"
        );
    }

    // Metodo per testo specifico in base al goal
    private String getGoalFocusText(String goal) {

        // Caso definizione
        if (goal.equalsIgnoreCase("Definizione")) {
            return "In definizione conviene privilegiare regolarità, pasti sazianti, controllo delle porzioni e fonti proteiche magre. L'obiettivo è restare costanti senza irrigidire troppo la gestione quotidiana.";
        }

        // Caso massa
        if (goal.equalsIgnoreCase("Massa")) {
            return "In massa è utile puntare su continuità calorica, pasti completi, buona distribuzione delle proteine e combinazioni alimentari facili da mantenere nel tempo.";
        }

        // Caso mantenimento
        if (goal.equalsIgnoreCase("Mantenimento")) {
            return "In mantenimento conta soprattutto l'equilibrio: varietà, qualità alimentare, stabilità nelle abitudini e buon controllo della routine settimanale.";
        }

        // Caso generico
        return "Usa questi consigli come linee guida generali per migliorare costanza, organizzazione e qualità delle scelte alimentari.";
    }
}