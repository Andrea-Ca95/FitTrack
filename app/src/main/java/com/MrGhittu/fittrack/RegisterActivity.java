package com.MrGhittu.fittrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;

public class RegisterActivity extends AppCompatActivity {

    // Campi input
    EditText etEmail, etPassword;
    Button btnRegister;

    // Firebase
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Collegamento componenti UI
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);

        // Inizializzazione Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Click sul bottone registrazione
        btnRegister.setOnClickListener(v -> {

            // Lettura valori inseriti
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            // Controllo campi vuoti
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Compila tutti i campi", Toast.LENGTH_SHORT).show();
                return;
            }

            // Registrazione con Firebase
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {

                        // Registrazione riuscita
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Registrazione completata", Toast.LENGTH_SHORT).show();

                            // Passaggio alla schermata completamento profilo
                            Intent intent = new Intent(RegisterActivity.this, CompleteProfileActivity.class);
                            startActivity(intent);
                            finish();

                        } else {

                            // Recupero eccezione
                            Exception exception = task.getException();

                            // Email già registrata
                            if (exception instanceof FirebaseAuthUserCollisionException) {
                                Toast.makeText(this, "Email già in uso", Toast.LENGTH_LONG).show();

                                // Password debole
                            } else if (exception instanceof FirebaseAuthWeakPasswordException) {
                                Toast.makeText(this, "Password troppo debole (min 6 caratteri)", Toast.LENGTH_LONG).show();

                                // Email non valida
                            } else if (exception instanceof FirebaseAuthInvalidCredentialsException) {
                                Toast.makeText(this, "Email non valida", Toast.LENGTH_LONG).show();

                                // Errore generico
                            } else {
                                Toast.makeText(this, "Registrazione non riuscita", Toast.LENGTH_LONG).show();
                            }
                        }
                    });
        });
    }
}