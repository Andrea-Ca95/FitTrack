package com.MrGhittu.fittrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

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

        // Collego i campi grafici
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);

        // Inizializzo Firebase
        mAuth = FirebaseAuth.getInstance();

        // Click bottone registrazione
        btnRegister.setOnClickListener(v -> {

            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            // Controllo campi vuoti
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Compila tutti i campi", Toast.LENGTH_SHORT).show();
                return;
            }

            // Creo utente Firebase
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {

                        if (task.isSuccessful()) {
                            // Registrazione ok
                            Toast.makeText(this, "Registrazione completata", Toast.LENGTH_SHORT).show();

                            // Vado alla schermata profilo
                            Intent intent = new Intent(RegisterActivity.this, CompleteProfileActivity.class);
                            startActivity(intent);
                            finish();

                        } else {

                            // Gestione errore personalizzata
                            Exception exception = task.getException();

                            if (exception != null) {

                                String message = exception.getMessage();

                                if (message.contains("already in use")) {
                                    message = "Email già in uso";
                                } else if (message.contains("badly formatted")) {
                                    message = "Email non valida";
                                } else if (message.contains("password")) {
                                    message = "Password troppo debole (min 6 caratteri)";
                                }

                                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                            }
                        }
                    });
        });
    }
}