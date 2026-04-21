package com.MrGhittu.fittrack;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.HashMap;
import java.util.Map;

public class ShoppingListFragment extends Fragment {

    // Componenti grafici suggerimenti base
    TextView tvShoppingProteins;
    TextView tvShoppingCarbs;
    TextView tvShoppingFats;
    TextView tvShoppingFruitVeg;

    // Componenti grafici lista personalizzata
    EditText etShoppingItem;
    Button btnAddShoppingItem;
    TextView tvEmptyShoppingList;
    LinearLayout layoutShoppingItems;

    // Firebase
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    // Goal utente
    String currentGoal = "";

    public ShoppingListFragment() {
        // Costruttore vuoto richiesto
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Collego il layout al fragment
        View view = inflater.inflate(R.layout.fragment_shopping_list, container, false);

        // Collego i testi suggerimenti al codice Java
        tvShoppingProteins = view.findViewById(R.id.tvShoppingProteins);
        tvShoppingCarbs = view.findViewById(R.id.tvShoppingCarbs);
        tvShoppingFats = view.findViewById(R.id.tvShoppingFats);
        tvShoppingFruitVeg = view.findViewById(R.id.tvShoppingFruitVeg);

        // Collego i componenti lista personalizzata al codice Java
        etShoppingItem = view.findViewById(R.id.etShoppingItem);
        btnAddShoppingItem = view.findViewById(R.id.btnAddShoppingItem);
        tvEmptyShoppingList = view.findViewById(R.id.tvEmptyShoppingList);
        layoutShoppingItems = view.findViewById(R.id.layoutShoppingItems);

        // Inizializzo Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Recupero utente autenticato
        FirebaseUser currentUser = mAuth.getCurrentUser();

        // Se l'utente esiste, carico dati iniziali
        if (currentUser != null) {
            loadGoalAndSetupSuggestions(currentUser);
            loadCustomShoppingItems(currentUser);
        } else {
            setDefaultSuggestions();
        }

        // Gestione click bottone aggiunta
        btnAddShoppingItem.setOnClickListener(v -> {

            // Recupero utente autenticato
            FirebaseUser user = mAuth.getCurrentUser();

            // Controllo utente nullo
            if (user == null) {
                Toast.makeText(requireContext(), "Utente non autenticato", Toast.LENGTH_SHORT).show();
                return;
            }

            // Leggo testo inserito
            String itemName = etShoppingItem.getText().toString().trim();

            // Controllo campo vuoto
            if (TextUtils.isEmpty(itemName)) {
                Toast.makeText(requireContext(), "Inserisci un elemento", Toast.LENGTH_SHORT).show();
                return;
            }

            // Salvo elemento su Firestore
            addShoppingItem(user, itemName);
        });

        return view;
    }

