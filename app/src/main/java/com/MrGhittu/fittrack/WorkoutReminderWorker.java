package com.MrGhittu.fittrack;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

public class WorkoutReminderWorker extends Worker {

    // ID del canale notifiche usato da Android 8 in poi
    private static final String CHANNEL_ID = "workout_reminder_channel";

    // ID fisso della notifica
    private static final int NOTIFICATION_ID = 2001;

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    // Costruttore richiesto da WorkManager
    public WorkoutReminderWorker(@NonNull Context context,
                                 @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {

        // Inizializzo Firebase dentro il Worker
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Recupero l'utente autenticato
        FirebaseUser currentUser = mAuth.getCurrentUser();

        // Se non c'è un utente loggato, non mostro notifiche
        if (currentUser == null) {
            return Result.success();
        }

        try {
            // Controllo se l'utente è indietro con l'obiettivo settimanale
            checkWeeklyGoalAndNotifyIfNeeded(currentUser);

            // Comunico a WorkManager che il task è terminato correttamente
            return Result.success();

        } catch (Exception e) {

            // In caso di errore temporaneo, chiedo a WorkManager di riprovare
            return Result.retry();
        }
    }

    // Controlla obiettivo settimanale e mostra la notifica solo se serve
    private void checkWeeklyGoalAndNotifyIfNeeded(FirebaseUser currentUser) throws Exception {

        // Leggo il documento utente
        Long weeklyWorkoutGoal = Tasks.await(
                db.collection("users")
                        .document(currentUser.getUid())
                        .get()
        ).getLong("weeklyWorkoutGoal");

        // Obiettivo predefinito se il profilo non è completo
        int weeklyGoal = 3;

        // Uso il valore salvato se valido
        if (weeklyWorkoutGoal != null && weeklyWorkoutGoal > 0) {
            weeklyGoal = weeklyWorkoutGoal.intValue();
        }

        // Calcolo inizio e fine settimana corrente
        long weekStart = getCurrentWeekStartMillis();
        long weekEnd = getCurrentWeekEndMillis();

        // Leggo gli allenamenti completati nella settimana corrente
        QuerySnapshot completedWorkoutsSnapshot = Tasks.await(
                db.collection("users")
                        .document(currentUser.getUid())
                        .collection("completed_workouts")
                        .whereGreaterThanOrEqualTo("completedAt", weekStart)
                        .whereLessThanOrEqualTo("completedAt", weekEnd)
                        .get()
        );

        // Numero di allenamenti completati questa settimana
        int completedThisWeek = completedWorkoutsSnapshot.size();

        // Calcolo quanti allenamenti mancano
        int missingWorkouts = weeklyGoal - completedThisWeek;

        // Se l'obiettivo è stato raggiunto, non mostro nessuna notifica
        if (missingWorkouts <= 0) {
            return;
        }

        // Creo titolo e testo personalizzati
        String title;
        String message;

        if (missingWorkouts == 1) {
            title = "Ti manca 1 allenamento";
            message = "Hai completato " + completedThisWeek + " allenamenti su " + weeklyGoal
                    + ". Completa l'ultimo per raggiungere l'obiettivo settimanale.";
        } else {
            title = "Ti mancano " + missingWorkouts + " allenamenti";
            message = "Hai completato " + completedThisWeek + " allenamenti su " + weeklyGoal
                    + ". Continua per raggiungere il tuo obiettivo settimanale.";
        }

        // Mostro la notifica solo se l'utente è indietro
        showWorkoutReminderNotification(title, message);
    }

    // Crea e mostra la notifica di promemoria allenamento
    private void showWorkoutReminderNotification(String title, String message) {

        // Recupero il contesto dell'app
        Context context = getApplicationContext();

        // Recupero il servizio di sistema per gestire le notifiche
        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Controllo di sicurezza se il NotificationManager non fosse disponibile
        if (notificationManager == null) {
            return;
        }

        // Creo il canale notifiche richiesto da Android 8+
        createNotificationChannel(notificationManager);

        // Intent aperto quando l'utente tocca la notifica
        Intent intent = new Intent(context, MainActivity.class);

        // Apro l'app come nuova task pulita
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        // PendingIntent associato alla notifica
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Oggetto notifica finale
        Notification notification;

        // Da Android 8 in poi serve specificare il canale
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notification = new Notification.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_stopwatch_white)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .build();
        } else {
            notification = new Notification.Builder(context)
                    .setSmallIcon(R.drawable.ic_stopwatch_white)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .build();
        }

        // Mostro la notifica
        notificationManager.notify(NOTIFICATION_ID, notification);
    }

    // Crea il canale notifiche per Android 8 e versioni successive
    private void createNotificationChannel(NotificationManager notificationManager) {

        // I canali notifiche non esistono prima di Android 8
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }

        // Creo il canale notifiche
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Promemoria obiettivo settimanale",
                NotificationManager.IMPORTANCE_DEFAULT
        );

        // Descrizione visibile nelle impostazioni notifiche del telefono
        channel.setDescription("Notifiche intelligenti basate sull'obiettivo settimanale");

        // Registro il canale nel sistema
        notificationManager.createNotificationChannel(channel);
    }

    // Calcolo l'inizio della settimana corrente
    private long getCurrentWeekStartMillis() {

        // Uso il calendario locale del dispositivo
        Calendar calendar = Calendar.getInstance();

        // Imposto lunedì come inizio settimana
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);

        // Imposto l'orario a mezzanotte
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        // Restituisco timestamp in millisecondi
        return calendar.getTimeInMillis();
    }

    // Calcolo la fine della settimana corrente
    private long getCurrentWeekEndMillis() {

        // Uso il calendario locale del dispositivo
        Calendar calendar = Calendar.getInstance();

        // Imposto domenica come fine settimana
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);

        // Imposto l'orario alla fine della giornata
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);

        // Se domenica risultasse prima di lunedì per impostazioni locali strane, aggiungo 7 giorni
        if (calendar.getTimeInMillis() < getCurrentWeekStartMillis()) {
            calendar.add(Calendar.DAY_OF_MONTH, 7);
        }

        // Restituisco timestamp in millisecondi
        return calendar.getTimeInMillis();
    }
}