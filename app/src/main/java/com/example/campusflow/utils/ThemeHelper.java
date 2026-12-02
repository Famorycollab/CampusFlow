package com.example.campusflow.utils;

import android.app.Activity;
import androidx.appcompat.app.AppCompatDelegate;

/**
 * COMPOSANT : ThemeHelper (Gestionnaire de Changement de Thème en Temps Réel)
 * RÔLE :
 * Applique les thèmes visuels (Indigo, Teal, Coral, Dark Mode) et rafraîchit l'écran.
 */
public class ThemeHelper {

    public static void applyTheme(Activity activity, String themeKey) {
        SessionManager session = new SessionManager(activity);
        session.setAppTheme(themeKey);

        if ("dark".equals(themeKey)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        activity.recreate();
    }
}