    // Metodo per leggere il goal utente
    private void loadGoalAndSetupSuggestions(FirebaseUser currentUser) {
        db.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    // Recupero il goal utente
                    String goal = documentSnapshot.getString("goal");

                    // Salvo il goal corrente
                    if (goal != null) {
                        currentGoal = goal;
                    }

                    // Aggiorno i suggerimenti base
                    updateSuggestions(currentGoal);
                })
                .addOnFailureListener(e -> {
                    // In caso di errore uso suggerimenti generici
                    setDefaultSuggestions();
                });
    }

    // Metodo per aggiornare i suggerimenti base in base al goal
    private void updateSuggestions(String goal) {

        // Caso definizione
        if (goal.equalsIgnoreCase("Definizione")) {
            tvShoppingProteins.setText("Proteine:\npollo, tacchino, tonno, albumi, yogurt greco, fiocchi di latte");
            tvShoppingCarbs.setText("Carboidrati:\navena, riso basmati, patate, frutta, gallette semplici");
            tvShoppingFats.setText("Grassi buoni:\nolio extravergine, mandorle, noci, avocado");
            tvShoppingFruitVeg.setText("Frutta e verdura:\nzucchine, broccoli, insalata, spinaci, frutti di bosco, mele");
            return;
        }

        // Caso massa
        if (goal.equalsIgnoreCase("Massa")) {
            tvShoppingProteins.setText("Proteine:\npollo, manzo magro, uova, salmone, yogurt greco, legumi");
            tvShoppingCarbs.setText("Carboidrati:\nriso, avena, pasta semplice, patate, pane integrale, banane");
            tvShoppingFats.setText("Grassi buoni:\nolio extravergine, burro di arachidi, frutta secca, avocado");
            tvShoppingFruitVeg.setText("Frutta e verdura:\nbanane, agrumi, zucchine, carote, pomodori, verdure miste");
            return;
        }

        // Caso mantenimento
        if (goal.equalsIgnoreCase("Mantenimento")) {
            tvShoppingProteins.setText("Proteine:\npollo, pesce, uova, yogurt greco, fiocchi di latte, legumi");
            tvShoppingCarbs.setText("Carboidrati:\nriso, avena, patate, frutta, cereali integrali");
            tvShoppingFats.setText("Grassi buoni:\nolio extravergine, frutta secca, semi, avocado");
            tvShoppingFruitVeg.setText("Frutta e verdura:\nverdure di stagione, insalata, zucchine, mele, agrumi, frutti rossi");
            return;
        }

        // Caso generico
        setDefaultSuggestions();
    }

    // Metodo per suggerimenti generici
    private void setDefaultSuggestions() {
        tvShoppingProteins.setText("Proteine:\npollo, tonno, uova, yogurt greco, fiocchi di latte");
        tvShoppingCarbs.setText("Carboidrati:\navena, riso, patate, frutta");
        tvShoppingFats.setText("Grassi buoni:\nolio extravergine, mandorle, noci, avocado");
        tvShoppingFruitVeg.setText("Frutta e verdura:\nverdure miste, insalata, mele, agrumi");
    }

    // Metodo per aggiungere un elemento personalizzato
    private void addShoppingItem(FirebaseUser currentUser, String itemName) {

        // Creo mappa dati elemento
        Map<String, Object> shoppingItem = new HashMap<>();
        shoppingItem.put("name", itemName);
        shoppingItem.put("checked", false);
        shoppingItem.put("timestamp", System.currentTimeMillis());

        // Salvo nella sotto-collezione utente
        db.collection("users")
                .document(currentUser.getUid())
                .collection("shopping_list")
                .add(shoppingItem)
                .addOnSuccessListener(documentReference -> {

                    // Pulisco il campo input
                    etShoppingItem.setText("");

                    // Aggiorno la lista
                    loadCustomShoppingItems(currentUser);

                    // Messaggio conferma
                    Toast.makeText(requireContext(), "Elemento aggiunto", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(requireContext(), "Errore aggiunta elemento", Toast.LENGTH_SHORT).show();
                });
    }

    // Metodo per leggere la lista personalizzata
    private void loadCustomShoppingItems(FirebaseUser currentUser) {
        db.collection("users")
                .document(currentUser.getUid())
                .collection("shopping_list")
                .orderBy("timestamp")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    // Pulisco il contenitore prima di ricreare la lista
                    layoutShoppingItems.removeAllViews();

                    // Se la lista è vuota, mostro il testo dedicato
                    if (queryDocumentSnapshots.isEmpty()) {
                        tvEmptyShoppingList.setVisibility(View.VISIBLE);
                        return;
                    }

                    // Nascondo il testo lista vuota
                    tvEmptyShoppingList.setVisibility(View.GONE);

                    // Creo una checkbox per ogni elemento
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {

                        // Recupero dati elemento
                        String documentId = document.getId();
                        String itemName = document.getString("name");
                        Boolean checked = document.getBoolean("checked");

                        // Controllo valori nulli
                        if (itemName == null) {
                            itemName = "Elemento";
                        }

                        if (checked == null) {
                            checked = false;
                        }

                        // Creo checkbox dinamica
                        CheckBox checkBox = new CheckBox(requireContext());
                        checkBox.setText(itemName);
                        checkBox.setChecked(checked);
                        checkBox.setTextSize(16);

                        // Gestione spunta elemento
                        String finalItemName = itemName;
                        checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                            updateShoppingItemChecked(currentUser, documentId, isChecked);
                        });

                        // Pressione prolungata per eliminare
                        checkBox.setOnLongClickListener(v -> {
                            deleteShoppingItem(currentUser, documentId, finalItemName);
                            return true;
                        });

                        // Aggiungo la checkbox al contenitore
                        layoutShoppingItems.addView(checkBox);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(requireContext(), "Errore caricamento lista", Toast.LENGTH_SHORT).show();
                });
    }

    // Metodo per aggiornare stato spuntato
    private void updateShoppingItemChecked(FirebaseUser currentUser, String documentId, boolean isChecked) {
        db.collection("users")
                .document(currentUser.getUid())
                .collection("shopping_list")
                .document(documentId)
                .update("checked", isChecked);
    }

    // Metodo per eliminare un elemento
    private void deleteShoppingItem(FirebaseUser currentUser, String documentId, String itemName) {
        db.collection("users")
                .document(currentUser.getUid())
                .collection("shopping_list")
                .document(documentId)
                .delete()
                .addOnSuccessListener(unused -> {

                    // Aggiorno la lista dopo eliminazione
                    loadCustomShoppingItems(currentUser);

                    // Messaggio conferma
                    Toast.makeText(requireContext(), "Elemento eliminato: " + itemName, Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(requireContext(), "Errore eliminazione elemento", Toast.LENGTH_SHORT).show();
                });
    }
}