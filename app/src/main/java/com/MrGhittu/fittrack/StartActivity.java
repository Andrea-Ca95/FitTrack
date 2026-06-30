package com.MrGhittu.fittrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class StartActivity extends AppCompatActivity {

    // Componenti schermata iniziale
    private ImageView imgLogo;
    private Button btnLogin, btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Collego il layout a questa Activity
        setContentView(R.layout.activity_start);

        // Collego i componenti XML al codice Java
        imgLogo = findViewById(R.id.imgLogo);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        // Avvio animazioni iniziali
        startIntroAnimations();

        // Apro schermata login
        btnLogin.setOnClickListener(v -> {
            Intent intent = new Intent(StartActivity.this, LoginActivity.class);
            startActivity(intent);
        });

        // Apro schermata registrazione
        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(StartActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    // Gestisce le animazioni iniziali di logo e bottoni
    private void startIntroAnimations() {

        // Animazione logo dall'alto verso il centro
        imgLogo.animate()
                .translationY(0)
                .setDuration(1200)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // Animazione bottone login dal basso verso il centro
        btnLogin.animate()
                .translationY(0)
                .setDuration(1000)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        // Animazione bottone registrazione dal basso verso il centro
        btnRegister.animate()
                .translationY(0)
                .setDuration(1200)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    @Override
    protected void onStart() {
        super.onStart();

        // Controllo sessione e completezza profilo
        UserFlowManager.routeAuthenticatedUser(this);
    }
}