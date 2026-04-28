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

public class WorkoutFragment extends Fragment {

    // Card allenamenti
    MaterialCardView cardWorkout1, cardWorkout2, cardWorkout3;

    // Testi schermata
    TextView tvWorkoutSubtitle;

    // Testi card 1
    TextView tvWorkout1Name, tvWorkout1Subtitle, tvWorkout1Count;

    // Testi card 2
    TextView tvWorkout2Name, tvWorkout2Subtitle, tvWorkout2Count;

    // Testi card 3
    TextView tvWorkout3Name, tvWorkout3Subtitle, tvWorkout3Count;

    // Firebase
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    // Goal utente
    String currentGoal = "";

    public WorkoutFragment() {
        // Costruttore vuoto richiesto
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Collego il layout al fragment
        View view = inflater.inflate(R.layout.fragment_workout, container, false);

        // Collego le card al codice Java
        cardWorkout1 = view.findViewById(R.id.cardWorkout1);
        cardWorkout2 = view.findViewById(R.id.cardWorkout2);
        cardWorkout3 = view.findViewById(R.id.cardWorkout3);

        // Collego il sottotitolo schermata al codice Java
        tvWorkoutSubtitle = view.findViewById(R.id.tvWorkoutSubtitle);

        // Collego i testi card 1
        tvWorkout1Name = view.findViewById(R.id.tvWorkout1Name);
        tvWorkout1Subtitle = view.findViewById(R.id.tvWorkout1Subtitle);
        tvWorkout1Count = view.findViewById(R.id.tvWorkout1Count);

        // Collego i testi card 2
        tvWorkout2Name = view.findViewById(R.id.tvWorkout2Name);
        tvWorkout2Subtitle = view.findViewById(R.id.tvWorkout2Subtitle);
        tvWorkout2Count = view.findViewById(R.id.tvWorkout2Count);

        // Collego i testi card 3
        tvWorkout3Name = view.findViewById(R.id.tvWorkout3Name);
        tvWorkout3Subtitle = view.findViewById(R.id.tvWorkout3Subtitle);
        tvWorkout3Count = view.findViewById(R.id.tvWorkout3Count);

        // Inizializzo Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Recupero utente autenticato
        FirebaseUser currentUser = mAuth.getCurrentUser();

        // Se l'utente esiste, carico il goal
        if (currentUser != null) {
            loadGoalAndSetupWorkouts(currentUser, view);
        } else {
            // Se non trovo l'utente, imposto workout generici
            setupMaintenanceWorkouts(view);
        }

        return view;
    }

    // Metodo per leggere il goal da Firestore
    private void loadGoalAndSetupWorkouts(FirebaseUser currentUser, View view) {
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

                    // Imposto la lista workout in base al goal
                    setupWorkoutsByGoal(view, currentGoal);
                })
                .addOnFailureListener(e -> {
                    // In caso di errore uso workout generici
                    setupMaintenanceWorkouts(view);
                });
    }

    // Metodo per scegliere i workout in base al goal
    private void setupWorkoutsByGoal(View view, String goal) {

        // Caso definizione
        if (goal.equalsIgnoreCase("Definizione")) {
            tvWorkoutSubtitle.setText("Allenamenti proposti per l'obiettivo: Definizione");

            setWorkoutCard1("Full Body Metabolico", "Circuito generale e ritmo alto", "6 esercizi");
            setWorkoutCard2("Upper + Core", "Parte superiore e addome", "5 esercizi");
            setWorkoutCard3("Lower + Cardio", "Gambe e lavoro finale cardio", "6 esercizi");

            setupWorkoutClicks(view,
                    "Full Body Metabolico", "Circuito generale e ritmo alto", "6 esercizi",
                    "Upper + Core", "Parte superiore e addome", "5 esercizi",
                    "Lower + Cardio", "Gambe e lavoro finale cardio", "6 esercizi");
            return;
        }

        // Caso massa
        if (goal.equalsIgnoreCase("Massa")) {
            tvWorkoutSubtitle.setText("Allenamenti proposti per l'obiettivo: Massa");

            setWorkoutCard1("Push", "Petto, spalle e tricipiti", "6 esercizi");
            setWorkoutCard2("Pull", "Schiena e bicipiti", "6 esercizi");
            setWorkoutCard3("Legs", "Gambe e glutei", "6 esercizi");

            setupWorkoutClicks(view,
                    "Push", "Petto, spalle e tricipiti", "6 esercizi",
                    "Pull", "Schiena e bicipiti", "6 esercizi",
                    "Legs", "Gambe e glutei", "6 esercizi");
            return;
        }

        // Caso mantenimento o fallback
        setupMaintenanceWorkouts(view);
    }

    // Metodo per impostare workout mantenimento
    private void setupMaintenanceWorkouts(View view) {
        tvWorkoutSubtitle.setText("Allenamenti proposti per l'obiettivo: Mantenimento");

        setWorkoutCard1("Full Body A", "Richiamo completo del corpo", "5 esercizi");
        setWorkoutCard2("Full Body B", "Variante completa e bilanciata", "5 esercizi");
        setWorkoutCard3("Core + Mobilità", "Addome, postura e mobilità", "4 esercizi");

        setupWorkoutClicks(view,
                "Full Body A", "Richiamo completo del corpo", "5 esercizi",
                "Full Body B", "Variante completa e bilanciata", "5 esercizi",
                "Core + Mobilità", "Addome, postura e mobilità", "4 esercizi");
    }

    // Metodo per impostare la card 1
    private void setWorkoutCard1(String name, String subtitle, String count) {
        tvWorkout1Name.setText(name);
        tvWorkout1Subtitle.setText(subtitle);
        tvWorkout1Count.setText(count);
    }

    // Metodo per impostare la card 2
    private void setWorkoutCard2(String name, String subtitle, String count) {
        tvWorkout2Name.setText(name);
        tvWorkout2Subtitle.setText(subtitle);
        tvWorkout2Count.setText(count);
    }

    // Metodo per impostare la card 3
    private void setWorkoutCard3(String name, String subtitle, String count) {
        tvWorkout3Name.setText(name);
        tvWorkout3Subtitle.setText(subtitle);
        tvWorkout3Count.setText(count);
    }

    // Metodo per gestire i click delle card
    private void setupWorkoutClicks(
            View view,
            String name1, String subtitle1, String count1,
            String name2, String subtitle2, String count2,
            String name3, String subtitle3, String count3) {

        // Click card 1
        cardWorkout1.setOnClickListener(v -> {
            openWorkoutDetail(v, name1, subtitle1, count1);
        });

        // Click card 2
        cardWorkout2.setOnClickListener(v -> {
            openWorkoutDetail(v, name2, subtitle2, count2);
        });

        // Click card 3
        cardWorkout3.setOnClickListener(v -> {
            openWorkoutDetail(v, name3, subtitle3, count3);
        });
    }

    // Metodo per aprire il dettaglio allenamento
    private void openWorkoutDetail(View view, String name, String subtitle, String count) {

        // Creo bundle dati
        Bundle bundle = new Bundle();
        bundle.putString("workout_name", name);
        bundle.putString("workout_subtitle", subtitle);
        bundle.putString("workout_count", count);
        bundle.putString("goal", currentGoal);

        // Apro il fragment dettaglio
        Navigation.findNavController(view).navigate(R.id.workoutDetailFragment, bundle);
    }
}