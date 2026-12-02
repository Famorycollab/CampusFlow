package com.example.campusflow.utils;

import android.app.Activity;
import android.content.res.Configuration;
import android.content.res.Resources;
import java.util.Locale;

/**
 * COMPOSANT : LanguageHelper (Gestionnaire Multilingue FR / AR 🇹🇳 / EN)
 * RÔLE :
 * Applique la langue (Français, Arabe 🇹🇳, Anglais) et rafraîchit l'écran en direct.
 */
public class LanguageHelper {

    public static void setLocale(Activity activity, String langCode) {
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);

        Resources res = activity.getResources();
        Configuration config = res.getConfiguration();
        config.setLocale(locale);
        config.setLayoutDirection(locale);

        activity.createConfigurationContext(config);
    }

    public static void changeLanguage(Activity activity, String langCode) {
        setLocale(activity, langCode);
        activity.recreate();
    }
}
