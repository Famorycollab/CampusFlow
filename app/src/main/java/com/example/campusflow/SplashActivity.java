package com.example.campusflow;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import com.example.campusflow.database.DataSeeder;
import com.example.campusflow.utils.Navigator;
import com.example.campusflow.utils.SessionManager;

/**
 * ====================================================================================
 * COMPOSANT : SplashActivity (Écran d'Accueil / Lancement de l'Application)
 * ARCHITECTURE : Android SDK Activity / Single Activity Entry Point
 * RÔLE :
 * 1. Initialise et alimente la base de données SQLite/Room avec les données de test (DataSeeder).
 * 2. Vérifie si l'utilisateur possède déjà une session active (SessionManager).
 * 3. Si connecté : redirige automatiquement vers l'écran principal adapté au rôle (Étudiant, Agent, Admin).
 * 4. Sinon : affiche l'écran de garde plein écran avec animations d'entrée fluides.
 * ====================================================================================
 */
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // --- ÉTAPE 1 : Configuration de la barre système Immersive / Edge-to-Edge ---
        // Désactive l'ajustement automatique des fenêtres pour étendre le fond sous la barre de statut
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        // Rend la barre de statut et la barre de navigation entièrement transparentes
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        // Configure les icônes de la barre de statut en blanc (pour ressortir sur fond bleu/ciel)
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);

        // --- ÉTAPE 2 : Association du fichier de Layout XML ---
        setContentView(R.layout.activity_splash);

        // --- ÉTAPE 3 : Initialisation et Amorçage de la Base de Données (Seeding) ---
        // Remplit la base Room avec les guichets et comptes par défaut si elle est vide
        DataSeeder.seedIfEmpty(this);
        // Remplit la file d'attente avec des tickets de démonstration pour les tests
        DataSeeder.seedDemoTickets(this);

        // --- ÉTAPE 4 : Contrôle de la Session Utilisateur (Auto-Login) ---
        SessionManager session = new SessionManager(this);
        if (session.isLoggedIn()) {
            // Si une session est active, ouvrir l'espace correspondant au rôle
            Navigator.openHome(this, session.getRole());
            finish(); // Ferme l'activité Splash pour empêcher le retour en arrière
            return;
        }

        // --- ÉTAPE 5 : Animation d'Entrée Graphique (Fade-In & Translaton) ---
        View root = findViewById(R.id.splashRoot);
        if (root != null) {
            root.setAlpha(0f); // Démarre en transparence totale
            root.setTranslationY(60f); // Décalage vers le bas de 60px
            // Anime l'apparition en fondu et la remontée vers sa position d'origine en 700ms
            root.animate().alpha(1f).translationY(0f).setDuration(700).start();
        }

        // --- ÉTAPE 6 : Gestionnaire d'Événement Clic sur le Bouton "Commencer" ---
        Button btnStart = findViewById(R.id.btnStart);
        if (btnStart != null) {
            btnStart.setOnClickListener(v -> {
                // Déclenche l'intention d'ouverture de l'écran de Connexion (LoginActivity)
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
                finish(); // Détruit l'écran d'accueil
            });
        }
    }
}
