package com.MrGhittu.fittrack;

import android.content.Intent; // Serve per cambiare Activity
import android.os.Bundle;
import android.view.animation.DecelerateInterpolator; // Per animazione più fluida
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class StartActivity extends AppCompatActivity {

    // Dichiarazione dei bottoni
    Button btnLogin, btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Collega il layout XML a questa Activity
        setContentView(R.layout.activity_start);

        // Collego i bottoni del layout con il codice Java
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        // I bottoni partono dal basso e salgono verso il centro

        btnLogin.animate()
                .translationY(0) // Sposta il bottone verso posizione finale
                .setDuration(1000) // Durata animazione (1 secondo)
                .setInterpolator(new DecelerateInterpolator()) // Rallenta alla fine
                .start();

        btnRegister.animate()
                .translationY(0)
                .setDuration(1200) // Leggermente più lento per effetto migliore
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // 🔹 Click sul bottone "Accedi"
        btnLogin.setOnClickListener(v -> {
            // Apre LoginActivity
            Intent intent = new Intent(StartActivity.this, LoginActivity.class);
            startActivity(intent);
        });

        // 🔹 Click sul bottone "Registrati"
        btnRegister.setOnClickListener(v -> {
            // Apre RegisterActivity
            Intent intent = new Intent(StartActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }
}