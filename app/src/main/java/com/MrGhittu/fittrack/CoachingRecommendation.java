package com.MrGhittu.fittrack;

public class CoachingRecommendation {

    // Titolo del consiglio mostrato all'utente
    private final String title;

    // Messaggio descrittivo del consiglio
    private final String message;

    // Tipo del consiglio, utile per eventuali colori o icone future
    private final String type;

    // Punteggio calcolato dall'algoritmo
    private final int score;

    public CoachingRecommendation(String title, String message, String type, int score) {
        this.title = title;
        this.message = message;
        this.type = type;
        this.score = score;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getType() {
        return type;
    }

    public int getScore() {
        return score;
    }
}