package com.MrGhittu.fittrack;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    // Componenti grafici
    MaterialToolbar toolbarMain;
    BottomNavigationView bottomNavigationView;

    // Configurazione toolbar con navigation
    AppBarConfiguration appBarConfiguration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Collego il layout a questa Activity
        setContentView(R.layout.activity_main);

        // Collego i componenti XML al codice Java
        toolbarMain = findViewById(R.id.toolbarMain);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        // Imposto la toolbar come action bar
        setSupportActionBar(toolbarMain);

        // Recupero il NavHostFragment dal layout
        NavHostFragment navHostFragment =
                (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);

        // Controllo di sicurezza
        if (navHostFragment == null) {
            return;
        }

        // Recupero il NavController dal NavHostFragment
        NavController navController = navHostFragment.getNavController();

        // Definisco le destinazioni principali
        appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.homeFragment,
                R.id.workoutFragment,
                R.id.nutritionFragment,
                R.id.profileFragment
        ).build();

        // Collego toolbar e navigation
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);

        // Collego bottom navigation e navigation
        NavigationUI.setupWithNavController(bottomNavigationView, navController);
    }

    @Override
    public boolean onSupportNavigateUp() {

        // Recupero il NavHostFragment dal layout
        NavHostFragment navHostFragment =
                (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);

        // Controllo di sicurezza
        if (navHostFragment == null) {
            return super.onSupportNavigateUp();
        }

        // Recupero il NavController
        NavController navController = navHostFragment.getNavController();

        // Gestisco il tasto indietro della toolbar
        return NavigationUI.navigateUp(navController, appBarConfiguration)
                || super.onSupportNavigateUp();
    }
}