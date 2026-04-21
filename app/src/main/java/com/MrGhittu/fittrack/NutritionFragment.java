package com.MrGhittu.fittrack;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class NutritionFragment extends Fragment {

    // Card schermata nutrizione
    MaterialCardView cardMealPlan, cardMacros, cardNutritionTips, cardShoppingList;

    // Testi descrittivi delle card
    TextView tvMealPlanDescription, tvMacrosDescription, tvTipsDescription, tvShoppingDescription;

    // Firebase
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    public NutritionFragment() {
        // Costruttore vuoto richiesto
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Collego il layout al fragment
        View view = inflater.inflate(R.layout.fragment_nutrition, container, false);

        // Collego le card al codice Java
        cardMealPlan = view.findViewById(R.id.cardMealPlan);
        cardMacros = view.findViewById(R.id.cardMacros);
        cardNutritionTips = view.findViewById(R.id.cardNutritionTips);
        cardShoppingList = view.findViewById(R.id.cardShoppingList);

        // Collego i testi al codice Java
        tvMealPlanDescription = view.findViewById(R.id.tvMealPlanDescription);
        tvMacrosDescription = view.findViewById(R.id.tvMacrosDescription);
        tvTipsDescription = view.findViewById(R.id.tvTipsDescription);
        tvShoppingDescription = view.findViewById(R.id.tvShoppingDescription);

        // Inizializzo Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Recupero utente autenticato
        FirebaseUser currentUser = mAuth.getCurrentUser();

        // Se esiste un utente, carico il goal
        if (currentUser != null) {
            loadNutritionData(currentUser);
        } else {
            // Testi di fallback
            setDefaultNutritionTexts();
        }

        // Gestione click card
        setupCardClicks();

        return view;
    }

    // Metodo per leggere il goal da Firestore
    private void loadNutritionData(FirebaseUser currentUser) {
        db.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    // Recupero il goal
                    String goal = documentSnapshot.getString("goal");

                    // Aggiorno i testi in base al goal
                    updateNutritionTexts(goal);
                })
                .addOnFailureListener(e -> {
                    // In caso di errore, mostro testi generici
                    setDefaultNutritionTexts();
                });
    }

    // Metodo per aggiornare le descrizioni in base al goal
    private void updateNutritionTexts(String goal) {

        // Se il goal è nullo o vuoto, uso testi generici
        if (goal == null || goal.trim().isEmpty()) {
            setDefaultNutritionTexts();
            return;
        }

        // Testi per Definizione
        if (goal.equalsIgnoreCase("Definizione")) {
            tvMealPlanDescription.setText("Piano alimentare orientato al controllo calorico");
            tvMacrosDescription.setText("Focus su proteine alte e bilanciamento dei carboidrati");
            tvTipsDescription.setText("Prediligi pasti sazianti, regolarità e controllo delle porzioni");
            tvShoppingDescription.setText("Lista della spesa orientata a pasti semplici e controllati");
            return;
        }

        // Testi per Massa
        if (goal.equalsIgnoreCase("Massa")) {
            tvMealPlanDescription.setText("Piano alimentare orientato al supporto della crescita muscolare");
            tvMacrosDescription.setText("Focus su proteine adeguate e apporto energetico sufficiente");
            tvTipsDescription.setText("Distribuisci bene i pasti e mantieni costanza calorica");
            tvShoppingDescription.setText("Lista della spesa orientata a pasti completi e nutrienti");
            return;
        }

        // Testi per Mantenimento
        if (goal.equalsIgnoreCase("Mantenimento")) {
            tvMealPlanDescription.setText("Piano alimentare equilibrato per mantenere i risultati");
            tvMacrosDescription.setText("Bilanciamento stabile tra carboidrati, proteine e grassi");
            tvTipsDescription.setText("Mantieni regolarità, qualità alimentare e varietà dei pasti");
            tvShoppingDescription.setText("Lista della spesa equilibrata e sostenibile nel tempo");
            return;
        }

        // Fallback se il goal non corrisponde ai casi previsti
        setDefaultNutritionTexts();
    }

    // Metodo per impostare testi generici
    private void setDefaultNutritionTexts() {
        tvMealPlanDescription.setText("Piano alimentare personale");
        tvMacrosDescription.setText("Bilanciamento in base all'obiettivo");
        tvTipsDescription.setText("Suggerimenti nutrizionali generali");
        tvShoppingDescription.setText("Organizza gli acquisti alimentari");
    }

    // Metodo per gestire il click sulle card
    private void setupCardClicks() {

        // Click card piano alimentare
        cardMealPlan.setOnClickListener(v -> {

            // Apro il fragment del piano alimentare
            androidx.navigation.Navigation.findNavController(v).navigate(R.id.mealPlanFragment);
        });

        // Click card macronutrienti
        cardMacros.setOnClickListener(v -> {

            // Apro il fragment dei macronutrienti
            androidx.navigation.Navigation.findNavController(v).navigate(R.id.macrosFragment);
        });

        // Click card consigli nutrizionali
        cardNutritionTips.setOnClickListener(v -> {

            // Apro il fragment dei consigli nutrizionali
            androidx.navigation.Navigation.findNavController(v).navigate(R.id.nutritionTipsFragment);
        });

        // Click card lista della spesa
        cardShoppingList.setOnClickListener(v -> {

            // Apro il fragment della lista della spesa
            androidx.navigation.Navigation.findNavController(v).navigate(R.id.shoppingListFragment);
        });
    }
}