package com.MrGhittu.fittrack;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class MealPlanFragment extends Fragment {

    // Card categorie
    MaterialCardView cardBreakfast, cardLunch, cardSnack, cardDinner;

    // Testi
    TextView tvMealPlanSubtitle;

    // Firebase
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    // Goal utente
    String currentGoal = "";

    public MealPlanFragment() {
        // Costruttore vuoto richiesto
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Collego il layout al fragment
        View view = inflater.inflate(R.layout.fragment_meal_plan, container, false);

        // Collego i componenti XML al codice Java
        cardBreakfast = view.findViewById(R.id.cardBreakfast);
        cardLunch = view.findViewById(R.id.cardLunch);
        cardSnack = view.findViewById(R.id.cardSnack);
        cardDinner = view.findViewById(R.id.cardDinner);
        tvMealPlanSubtitle = view.findViewById(R.id.tvMealPlanSubtitle);

        // Inizializzo Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Recupero utente autenticato
        FirebaseUser currentUser = mAuth.getCurrentUser();

        // Se esiste un utente, carico il goal
        if (currentUser != null) {
            loadGoal(currentUser);
        } else {
            tvMealPlanSubtitle.setText("Scegli una categoria di pasti");
        }

        // Gestione click card
        setupCardClicks(view);

        return view;
    }

    // Metodo per leggere il goal da Firestore
    private void loadGoal(FirebaseUser currentUser) {
        db.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    // Recupero il goal
                    String goal = documentSnapshot.getString("goal");

                    // Salvo il goal corrente
                    if (goal != null) {
                        currentGoal = goal;
                    }

                    // Aggiorno il sottotitolo
                    if (currentGoal.isEmpty()) {
                        tvMealPlanSubtitle.setText("Scegli una categoria di pasti");
                    } else {
                        tvMealPlanSubtitle.setText("Suggerimenti indicativi per l'obiettivo: " + currentGoal);
                    }
                })
                .addOnFailureListener(e -> {
                    tvMealPlanSubtitle.setText("Scegli una categoria di pasti");
                });
    }

    // Metodo per gestire il click sulle card
    private void setupCardClicks(View view) {

        // Click colazioni
        cardBreakfast.setOnClickListener(v -> openCategory(v, "COLAZIONI"));

        // Click pranzi
        cardLunch.setOnClickListener(v -> openCategory(v, "PRANZI"));

        // Click spuntini
        cardSnack.setOnClickListener(v -> openCategory(v, "SPUNTINI"));

        // Click cene
        cardDinner.setOnClickListener(v -> openCategory(v, "CENE"));
    }

    // Metodo per aprire il dettaglio categoria
    private void openCategory(View view, String category) {

        // Creo bundle dati
        Bundle bundle = new Bundle();
        bundle.putString("category", category);
        bundle.putString("goal", currentGoal);

        // Apro il fragment dettaglio
        Navigation.findNavController(view).navigate(R.id.mealCategoryFragment, bundle);
    }
}