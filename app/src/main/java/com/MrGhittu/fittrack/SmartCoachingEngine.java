package com.MrGhittu.fittrack;

// Classe che contiene la logica dell'algoritmo adattivo di coaching
public class SmartCoachingEngine {

    // Costruttore privato perché la classe contiene solo metodi statici
    private SmartCoachingEngine() {
    }

    // Genera un consiglio personalizzato in base ai dati dell'utente
    public static CoachingRecommendation generateRecommendation(
            int weeklyGoal,
            int workoutsThisWeek,
            int manualActivitiesThisWeek,
            int daysSinceLastTraining,
            int consecutiveTrainingDays,
            int daysLeftInWeek
    ) {

        // Se l'obiettivo settimanale non è valido, uso un valore standard
        if (weeklyGoal <= 0) {
            weeklyGoal = 3;
        }

        // Sommo allenamenti completati e attività manuali della settimana
        int totalActivitiesThisWeek = Math.max(0, workoutsThisWeek)
                + Math.max(0, manualActivitiesThisWeek);

        // Calcolo quante attività mancano per raggiungere l'obiettivo settimanale
        int missingWorkouts = Math.max(0, weeklyGoal - totalActivitiesThisWeek);

        // Se non esiste uno storico, considero l'utente fermo da diversi giorni
        if (daysSinceLastTraining < 0) {
            daysSinceLastTraining = 7;
        }

        // Limito i giorni rimanenti nella settimana per evitare valori anomali
        daysLeftInWeek = Math.max(0, Math.min(daysLeftInWeek, 6));

        // Punteggio legato al bisogno di allenarsi
        int needScore = missingWorkouts * 3;

        // Se mancano più attività dei giorni disponibili, aumento la priorità
        if (missingWorkouts > daysLeftInWeek && missingWorkouts > 0) {
            needScore += 3;
        }

        // Punteggio legato ai giorni di inattività
        int inactivityScore = Math.min(daysSinceLastTraining, 5);

        // Punteggio di fatica: più giorni consecutivi riducono la spinta ad allenarsi
        int fatigueScore = consecutiveTrainingDays * 2;

        // Punteggio grezzo usato per decidere il tipo di consiglio
        int rawScore = needScore + inactivityScore - fatigueScore;

        // Punteggio finale normalizzato da 0 a 10 per renderlo leggibile all'utente
        int finalScore = normalizeScore(rawScore);

        // Caso 1: l'utente si è allenato per troppi giorni consecutivi
        if (consecutiveTrainingDays >= 3) {
            return new CoachingRecommendation(
                    "Recupero attivo consigliato",
                    "Ti sei allenato per più giorni consecutivi. Oggi è meglio puntare su mobilità, camminata leggera o recupero.",
                    "recovery",
                    finalScore
            );
        }

        // Caso 2: l'obiettivo settimanale è già stato raggiunto
        if (totalActivitiesThisWeek >= weeklyGoal && daysSinceLastTraining <= 1) {
            return new CoachingRecommendation(
                    "Obiettivo raggiunto",
                    "Hai già raggiunto il tuo obiettivo settimanale. Oggi puoi fare recupero attivo o mantenere una sessione leggera.",
                    "goal_reached",
                    finalScore
            );
        }

        // Caso 3: l'utente è fermo da diversi giorni
        if (daysSinceLastTraining >= 5) {
            return new CoachingRecommendation(
                    "Allenamento leggero di ripresa",
                    "Sei fermo da diversi giorni. Meglio ripartire con una sessione breve e controllata, senza aumentare troppo l'intensità.",
                    "restart",
                    finalScore
            );
        }

        // Caso 4: l'utente è molto indietro rispetto all'obiettivo
        if (rawScore >= 8) {
            return new CoachingRecommendation(
                    "Allenamento completo consigliato",
                    "Sei molto indietro rispetto al tuo obiettivo settimanale. Oggi conviene fare un allenamento completo.",
                    "complete_workout",
                    finalScore
            );
        }

        // Caso 5: l'utente è abbastanza indietro rispetto all'obiettivo
        if (rawScore >= 6) {
            return new CoachingRecommendation(
                    "Allenamento consigliato",
                    "Sei un po' indietro rispetto al tuo obiettivo. Una sessione oggi ti aiuterebbe a rimetterti in linea.",
                    "recommended_workout",
                    finalScore
            );
        }

        // Caso 6: l'utente è leggermente indietro rispetto all'obiettivo
        if (rawScore >= 3) {
            return new CoachingRecommendation(
                    "Allenamento leggero o standard",
                    "La tua settimana è abbastanza equilibrata. Puoi fare una sessione leggera o standard in base a come ti senti.",
                    "standard_workout",
                    finalScore
            );
        }

        // Caso 7: situazione equilibrata
        return new CoachingRecommendation(
                "Mantieni la costanza",
                "Il tuo andamento settimanale è equilibrato. Puoi scegliere un allenamento leggero oppure recuperare se ti senti affaticato.",
                "balanced",
                finalScore
        );
    }

    // Normalizza il punteggio per mostrarlo sempre nel range 0-10
    private static int normalizeScore(int rawScore) {

        // Evito punteggi negativi
        if (rawScore < 0) {
            return 0;
        }

        // Evito punteggi sopra 10
        if (rawScore > 10) {
            return 10;
        }

        // Se il punteggio è già valido, lo restituisco così com'è
        return rawScore;
    }
}