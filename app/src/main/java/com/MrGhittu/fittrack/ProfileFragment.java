package com.MrGhittu.fittrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileFragment extends Fragment {

    // Componenti grafici
    TextView tvProfileName, tvProfileEmail, tvProfileGoal;
    Button btnLogoutProfile;

    // Firebase
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    public ProfileFragment() {
        // Costruttore vuoto richiesto
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Collego il layout al fragment
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // Collego i componenti XML al codice Java
        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        tvProfileGoal = view.findViewById(R.id.tvProfileGoal);
        btnLogoutProfile = view.findViewById(R.id.btnLogoutProfile);

        // Inizializzo Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Recupero utente attualmente loggato
        FirebaseUser currentUser = mAuth.getCurrentUser();

        // Se esiste un utente, carico i dati
        if (currentUser != null) {
            loadProfileData(currentUser);
        }

        // Gestione click logout
        btnLogoutProfile.setOnClickListener(v -> {

            // Logout utente
            mAuth.signOut();

            // Torno alla schermata iniziale
            Intent intent = new Intent(requireActivity(), StartActivity.class);
            startActivity(intent);

            // Chiudo la Activity contenitore
            requireActivity().finish();
        });

        return view;
    }

    // Metodo per leggere i dati profilo da Firestore
    private void loadProfileData(FirebaseUser currentUser) {
        db.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    // Recupero dati
                    String name = documentSnapshot.getString("name");
                    String goal = documentSnapshot.getString("goal");

                    // Mostro nome
                    if (name != null && !name.trim().isEmpty()) {
                        tvProfileName.setText("Nome: " + name);
                    } else {
                        tvProfileName.setText("Nome: non disponibile");
                    }

                    // Mostro email
                    if (currentUser.getEmail() != null) {
                        tvProfileEmail.setText("Email: " + currentUser.getEmail());
                    } else {
                        tvProfileEmail.setText("Email: non disponibile");
                    }

                    // Mostro obiettivo
                    if (goal != null && !goal.trim().isEmpty()) {
                        tvProfileGoal.setText("Obiettivo: " + goal);
                    } else {
                        tvProfileGoal.setText("Obiettivo: non disponibile");
                    }
                })
                .addOnFailureListener(e -> {
                    // Fallback in caso di errore
                    tvProfileName.setText("Nome: non disponibile");
                    tvProfileEmail.setText("Email: " + currentUser.getEmail());
                    tvProfileGoal.setText("Obiettivo: non disponibile");
                });
    }
}