package com.MrGhittu.fittrack;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import android.util.Log;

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
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.GoogleAuthProvider;

public class LoginActivity extends AppCompatActivity {

    // Codice usato per riconoscere il risultato del login Google
    private static final int RC_GOOGLE_SIGN_IN = 1001;

    // Campi input
    EditText etEmail, etPassword;

    // Bottoni
    Button btnLogin, btnGoogleLogin;
    ImageButton btnTogglePasswordLogin;

    // Firebase Authentication
    FirebaseAuth mAuth;

    // Client per il login con Google
    GoogleSignInClient googleSignInClient;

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
        btnGoogleLogin = findViewById(R.id.btnGoogleLogin);
        btnTogglePasswordLogin = findViewById(R.id.btnTogglePasswordLogin);

        // Inizializzo Firebase Authentication
        mAuth = FirebaseAuth.getInstance();

        // Configuro Google Sign-In richiedendo email e ID token
        GoogleSignInOptions googleOptions = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        // Creo il client Google collegato alla configurazione appena definita
        googleSignInClient = GoogleSignIn.getClient(this, googleOptions);

        // Nascondo la password all'avvio
        etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
        btnTogglePasswordLogin.setImageResource(R.drawable.ic_visibility_off);

        // Gestione click sul bottone occhio
        btnTogglePasswordLogin.setOnClickListener(v -> togglePasswordVisibility());

        // Gestione click sul bottone login classico
        btnLogin.setOnClickListener(v -> loginWithEmailAndPassword());

        // Gestione click sul bottone login Google
        btnGoogleLogin.setOnClickListener(v -> startGoogleLogin());
    }

    private void togglePasswordVisibility() {

        // Mostro o nascondo la password in base allo stato attuale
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
    }

    private void loginWithEmailAndPassword() {

        // Leggo i valori inseriti
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Controllo campi vuoti
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Compila tutti i campi", Toast.LENGTH_SHORT).show();
            return;
        }

        // Eseguo il login con email e password tramite Firebase
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    // Login riuscito
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Login effettuato", Toast.LENGTH_SHORT).show();

                        // Controllo sessione e completezza profilo
                        UserFlowManager.routeAuthenticatedUser(LoginActivity.this);

                    } else {

                        // Recupero l'eccezione restituita da Firebase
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
    }

    private void startGoogleLogin() {

        // Disconnetto eventuali sessioni Google precedenti per mostrare la scelta account
        googleSignInClient.signOut().addOnCompleteListener(this, task -> {

            // Apro la schermata Google per scegliere l'account
            Intent signInIntent = googleSignInClient.getSignInIntent();
            startActivityForResult(signInIntent, RC_GOOGLE_SIGN_IN);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Controllo se il risultato arriva dal login Google
        if (requestCode == RC_GOOGLE_SIGN_IN) {

            // Recupero l'account Google selezionato dall'utente
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);

            try {

                // Se il login Google è riuscito, ottengo l'account
                GoogleSignInAccount account = task.getResult(ApiException.class);

                if (account != null) {
                    // Uso l'ID token Google per autenticarmi su Firebase
                    firebaseAuthWithGoogle(account.getIdToken());
                }

            } catch (ApiException e) {

                // Stampo il codice errore nel Logcat per capire il problema reale
                Log.e("GoogleLogin", "Errore Google Sign-In. Status code: " + e.getStatusCode(), e);

                // Mostro anche il codice a schermo per il test veloce
                Toast.makeText(
                        this,
                        "Accesso Google non riuscito. Codice: " + e.getStatusCode(),
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {

        // Creo le credenziali Firebase usando il token Google
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);

        // Eseguo il login Firebase con le credenziali Google
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {

                    // Login Google riuscito
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Accesso con Google effettuato", Toast.LENGTH_SHORT).show();

                        // Uso lo stesso flusso già presente nell'app
                        UserFlowManager.routeAuthenticatedUser(LoginActivity.this);

                    } else {

                        // Errore durante autenticazione Firebase
                        Toast.makeText(this, "Errore durante l'accesso con Google", Toast.LENGTH_LONG).show();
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