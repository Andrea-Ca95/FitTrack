package com.MrGhittu.fittrack;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

public class MealCategoryFragment extends Fragment {

    // Testi schermata
    TextView tvMealCategoryTitle, tvMealCategoryNote, tvMealCategoryGoal, tvMealCategoryOptions;

    // Dati ricevuti
    String category = "";
    String goal = "";

    public MealCategoryFragment() {
        // Costruttore vuoto richiesto
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Collego il layout al fragment
        View view = inflater.inflate(R.layout.fragment_meal_category, container, false);

        // Collego i componenti XML al codice Java
        tvMealCategoryTitle = view.findViewById(R.id.tvMealCategoryTitle);
        tvMealCategoryNote = view.findViewById(R.id.tvMealCategoryNote);
        tvMealCategoryGoal = view.findViewById(R.id.tvMealCategoryGoal);
        tvMealCategoryOptions = view.findViewById(R.id.tvMealCategoryOptions);

        // Recupero i dati dal bundle
        readArguments();

        // Aggiorno i testi
        setupTexts();

        return view;
    }

    // Metodo per leggere gli argomenti
    private void readArguments() {
        if (getArguments() != null) {
            category = getArguments().getString("category", "");
            goal = getArguments().getString("goal", "");
        }
    }

    // Metodo per impostare i testi della schermata
    private void setupTexts() {

        // Titolo categoria
        tvMealCategoryTitle.setText(getCategoryTitle(category));

        // Nota generale
        tvMealCategoryNote.setText(getGeneralNote(category));

        // Testo obiettivo
        tvMealCategoryGoal.setText(getGoalNote(goal));

        // Elenco opzioni
        tvMealCategoryOptions.setText(getCategoryOptions(category));
    }

    // Metodo per convertire il titolo categoria
    private String getCategoryTitle(String category) {

        if ("COLAZIONI".equals(category)) {
            return "Colazioni";
        }

        if ("PRANZI".equals(category)) {
            return "Pranzi";
        }

        if ("SPUNTINI".equals(category)) {
            return "Spuntini";
        }

        if ("CENE".equals(category)) {
            return "Cene";
        }

        return "Piano alimentare";
    }

    // Metodo per nota generale categoria
    private String getGeneralNote(String category) {

        if ("COLAZIONI".equals(category)) {
            return "Idee flessibili per iniziare la giornata. Scegli una soluzione semplice e sostenibile.";
        }

        if ("PRANZI".equals(category)) {
            return "Proposte per il pasto centrale della giornata, con fonti proteiche alternate e contorni semplici.";
        }

        if ("SPUNTINI".equals(category)) {
            return "Idee leggere e rapide tra un pasto e l'altro.";
        }

        if ("CENE".equals(category)) {
            return "Soluzioni serali complete ma facili da gestire.";
        }

        return "Linee guida alimentari generali.";
    }

    // Metodo per nota obiettivo
    private String getGoalNote(String goal) {

        if (TextUtils.isEmpty(goal)) {
            return "Obiettivo non impostato: usa queste idee come riferimento generale.";
        }

        if (goal.equalsIgnoreCase("Definizione")) {
            return "Focus Definizione: scegli porzioni controllate, abbondanza di verdure e fonti proteiche magre.";
        }

        if (goal.equalsIgnoreCase("Massa")) {
            return "Focus Massa: punta su pasti completi, porzioni più abbondanti e continuità calorica.";
        }

        if (goal.equalsIgnoreCase("Mantenimento")) {
            return "Focus Mantenimento: cerca equilibrio, varietà e regolarità.";
        }

        return "Obiettivo attuale: " + goal;
    }

    // Metodo per opzioni categoria
    private String getCategoryOptions(String category) {

        if ("COLAZIONI".equals(category)) {
            return
                    "• Yogurt greco con frutta fresca\n\n" +
                            "• Yogurt greco con una piccola quota di cereali integrali\n\n" +
                            "• Ricotta con frutta o marmellata leggera\n\n" +
                            "• Uova con frutto di stagione\n\n" +
                            "• Porridge proteico con avena\n\n" +
                            "• Latte o yogurt con muesli semplice";
        }

        if ("PRANZI".equals(category)) {
            return
                    "• Pollo alla piastra con verdure\n\n" +
                            "• Roast beef o carpaccio con insalata\n\n" +
                            "• Hamburger o polpette magre con contorno vegetale\n\n" +
                            "• Tonno, salmone o pesce bianco con verdure\n\n" +
                            "• Uova con spinaci o asparagi\n\n" +
                            "• Crostacei o pesce con una piccola quota di carboidrati complessi";
        }

        if ("SPUNTINI".equals(category)) {
            return
                    "• Yogurt greco o magro\n\n" +
                            "• Frutta fresca con una fonte proteica leggera\n\n" +
                            "• Frutta secca in porzione moderata\n\n" +
                            "• Uova sode e frutto\n\n" +
                            "• Bresaola, tacchino o prosciutto magro con frutto\n\n" +
                            "• Fiocchi di latte o ricotta leggera";
        }

        if ("CENE".equals(category)) {
            return
                    "• Petto di pollo con verdure grigliate\n\n" +
                            "• Tagliata o vitello con insalata\n\n" +
                            "• Platessa, nasello o calamari con contorno\n\n" +
                            "• Salmone o pesce spada con verdure\n\n" +
                            "• Frittata di albumi con verdure\n\n" +
                            "• Insalatona completa con fonte proteica";
        }

        return "Nessuna opzione disponibile.";
    }
}