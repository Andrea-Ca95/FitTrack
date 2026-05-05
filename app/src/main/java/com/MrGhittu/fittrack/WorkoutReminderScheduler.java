package com.MrGhittu.fittrack;

import android.content.Context;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

public class WorkoutReminderScheduler {

    // Nome univoco del promemoria giornaliero
    private static final String DAILY_WORK_NAME = "daily_workout_reminder";

    // Nome univoco della notifica di test
    private static final String TEST_WORK_NAME = "test_workout_reminder";

    // Costruttore privato perché questa classe contiene solo metodi statici
    private WorkoutReminderScheduler() {
        // Classe utility
    }

    // Programma un promemoria giornaliero indicativo alle 19:00
    public static void scheduleDailyReminder(Context context) {

        // Calcolo il tempo che manca alle 19:00
        long initialDelayMillis = calculateInitialDelayToHour(19, 0);

        // Creo una richiesta periodica che si ripete ogni giorno
        PeriodicWorkRequest reminderRequest =
                new PeriodicWorkRequest.Builder(
                        WorkoutReminderWorker.class,
                        1,
                        TimeUnit.DAYS
                )
                        // Imposto il primo avvio alle 19:00 circa
                        .setInitialDelay(initialDelayMillis, TimeUnit.MILLISECONDS)
                        .build();

        // Programmo il lavoro periodico con nome univoco
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                DAILY_WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                reminderRequest
        );
    }

    // Cancella il promemoria giornaliero
    public static void cancelDailyReminder(Context context) {

        // Cancello il lavoro periodico usando il nome univoco
        WorkManager.getInstance(context).cancelUniqueWork(DAILY_WORK_NAME);
    }

    // Programma una notifica di test dopo 15 secondi
    public static void scheduleTestReminder(Context context) {

        // Creo una richiesta singola per testare subito la notifica
        OneTimeWorkRequest testRequest =
                new OneTimeWorkRequest.Builder(WorkoutReminderWorker.class)
                        .setInitialDelay(15, TimeUnit.SECONDS)
                        .build();

        // Programmo il test sostituendo eventuali test precedenti
        WorkManager.getInstance(context).enqueueUniqueWork(
                TEST_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                testRequest
        );
    }

    // Calcola il tempo mancante fino a un orario specifico
    private static long calculateInitialDelayToHour(int targetHour, int targetMinute) {

        // Orario attuale
        Calendar now = Calendar.getInstance();

        // Orario target di oggi
        Calendar target = Calendar.getInstance();
        target.set(Calendar.HOUR_OF_DAY, targetHour);
        target.set(Calendar.MINUTE, targetMinute);
        target.set(Calendar.SECOND, 0);
        target.set(Calendar.MILLISECOND, 0);

        // Se l'orario target è già passato, lo sposto a domani
        if (target.before(now)) {
            target.add(Calendar.DAY_OF_MONTH, 1);
        }

        // Restituisco il tempo mancante in millisecondi
        return target.getTimeInMillis() - now.getTimeInMillis();
    }
}