package com.MrGhittu.fittrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import android.text.TextUtils;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;

import java.util.Locale;
import java.util.HashMap;
import java.util.Map;

public class CompleteProfileActivity extends AppCompatActivity {

    // Componenti UI
    EditText etName;
    RadioGroup radioGroupGoal;
    Button btnSaveProfile;

    // Codice invito opzionale
    private EditText etInviteCode;

    // Firebase
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complete_profile);

        // Collegamento componenti UI
        etName = findViewById(R.id.etName);
        radioGroupGoal = findViewById(R.id.radioGroupGoal);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);

        // Collego campo codice invito
        etInviteCode = findViewById(R.id.etInviteCode);

        // Inizializzazione Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Click sul bottone salva
        btnSaveProfile.setOnClickListener(v -> {

            // Lettura nome e Codice Invito
            String name = etName.getText().toString().trim();
            String inviteCode = etInviteCode.getText().toString().trim();

            // Recupero id del RadioButton selezionato
            int selectedGoalId = radioGroupGoal.getCheckedRadioButtonId();

            // Controllo nome vuoto
            if (name.isEmpty()) {
                Toast.makeText(this, "Inserisci il nome", Toast.LENGTH_SHORT).show();
                return;
            }

            // Controllo obiettivo non selezionato
            if (selectedGoalId == -1) {
                Toast.makeText(this, "Seleziona un obiettivo", Toast.LENGTH_SHORT).show();
                return;
            }

            // Recupero utente autenticato
            FirebaseUser currentUser = mAuth.getCurrentUser();

            // Controllo utente nullo
            if (currentUser == null) {
                Toast.makeText(this, "Utente non autenticato", Toast.LENGTH_SHORT).show();
                return;
            }

            // Recupero testo del RadioButton selezionato
            RadioButton selectedGoal = findViewById(selectedGoalId);
            String goal = selectedGoal.getText().toString();

            // Creo mappa dati profilo
            Map<String, Object> userProfile = new HashMap<>();
            userProfile.put("uid", currentUser.getUid());
            userProfile.put("email", currentUser.getEmail());
            userProfile.put("name", name);
            userProfile.put("goal", goal);

            // Salvataggio su Firestore
            db.collection("users")
                    .document(currentUser.getUid())
                    .set(userProfile, SetOptions.merge())
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Profilo salvato", Toast.LENGTH_SHORT).show();

                        // Dopo il salvataggio controllo il codice invito
                        processInviteCodeIfNeeded(currentUser, inviteCode);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Errore salvataggio: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }
    // Gestisco codice invito se inserito
    private void processInviteCodeIfNeeded(FirebaseUser currentUser, String rawInviteCode) {

        // Codice opzionale
        if (TextUtils.isEmpty(rawInviteCode)) {
            goToMainActivity();
            return;
        }

        String inviteCode = rawInviteCode.trim().toUpperCase(Locale.ROOT);

        DocumentReference inviteCodeReference = db.collection("invite_codes")
                .document(inviteCode);

        inviteCodeReference.get()
                .addOnSuccessListener(inviteDocument -> {

                    // Codice inesistente
                    if (!inviteDocument.exists()) {
                        Toast.makeText(this, "Codice invito non valido. Profilo salvato comunque.", Toast.LENGTH_LONG).show();
                        goToMainActivity();
                        return;
                    }

                    String ownerUid = inviteDocument.getString("ownerUid");

                    // Codice incompleto
                    if (ownerUid == null || ownerUid.trim().isEmpty()) {
                        Toast.makeText(this, "Codice invito non valido. Profilo salvato comunque.", Toast.LENGTH_LONG).show();
                        goToMainActivity();
                        return;
                    }

                    // Evito auto-invito
                    if (ownerUid.equals(currentUser.getUid())) {
                        Toast.makeText(this, "Non puoi usare il tuo stesso codice invito.", Toast.LENGTH_LONG).show();
                        goToMainActivity();
                        return;
                    }

                    // Controllo se l'utente ha già usato un codice invito
                    db.collection("users")
                            .document(currentUser.getUid())
                            .get()
                            .addOnSuccessListener(userDocument -> {

                                String alreadyInvitedBy = userDocument.getString("invitedBy");

                                if (alreadyInvitedBy != null && !alreadyInvitedBy.trim().isEmpty()) {
                                    Toast.makeText(this, "Hai già usato un codice invito.", Toast.LENGTH_LONG).show();
                                    goToMainActivity();
                                    return;
                                }

                                saveInviteUsage(currentUser, inviteCode, ownerUid);
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Profilo salvato, ma invito non registrato.", Toast.LENGTH_LONG).show();
                                goToMainActivity();
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Profilo salvato, ma invito non verificato.", Toast.LENGTH_LONG).show();
                    goToMainActivity();
                });
    }

    // Salvo uso del codice invito e premio all'invitante
    private void saveInviteUsage(FirebaseUser invitedUser, String inviteCode, String inviterUid) {

        DocumentReference invitedUserReference = db.collection("users")
                .document(invitedUser.getUid());

        DocumentReference inviteCodeReference = db.collection("invite_codes")
                .document(inviteCode);

        DocumentReference inviteRecordReference = db.collection("users")
                .document(inviterUid)
                .collection("invites")
                .document(invitedUser.getUid());

        DocumentReference badgeReference = db.collection("users")
                .document(inviterUid)
                .collection("badges")
                .document("friend_invite");

        badgeReference.get()
                .addOnSuccessListener(badgeDocument -> {

                    WriteBatch batch = db.batch();

                    long now = System.currentTimeMillis();

                    // Aggiorno utente invitato
                    Map<String, Object> invitedUserUpdates = new HashMap<>();
                    invitedUserUpdates.put("invitedBy", inviterUid);
                    invitedUserUpdates.put("usedInviteCode", inviteCode);
                    invitedUserUpdates.put("invitedAt", now);

                    batch.set(invitedUserReference, invitedUserUpdates, SetOptions.merge());

                    // Registro invito nell'utente invitante
                    Map<String, Object> inviteRecord = new HashMap<>();
                    inviteRecord.put("invitedUid", invitedUser.getUid());
                    inviteRecord.put("inviteCode", inviteCode);
                    inviteRecord.put("createdAt", now);

                    if (invitedUser.getEmail() != null) {
                        inviteRecord.put("invitedEmail", invitedUser.getEmail());
                    }

                    batch.set(inviteRecordReference, inviteRecord, SetOptions.merge());

                    // Incremento utilizzi del codice
                    batch.update(inviteCodeReference, "usedCount", FieldValue.increment(1));

                    // Premio Amico invitato
                    if (!badgeDocument.exists()) {
                        Map<String, Object> badgeData = new HashMap<>();
                        badgeData.put("title", "Amico invitato");
                        badgeData.put("description", "Hai invitato un amico a usare FitTrack.");
                        badgeData.put("type", "invite_friend");
                        badgeData.put("iconName", "badge_friendship");
                        badgeData.put("canBeProfileIcon", true);
                        badgeData.put("earnedAt", now);

                        batch.set(badgeReference, badgeData);
                    }

                    batch.commit()
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this, "Codice invito registrato correttamente", Toast.LENGTH_SHORT).show();
                                goToMainActivity();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Profilo salvato, ma errore registrazione invito", Toast.LENGTH_LONG).show();
                                goToMainActivity();
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Profilo salvato, ma premio invito non verificato", Toast.LENGTH_LONG).show();
                    goToMainActivity();
                });
    }

    // Apro schermata principale
    private void goToMainActivity() {
        Intent intent = new Intent(CompleteProfileActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}