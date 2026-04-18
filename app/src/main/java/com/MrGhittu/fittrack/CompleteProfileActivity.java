package com.MrGhittu.fittrack;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CompleteProfileActivity extends AppCompatActivity {

    // Campi UI
    EditText etName;
    RadioGroup radioGroupGoal;
    Button btnSaveProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complete_profile);

        // Collegamento componenti UI
        etName = findViewById(R.id.etName);
        radioGroupGoal = findViewById(R.id.radioGroupGoal);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);

        // Click bottone salva
        btnSaveProfile.setOnClickListener(v -> {

            // Leggo il nome
            String name = etName.getText().toString().trim();

            // Recupero il RadioButton selezionato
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

            // Ricavo il testo del RadioButton selezionato
            RadioButton selectedGoal = findViewById(selectedGoalId);
            String goal = selectedGoal.getText().toString();

            // Test temporaneo
            Toast.makeText(this, "Nome: " + name + " - Obiettivo: " + goal, Toast.LENGTH_LONG).show();

            // Qui dopo salveremo i dati su Firestore
        });
    }
}