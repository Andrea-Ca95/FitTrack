package com.MrGhittu.fittrack;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import androidx.core.content.ContextCompat;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    // Componenti grafici
    MaterialToolbar toolbarMain;
    BottomNavigationView bottomNavigationView;

    // Configurazione navigation
    AppBarConfiguration appBarConfiguration;

    // Controller navigation
    NavController navController;

    // Icona profilo selezionata dall'utente
    private String selectedProfileIcon = "default";

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    // Flag per evitare loop quando aggiorno la bottom navigation da codice
    boolean isUpdatingBottomNav = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Collego il layout a questa Activity
        setContentView(R.layout.activity_main);

        // Collego i componenti XML al codice Java
        toolbarMain = findViewById(R.id.toolbarMain);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        // Inizializzo Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Carico icona profilo salvata
        loadSelectedProfileIcon();

        // Imposto la toolbar come action bar
        setSupportActionBar(toolbarMain);

        // Recupero il NavHostFragment dal layout
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);

        // Controllo di sicurezza
        if (navHostFragment == null) {
            return;
        }

        // Recupero il NavController
        navController = navHostFragment.getNavController();

        // Definisco solo le schermate principali
        appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.homeFragment,
                R.id.workoutFragment,
                R.id.nutritionFragment
        ).build();

        // Collego toolbar e navigation
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);

        // Gestione manuale click bottom navigation
        bottomNavigationView.setOnItemSelectedListener(item -> {

            // Se sto aggiornando la bottom nav da codice, non rilancio la navigazione
            if (isUpdatingBottomNav) {
                return true;
            }

            // Recupero la destinazione attuale
            NavDestination currentDestination = navController.getCurrentDestination();

            // Se sono già nella schermata selezionata, non faccio nulla
            if (currentDestination != null && currentDestination.getId() == item.getItemId()) {
                return true;
            }

            // Navigo verso la schermata selezionata
            return NavigationUI.onNavDestinationSelected(item, navController);
        });

        // Ignoro il click sulla stessa voce già selezionata
        bottomNavigationView.setOnItemReselectedListener(item -> {
            // Nessuna azione
        });

        // Aggiorno UI quando cambia schermata
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {

            // Aggiorno il menu della toolbar
            invalidateOptionsMenu();

            // Ricarico icona profilo quando cambio schermata
            loadSelectedProfileIcon();

            // Aggiorno la visibilità della bottom navigation
            updateBottomNavigationVisibility(destination);

            // Aggiorno la selezione corretta della bottom navigation
            updateBottomNavigationSelection(destination);

            // Mostro la freccia bianca in tutte le schermate secondarie
            if (isTopLevelDestination(destination.getId())) {
                toolbarMain.setNavigationIcon(null);
            } else {
                toolbarMain.setNavigationIcon(R.drawable.ic_arrow_back_white);
            }
        });

        // Richiedo il permesso notifiche se il telefono usa Android 13 o superiore
        requestNotificationPermissionIfNeeded();

    }

    // Carico icona profilo selezionata da Firestore
    private void loadSelectedProfileIcon() {

        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            selectedProfileIcon = "default";
            invalidateOptionsMenu();
            return;
        }

        db.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {

                    String savedIcon = documentSnapshot.getString("selectedProfileIcon");

                    if (savedIcon != null && !savedIcon.trim().isEmpty()) {
                        selectedProfileIcon = savedIcon;
                    } else {
                        selectedProfileIcon = "default";
                    }

                    // Aggiorno la toolbar
                    invalidateOptionsMenu();
                })
                .addOnFailureListener(e -> {
                    selectedProfileIcon = "default";
                    invalidateOptionsMenu();
                });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        // Carico il menu della toolbar
        getMenuInflater().inflate(R.menu.top_app_bar_menu, menu);

        // Recupero l'item profilo
        MenuItem profileItem = menu.findItem(R.id.action_profile);

        // Rendo bianca l'icona profilo
        if (profileItem != null && profileItem.getIcon() != null) {
            profileItem.getIcon().setTint(Color.WHITE);
        }

        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {

        // Recupero l'item profilo
        MenuItem profileItem = menu.findItem(R.id.action_profile);

        // Aggiorno icona profilo in base al premio selezionato
        if (profileItem != null) {
            profileItem.setIcon(getProfileIconResource(selectedProfileIcon));
        }
        // Recupero l'item timer
        MenuItem timerItem = menu.findItem(R.id.action_timer);

        // Controllo di sicurezza
        if (profileItem != null && navController != null) {

            // Recupero la destinazione attuale
            NavDestination currentDestination = navController.getCurrentDestination();

            // Nascondo l'icona timer se sono già nel timer
            if (timerItem != null && currentDestination != null) {
                timerItem.setVisible(currentDestination.getId() != R.id.tabataTimerFragment);
            }

            // Nascondo l'icona nel profilo
            if (currentDestination != null && currentDestination.getId() == R.id.profileFragment) {
                profileItem.setVisible(false);
            } else {
                // Mostro l'icona nelle altre schermate
                profileItem.setVisible(true);
            }
        }

        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        // Gestione click sull'icona timer
        if (item.getItemId() == R.id.action_timer) {

            // Recupero la destinazione attuale
            NavDestination currentDestination = navController.getCurrentDestination();

            // Apro il timer solo se non sono già nel timer
            if (currentDestination != null && currentDestination.getId() != R.id.tabataTimerFragment) {
                navController.navigate(R.id.tabataTimerFragment);
            }

            return true;
        }

        // Gestione click sull'icona profilo
        if (item.getItemId() == R.id.action_profile) {

            // Recupero la destinazione attuale
            NavDestination currentDestination = navController.getCurrentDestination();

            // Navigo solo se non sono già nel profilo
            if (currentDestination != null && currentDestination.getId() != R.id.profileFragment) {
                navController.navigate(R.id.profileFragment);
            }

            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // Metodo per aggiornare la selezione della bottom navigation
    private void updateBottomNavigationSelection(NavDestination destination) {

        // Controllo di sicurezza
        if (destination == null) {
            return;
        }

        // Nel profilo non aggiorno la selezione della bottom navigation
        if (destination.getId() == R.id.profileFragment) {
            return;
        }

        // Aggiorno la selezione solo per le schermate principali
        if (destination.getId() == R.id.homeFragment
                || destination.getId() == R.id.workoutFragment
                || destination.getId() == R.id.nutritionFragment) {

            // Evito che il listener scateni una navigazione inutile
            isUpdatingBottomNav = true;
            bottomNavigationView.setSelectedItemId(destination.getId());
            isUpdatingBottomNav = false;
        }
    }

    // Mostro la bottom navigation solo nelle schermate principali
    private void updateBottomNavigationVisibility(NavDestination destination) {

        if (destination == null) {
            return;
        }

        if (isTopLevelDestination(destination.getId())) {
            bottomNavigationView.setVisibility(View.VISIBLE);
        } else {
            bottomNavigationView.setVisibility(View.GONE);
        }
    }

    // Metodo per capire se la schermata è principale
    private boolean isTopLevelDestination(int destinationId) {

        // Le schermate principali non mostrano la freccia
        return destinationId == R.id.homeFragment
                || destinationId == R.id.workoutFragment
                || destinationId == R.id.nutritionFragment;
    }

    @Override
    public boolean onSupportNavigateUp() {

        // Controllo di sicurezza
        if (navController == null) {
            return super.onSupportNavigateUp();
        }

        // Gestisco il tasto indietro della toolbar
        return NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }

    // Recupero drawable dell'icona profilo selezionata
    private int getProfileIconResource(String iconName) {

        if ("badge_consistency".equals(iconName)) {
            return R.drawable.ic_badge_trophy;
        }

        if ("profile_dumbbell".equals(iconName)) {
            return R.drawable.ic_profile_dumbbell;
        }

        if ("badge_friendship".equals(iconName)) {
            return R.drawable.ic_badge_friendship;
        }

        return android.R.drawable.ic_menu_myplaces;
    }

    // Richiede il permesso notifiche su Android 13 e versioni successive
    private void requestNotificationPermissionIfNeeded() {

        // Prima di Android 13 il permesso runtime per le notifiche non serve
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }

        // Se il permesso è già stato concesso, non faccio nulla
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {
            return;
        }

        // Richiedo il permesso notifiche all'utente
        requestPermissions(
                new String[]{Manifest.permission.POST_NOTIFICATIONS},
                3001
        );
    }
}