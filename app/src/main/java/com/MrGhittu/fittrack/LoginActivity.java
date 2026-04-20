package com.MrGhittu.fittrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;

public class LoginActivity extends AppCompatActivity {

    // Campi input
    EditText etEmail, etPassword;
    Button btnLogin;

    // Firebase
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Collegamento componenti UI
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        // Inizializzazione Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Click sul bottone login
        btnLogin.setOnClickListener(v -> {

            // Lettura valori inseriti
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            // Controllo campi vuoti
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Compila tutti i campi", Toast.LENGTH_SHORT).show();
                return;
            }

            // Login con Firebase
            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {

                        // Login riuscito
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Login effettuato", Toast.LENGTH_SHORT).show();

                            // Passaggio temporaneo alla schermata profilo
                            Intent intent = new Intent(LoginActivity.this, CompleteProfileActivity.class);
                            startActivity(intent);
                            finish();

                        } else {

                            // Recupero eccezione
                            Exception exception = task.getException();

                            // Email scritta male
                            if (exception instanceof FirebaseAuthInvalidCredentialsException) {
                                Toast.makeText(this, "Email o password non corretti", Toast.LENGTH_LONG).show();

                                // Utente non esistente
                            } else if (exception instanceof FirebaseAuthInvalidUserException) {
                                Toast.makeText(this, "Email o password non corretti", Toast.LENGTH_LONG).show();

                                // Errore generico
                            } else {
                                Toast.makeText(this, "Accesso non riuscito", Toast.LENGTH_LONG).show();
                            }
                        }
                    });
        });
    }
}