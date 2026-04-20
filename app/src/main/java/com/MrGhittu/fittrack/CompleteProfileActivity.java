package com.MrGhittu.fittrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class CompleteProfileActivity extends AppCompatActivity {

    // Componenti UI
    EditText etName;
    RadioGroup radioGroupGoal;
    Button btnSaveProfile;

    // Firebase
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complete_profile);

        // Collegamento componenti UI
        etName = findViewById(R.id.etName);
        radioGroupGoal = findViewById(R.id.radioGroupGoal);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);

        // Inizializzazione Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Click sul bottone salva
        btnSaveProfile.setOnClickListener(v -> {

            // Lettura nome
            String name = etName.getText().toString().trim();

            // Recupero id del RadioButton selezionato
            int selectedGoalId = radioGroupGoal.getCheckedRadioButtonId();

            // Controllo nome vuoto
            if (name.isEmpty()) {
                Toast.makeText(this, "Inserisci il nome", Toast.LENGTH_SHORT).show();
                return;
            }

            // Controllo obiettivo non selezionato
            if (selectedGoalId == -1) {
                Toast.makeText(this, "Seleziona un obiettivo", Toast.LENGTH_SHORT).show();
                return;
            }

            // Recupero utente autenticato
            FirebaseUser currentUser = mAuth.getCurrentUser();

            // Controllo utente nullo
            if (currentUser == null) {
                Toast.makeText(this, "Utente non autenticato", Toast.LENGTH_SHORT).show();
                return;
            }

            // Recupero testo del RadioButton selezionato
            RadioButton selectedGoal = findViewById(selectedGoalId);
            String goal = selectedGoal.getText().toString();

            // Creo mappa dati profilo
            Map<String, Object> userProfile = new HashMap<>();
            userProfile.put("uid", currentUser.getUid());
            userProfile.put("email", currentUser.getEmail());
            userProfile.put("name", name);
            userProfile.put("goal", goal);

            // Salvataggio su Firestore
            db.collection("users")
                    .document(currentUser.getUid())
                    .set(userProfile)
                    .addOnSuccessListener(unused -> {
                        // Salvataggio riuscito
                        Toast.makeText(this, "Profilo salvato", Toast.LENGTH_SHORT).show();

                        // Apro la schermata principale
                        Intent intent = new Intent(CompleteProfileActivity.this, MainActivity.class);
                        startActivity(intent);

                        // Chiudo questa Activity
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Errore salvataggio: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }
}