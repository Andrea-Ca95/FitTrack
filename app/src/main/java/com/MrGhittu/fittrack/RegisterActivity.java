package com.MrGhittu.fittrack;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.GoogleAuthProvider;

public class RegisterActivity extends AppCompatActivity {

    // Codice usato per riconoscere il risultato della registrazione con Google
    private static final int RC_GOOGLE_REGISTER = 2001;

    // Campi input
    EditText etEmail, etPassword;

    // Bottoni
    Button btnRegister, btnGoogleRegister;
    ImageButton btnTogglePasswordRegister;

    // Firebase Authentication
    FirebaseAuth mAuth;

    // Client per registrazione/accesso con Google
    GoogleSignInClient googleSignInClient;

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
        btnGoogleRegister = findViewById(R.id.btnGoogleRegister);
        btnTogglePasswordRegister = findViewById(R.id.btnTogglePasswordRegister);

        // Inizializzo Firebase Authentication
        mAuth = FirebaseAuth.getInstance();

        // Configuro Google Sign-In richiedendo email e ID token
        GoogleSignInOptions googleOptions = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        // Creo il client Google collegato alla configurazione
        googleSignInClient = GoogleSignIn.getClient(this, googleOptions);

        // Nascondo la password all'avvio
        etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
        btnTogglePasswordRegister.setImageResource(R.drawable.ic_visibility_off);

        // Gestione click sul bottone occhio
        btnTogglePasswordRegister.setOnClickListener(v -> togglePasswordVisibility());

        // Gestione registrazione classica con email e password
        btnRegister.setOnClickListener(v -> registerWithEmailAndPassword());

        // Gestione registrazione/accesso con Google
        btnGoogleRegister.setOnClickListener(v -> startGoogleRegister());
    }

    private void togglePasswordVisibility() {

        // Mostro o nascondo la password in base allo stato attuale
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
    }

    private void registerWithEmailAndPassword() {

        // Leggo i valori inseriti
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Controllo campi vuoti
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Compila tutti i campi", Toast.LENGTH_SHORT).show();
            return;
        }

        // Eseguo la registrazione con email e password tramite Firebase
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    // Registrazione riuscita
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Registrazione completata", Toast.LENGTH_SHORT).show();

                        // Controllo sessione e completezza profilo
                        UserFlowManager.routeAuthenticatedUser(RegisterActivity.this);

                    } else {

                        // Recupero l'eccezione restituita da Firebase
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
    }

    private void startGoogleRegister() {

        // Disconnetto eventuali sessioni Google precedenti per far scegliere l'account
        googleSignInClient.signOut().addOnCompleteListener(this, task -> {

            // Apro la schermata Google per scegliere l'account
            Intent signInIntent = googleSignInClient.getSignInIntent();
            startActivityForResult(signInIntent, RC_GOOGLE_REGISTER);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Controllo se il risultato arriva dalla registrazione Google
        if (requestCode == RC_GOOGLE_REGISTER) {

            // Recupero l'account Google selezionato
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);

            try {

                // Se la scelta account è riuscita, ottengo l'account Google
                GoogleSignInAccount account = task.getResult(ApiException.class);

                if (account != null) {

                    // Uso il token Google per autenticarmi su Firebase
                    firebaseAuthWithGoogle(account.getIdToken());
                }

            } catch (ApiException e) {

                // Registrazione Google annullata o non riuscita
                Toast.makeText(this, "Registrazione con Google annullata o non riuscita", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {

        // Creo le credenziali Firebase usando il token Google
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);

        // Con Google Firebase crea l'account se non esiste, oppure fa login se esiste già
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {

                    // Accesso/registrazione Google riuscita
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Registrazione con Google completata", Toast.LENGTH_SHORT).show();

                        // Uso lo stesso flusso dell'app per controllare il profilo
                        UserFlowManager.routeAuthenticatedUser(RegisterActivity.this);

                    } else {

                        // Errore durante autenticazione Firebase con Google
                        Toast.makeText(this, "Errore durante la registrazione con Google", Toast.LENGTH_LONG).show();
                    }
                });
    }

    @Override
    protected void onStart() {
        super.onStart();

        // Controllo sessione e completezza profilo
        UserFlowManager.routeAuthenticatedUser(this);
    }
}