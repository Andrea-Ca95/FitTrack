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
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;

public class RegisterActivity extends AppCompatActivity {

    // Campi input
    EditText etEmail, etPassword;

    // Bottoni
    Button btnRegister;
    ImageButton btnTogglePasswordRegister;

    // Firebase Authentication
    FirebaseAuth mAuth;

    // Stato visibilità password
    boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Collego i componenti XML al codice Java
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);
        btnTogglePasswordRegister = findViewById(R.id.btnTogglePasswordRegister);

        // Inizializzo Firebase Authentication
        mAuth = FirebaseAuth.getInstance();

        // Nascondo la password all'avvio
        etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
        btnTogglePasswordRegister.setImageResource(R.drawable.ic_visibility_off);

        // Gestione click sul bottone occhio
        btnTogglePasswordRegister.setOnClickListener(v -> {

            // Mostro o nascondo la password
            if (isPasswordVisible) {
                etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                btnTogglePasswordRegister.setImageResource(R.drawable.ic_visibility_off);
                isPasswordVisible = false;
            } else {
                etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                btnTogglePasswordRegister.setImageResource(R.drawable.ic_visibility_on);
                isPasswordVisible = true;
            }

            // Riporto il cursore alla fine del testo
            etPassword.setSelection(etPassword.getText().length());
        });

        // Gestione click sul bottone registrazione
        btnRegister.setOnClickListener(v -> {

            // Leggo i valori inseriti
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            // Controllo campi vuoti
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Compila tutti i campi", Toast.LENGTH_SHORT).show();
                return;
            }

            // Eseguo la registrazione con Firebase
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {

                        // Registrazione riuscita
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Registrazione completata", Toast.LENGTH_SHORT).show();

                            // Apro la schermata completamento profilo
                            Intent intent = new Intent(RegisterActivity.this, CompleteProfileActivity.class);
                            startActivity(intent);

                            // Chiudo la schermata di registrazione
                            finish();

                        } else {

                            // Recupero l'eccezione
                            Exception exception = task.getException();

                            // Email già registrata
                            if (exception instanceof FirebaseAuthUserCollisionException) {
                                Toast.makeText(this, "Email già in uso", Toast.LENGTH_LONG).show();

                                // Password troppo debole
                            } else if (exception instanceof FirebaseAuthWeakPasswordException) {
                                Toast.makeText(this, "Password troppo debole (min 6 caratteri)", Toast.LENGTH_LONG).show();

                                // Email non valida
                            } else if (exception instanceof FirebaseAuthInvalidCredentialsException) {
                                Toast.makeText(this, "Email non valida", Toast.LENGTH_LONG).show();

                            } else {
                                // Errore generico
                                Toast.makeText(this, "Registrazione non riuscita", Toast.LENGTH_LONG).show();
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
            Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
            startActivity(intent);

            // Chiudo questa Activity
            finish();
        }
    }
}