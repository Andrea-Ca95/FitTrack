package com.MrGhittu.fittrack;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Collega il layout XML alla Activity
        setContentView(R.layout.activity_login);

        // Qui dopo aggiungeremo:
        // - EditText email
        // - EditText password
        // - bottone login
        // - Firebase Auth
    }
}