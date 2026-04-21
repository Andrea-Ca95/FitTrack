package com.MrGhittu.fittrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class StartActivity extends AppCompatActivity {

    // Bottoni schermata iniziale
    Button btnLogin, btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Collego il layout a questa Activity
        setContentView(R.layout.activity_start);

        // Collego i componenti XML al codice Java
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        // Animazione bottone login
        btnLogin.animate()
                .translationY(0)
                .setDuration(1000)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // Animazione bottone registrazione
        btnRegister.animate()
                .translationY(0)
                .setDuration(1200)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // Apertura schermata login
        btnLogin.setOnClickListener(v -> {
            Intent intent = new Intent(StartActivity.this, LoginActivity.class);
            startActivity(intent);
        });

        // Apertura schermata registrazione
        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(StartActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();

        // Controllo sessione e completezza profilo
        UserFlowManager.routeAuthenticatedUser(this);
    }
}