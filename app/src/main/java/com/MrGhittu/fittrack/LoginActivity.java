package com.MrGhittu.fittrack;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    // Campi input
    EditText etEmail, etPassword;

    // Bottoni
    Button btnLogin;
    ImageButton btnTogglePasswordLogin;

    // Firebase Authentication
    FirebaseAuth mAuth;

    // Stato visibilità password
    boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Collego il layout a questa Activity
        setContentView(R.layout.activity_login);

        // Collego i componenti XML al codice Java
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnTogglePasswordLogin = findViewById(R.id.btnTogglePasswordLogin);

        // Inizializzo Firebase Authentication
        mAuth = FirebaseAuth.getInstance();

        // Nascondo la password all'avvio
        etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
        btnTogglePasswordLogin.setImageResource(R.drawable.ic_visibility_off);

        // Gestione click sul bottone occhio
        btnTogglePasswordLogin.setOnClickListener(v -> {

            // Mostro o nascondo la password
            if (isPasswordVisible) {
                etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                btnTogglePasswordLogin.setImageResource(R.drawable.ic_visibility_off);
                isPasswordVisible = false;
            } else {
                etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                btnTogglePasswordLogin.setImageResource(R.drawable.ic_visibility_on);
                isPasswordVisible = true;
            }

            // Riporto il cursore alla fine del testo
            etPassword.setSelection(etPassword.getText().length());
        });

        // Gestione click sul bottone login
        btnLogin.setOnClickListener(v -> {

            // Leggo i valori inseriti
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            // Controllo campi vuoti
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Compila tutti i campi", Toast.LENGTH_SHORT).show();
                return;
            }

            // Eseguo il login con Firebase
            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {

                        // Login riuscito
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Login effettuato", Toast.LENGTH_SHORT).show();

                            // Apro la schermata principale
                            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                            startActivity(intent);

                            // Chiudo la schermata di login
                            finish();

                        } else {

                            // Recupero l'eccezione
                            Exception exception = task.getException();

                            // Credenziali errate o utente non esistente
                            if (exception instanceof FirebaseAuthInvalidCredentialsException
                                    || exception instanceof FirebaseAuthInvalidUserException) {

                                Toast.makeText(this, "Email o password non corretti", Toast.LENGTH_LONG).show();

                            } else {
                                // Errore generico
                                Toast.makeText(this, "Accesso non riuscito", Toast.LENGTH_LONG).show();
                            }
                        }
                    });
        });
    }

    @Override
    protected void onStart() {
        super.onStart();

        // Recupero utente attualmente autenticato
        FirebaseUser currentUser = mAuth.getCurrentUser();

        // Se l'utente è già loggato, apro direttamente la home
        if (currentUser != null) {
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);

            // Chiudo questa Activity
            finish();
        }
    }
}