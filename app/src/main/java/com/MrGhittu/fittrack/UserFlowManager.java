package com.MrGhittu.fittrack;

import android.app.Activity;
import android.content.Intent;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class UserFlowManager {

    // Metodo per decidere dove mandare l'utente autenticato
    public static void routeAuthenticatedUser(Activity activity) {

        // Recupero utente loggato
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        // Se non c'è utente autenticato, resto nella schermata corrente
        if (currentUser == null) {
            return;
        }

        // Recupero Firestore
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Leggo il documento utente
        db.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    // Recupero campi necessari
                    String name = documentSnapshot.getString("name");
                    String goal = documentSnapshot.getString("goal");

                    // Controllo se il profilo è completo
                    if (documentSnapshot.exists()
                            && name != null && !name.trim().isEmpty()
                            && goal != null && !goal.trim().isEmpty()) {

                        // Apro la home principale
                        openActivity(activity, MainActivity.class);

                    } else {
                        // Apro la schermata completamento profilo
                        openActivity(activity, CompleteProfileActivity.class);
                    }
                })
                .addOnFailureListener(e -> {
                    // In caso di errore mando al completamento profilo
                    openActivity(activity, CompleteProfileActivity.class);
                });
    }

    // Metodo per aprire una Activity e chiudere quella corrente
    private static void openActivity(Activity activity, Class<?> destination) {
        Intent intent = new Intent(activity, destination);
        activity.startActivity(intent);
        activity.finish();
    }
}