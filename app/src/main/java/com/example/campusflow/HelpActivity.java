package com.example.campusflow;

import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

/**
 * ====================================================================================
 * COMPOSANT : HelpActivity (Aide & FAQ CampusFlow)
 * RÔLE :
 * Présente la foire aux questions (FAQ), le guide de fonctionnement des tickets virtuels
 * et les contacts du support de la scolarité de l'ISGS Sousse.
 * ====================================================================================
 */
public class HelpActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Animation d'apparition en fondu à l'ouverture de l'écran
        View container = findViewById(R.id.containerHelp);
        if (container != null) {
            container.setAlpha(0f);
            container.setTranslationY(40f);
            container.animate().alpha(1f).translationY(0f).setDuration(500).start();
        }
    }
}
