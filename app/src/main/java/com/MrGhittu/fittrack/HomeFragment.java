package com.MrGhittu.fittrack;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class HomeFragment extends Fragment {

    // Componenti grafici
    TextView tvHomeWelcome, tvHomeGoal;

    // Firebase
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    public HomeFragment() {
        // Costruttore vuoto richiesto
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Collego il layout al fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Collego i componenti XML al codice Java
        tvHomeWelcome = view.findViewById(R.id.tvHomeWelcome);
        tvHomeGoal = view.findViewById(R.id.tvHomeGoal);

        // Inizializzo Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Recupero utente attualmente loggato
        FirebaseUser currentUser = mAuth.getCurrentUser();

        // Se esiste un utente, carico i dati
        if (currentUser != null) {
            loadHomeData(currentUser);
        }

        return view;
    }

    // Metodo per leggere i dati home da Firestore
    private void loadHomeData(FirebaseUser currentUser) {
        db.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    // Recupero nome e obiettivo
                    String name = documentSnapshot.getString("name");
                    String goal = documentSnapshot.getString("goal");

                    // Mostro nome
                    if (name != null && !name.trim().isEmpty()) {
                        tvHomeWelcome.setText("Benvenuto " + name);
                    } else {
                        tvHomeWelcome.setText("Benvenuto " + currentUser.getEmail());
                    }

                    // Mostro obiettivo
                    if (goal != null && !goal.trim().isEmpty()) {
                        tvHomeGoal.setText("Obiettivo: " + goal);
                    } else {
                        tvHomeGoal.setText("Obiettivo: non impostato");
                    }
                })
                .addOnFailureListener(e -> {
                    // Fallback in caso di errore
                    tvHomeWelcome.setText("Benvenuto " + currentUser.getEmail());
                    tvHomeGoal.setText("Obiettivo: non disponibile");
                });
    }
}