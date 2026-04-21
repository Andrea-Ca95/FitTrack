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

public class MacrosFragment extends Fragment {

    // Componenti grafici
    TextView tvGoalFocusMacros;
    TextView tvProteinText;
    TextView tvCarbsText;
    TextView tvFatsText;
    TextView tvPracticalTipsText;

    // Firebase
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    // Goal utente
    String currentGoal = "";

    public MacrosFragment() {
        // Costruttore vuoto richiesto
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Collego il layout al fragment
        View view = inflater.inflate(R.layout.fragment_macros, container, false);

        // Collego i componenti XML al codice Java
        tvGoalFocusMacros = view.findViewById(R.id.tvGoalFocusMacros);
        tvProteinText = view.findViewById(R.id.tvProteinText);
        tvCarbsText = view.findViewById(R.id.tvCarbsText);
        tvFatsText = view.findViewById(R.id.tvFatsText);
        tvPracticalTipsText = view.findViewById(R.id.tvPracticalTipsText);

        // Inizializzo Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Recupero utente autenticato
        FirebaseUser currentUser = mAuth.getCurrentUser();

        // Se l'utente esiste, leggo il goal
        if (currentUser != null) {
            loadGoalAndSetupTexts(currentUser);
        } else {
            // Se non trovo l'utente, uso testi generici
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
        tvGoalFocusMacros.setText(getGoalFocusText(goal));

        // Testo proteine
        tvProteinText.setText(
                "Le proteine aiutano a sostenere massa muscolare, recupero e sazietà.\n\n" +
                        "Fonti utili: pollo, tacchino, uova, yogurt greco, tonno, salmone, legumi, fiocchi di latte."
        );

        // Testo carboidrati
        tvCarbsText.setText(
                "I carboidrati forniscono energia e supportano allenamento e recupero.\n\n" +
                        "Fonti utili: avena, riso, patate, frutta, cereali integrali, legumi."
        );

        // Testo grassi
        tvFatsText.setText(
                "I grassi supportano equilibrio ormonale, sazietà e qualità della dieta.\n\n" +
                        "Fonti utili: olio extravergine, frutta secca, avocado, salmone, semi, burro di arachidi in quantità moderate."
        );

        // Testo consigli pratici
        tvPracticalTipsText.setText(getPracticalTips(goal));
    }

    // Metodo per testo focus obiettivo
    private String getGoalFocusText(String goal) {

        // Caso definizione
        if (goal.equalsIgnoreCase("Definizione")) {
            return "In definizione conviene mantenere proteine alte, controllare i carboidrati in base all'attività e non eccedere con i grassi. L'obiettivo è restare sazi e costanti.";
        }

        // Caso massa
        if (goal.equalsIgnoreCase("Massa")) {
            return "In massa è utile aumentare gradualmente l'energia totale, mantenere una buona quota proteica e distribuire bene i carboidrati durante la giornata.";
        }

        // Caso mantenimento
        if (goal.equalsIgnoreCase("Mantenimento")) {
            return "In mantenimento conta soprattutto l'equilibrio tra i macronutrienti, senza estremizzare tagli o surplus troppo marcati.";
        }

        // Caso generico
        return "I macronutrienti vanno gestiti in modo equilibrato in base a obiettivo, allenamento e sostenibilità quotidiana.";
    }

    // Metodo per consigli pratici finali
    private String getPracticalTips(String goal) {

        // Caso definizione
        if (goal.equalsIgnoreCase("Definizione")) {
            return
                    "• Mantieni proteine presenti in ogni pasto\n\n" +
                            "• Concentrati su carboidrati utili e ben gestiti\n\n" +
                            "• Usa verdure e alimenti sazianti per controllare la fame\n\n" +
                            "• Evita di abbassare troppo i grassi essenziali";
        }

        // Caso massa
        if (goal.equalsIgnoreCase("Massa")) {
            return
                    "• Non saltare pasti importanti\n\n" +
                            "• Distribuisci carboidrati e proteine durante la giornata\n\n" +
                            "• Usa alimenti energetici ma gestibili nel tempo\n\n" +
                            "• Punta alla costanza più che all'eccesso";
        }

        // Caso mantenimento
        if (goal.equalsIgnoreCase("Mantenimento")) {
            return
                    "• Mantieni varietà e regolarità\n\n" +
                            "• Non estremizzare nessun macro\n\n" +
                            "• Adatta i carboidrati ai giorni più o meno attivi\n\n" +
                            "• Tieni una base alimentare semplice e sostenibile";
        }

        // Caso generico
        return
                "• Inserisci una fonte proteica in ogni pasto\n\n" +
                        "• Gestisci i carboidrati in base al livello di attività\n\n" +
                        "• Non trascurare la qualità dei grassi\n\n" +
                        "• Cerca equilibrio e continuità nel tempo";
    }
}