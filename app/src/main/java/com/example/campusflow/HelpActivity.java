package com.example.campusflow;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import com.example.campusflow.utils.LanguageHelper;
import com.example.campusflow.utils.SessionManager;
import com.example.campusflow.utils.ThemeHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * COMPOSANT : HelpActivity (Aide, Assistant IA, Sélecteur de Thème & Multilingue)
 * RÔLE :
 * 1. Présente la foire aux questions (FAQ) et le support de la scolarité de l'ISGS Sousse.
 * 2. Permet d'ouvrir le Chatbot d'Assistance IA (CampusBot).
 * 3. Sélecteur dynamique de thème graphique (Indigo, Émeraude, Sunset, Dark Mode).
 * 4. Sélecteur multilingue (Français, Arabe 🇹🇳, Anglais) avec rafraîchissement instantané.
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

        // Bouton pour ouvrir CampusBot (Assistant IA)
        View btnBot = findViewById(R.id.btnOpenCampusBot);
        if (btnBot != null) {
            btnBot.setOnClickListener(v -> startActivity(new Intent(HelpActivity.this, CampusBotActivity.class)));
        }

        // Sélecteur dynamique de thème visuel
        View btnTheme = findViewById(R.id.btnThemeSelector);
        if (btnTheme != null) {
            btnTheme.setOnClickListener(v -> showThemeSelector());
        }

        // Sélecteur multilingue (Français, Arabe, Anglais)
        View btnLang = findViewById(R.id.btnLanguageSelector);
        if (btnLang != null) {
            btnLang.setOnClickListener(v -> showLanguageSelector());
        }
    }

    /**
     * Ouvre une boîte de dialogue permettant à l'utilisateur de personnaliser et appliquer le thème visuel.
     */
    private void showThemeSelector() {
        Context ctx = HelpActivity.this;
        SessionManager session = new SessionManager(ctx);
        String[] themes = {
                "💜 Indigo Aura (Saphir Électrique)",
                "🌊 Ocean Teal (Émeraude ISGS)",
                "🌇 Sunset Coral (Coucher de Soleil)",
                "🌙 Mode Sombre (Dark Mode)"
        };

        new MaterialAlertDialogBuilder(ctx)
                .setTitle("🎨 Personnaliser le Thème Visuel")
                .setItems(themes, (dialog, which) -> {
                    if (which == 3) {
                        session.setAppTheme("dark");
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                        Toast.makeText(ctx, "Mode sombre activé", Toast.LENGTH_SHORT).show();
                    } else {
                        String themeKey = which == 0 ? "indigo" : which == 1 ? "teal" : "coral";
                        session.setAppTheme(themeKey);
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                        Toast.makeText(ctx, "Thème visuel appliqué !", Toast.LENGTH_SHORT).show();
                        ThemeHelper.applyTheme(HelpActivity.this, themeKey);
                    }
                })
                .setNegativeButton("Fermer", null)
                .show();
    }

    /**
     * Ouvre une boîte de dialogue permettant de basculer la langue (Français, Arabe 🇹🇳, Anglais).
     */
    private void showLanguageSelector() {
        Context ctx = HelpActivity.this;
        String[] languages = {
                "🇫🇷 Français (Default)",
                "🇹🇳 Arabe (العربية - ISGS Sousse)",
                "🇬🇧 English"
        };

        new MaterialAlertDialogBuilder(ctx)
                .setTitle("🌐 Choisir la Langue de l'Application")
                .setItems(languages, (dialog, which) -> {
                    String langCode = which == 1 ? "ar" : which == 2 ? "en" : "fr";
                    LanguageHelper.changeLanguage(HelpActivity.this, langCode);
                    Toast.makeText(ctx, "Langue modifiée avec succès !", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Fermer", null)
                .show();
    }
}
