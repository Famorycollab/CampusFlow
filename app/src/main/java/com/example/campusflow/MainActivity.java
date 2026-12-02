package com.example.campusflow;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.example.campusflow.ui.AppointmentsFragment;
import com.example.campusflow.ui.CampusMapFragment;
import com.example.campusflow.ui.HomeFragment;
import com.example.campusflow.ui.ProfileFragment;
import com.example.campusflow.ui.ServicesFragment;
import com.example.campusflow.ui.TicketFragment;
import com.example.campusflow.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;

/**
 * ====================================================================================
 * PAGE PRINCIPALE : MainActivity (Espace Étudiant)
 * ARCHITECTURE : Single-Activity Architecture / Fragment Navigation
 * RÔLE PÉDAGOGIQUE POUR LA SOUTENANCE :
 * 1. Cette classe gère le conteneur principal de l'espace étudiant.
 * 2. Elle implémente une barre de navigation du bas (BottomNavigationView) permettant
 *    de basculer dynamiquement entre les différents fragments (Accueil, Carte, Services, Profil).
 * ====================================================================================
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // --- ÉTAPE 1 : Sécurité & Authentification ---
        if (!new SessionManager(this).isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // --- ÉTAPE 2 : Initialisation de la Navigation du Bas ---
        bottomNav = findViewById(R.id.bottomNav);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment fragmentCible;

            if (id == R.id.nav_map) fragmentCible = new CampusMapFragment();
            else if (id == R.id.nav_services) fragmentCible = new ServicesFragment();
            else if (id == R.id.nav_profile) fragmentCible = new ProfileFragment();
            else fragmentCible = new HomeFragment(); // Par défaut : Écran d'accueil

            FragmentManager fm = getSupportFragmentManager();
            fm.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
            fm.beginTransaction()
                    .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                    .replace(R.id.fragmentContainer, fragmentCible)
                    .commit();

            return true;
        });

        // --- ÉTAPE 3 : Gestion des Permissions Android 13+ (Notifications Push) ---
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    public void refreshBadges() {
        // Logique de rafraîchissement optionnelle des indicateurs non lus
    }

    /**
     * Navigation programmatique sécurisée vers n'importe quel onglet ou écran.
     * @param menuItemId Identifiant du menu cible
     */
    public void goTo(int menuItemId) {
        // Vérifie si l'identifiant fait partie du menu du bas (4 onglets)
        if (menuItemId == R.id.nav_home || menuItemId == R.id.nav_map || menuItemId == R.id.nav_services || menuItemId == R.id.nav_profile) {
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(menuItemId);
                return;
            }
        }

        // Pour les onglets hors barre du bas (ex: Ticket en cours, Rendez-vous)
        Fragment f;
        if (menuItemId == R.id.nav_ticket) f = new TicketFragment();
        else if (menuItemId == R.id.nav_appointments) f = new AppointmentsFragment();
        else f = new HomeFragment();

        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragmentContainer, f)
                .commit();
    }

    public void showSnack(String message, String actionLabel, View.OnClickListener action) {
        Snackbar sb = Snackbar.make(findViewById(R.id.fragmentContainer), message, Snackbar.LENGTH_LONG);
        sb.setAnchorView(bottomNav);
        if (actionLabel != null) sb.setAction(actionLabel, action);
        sb.show();
    }
}
