package com.example.campusflow.utils;

import android.app.Activity;
import android.graphics.Color;
import android.view.Window;
import androidx.core.view.WindowCompat;

/**
 * CLASSE : UiUtils (Utilitaires de Gestion de l'Interface Graphique)
 * - Window : Fenêtre système Android associée à une Activité.
 * - WindowCompat : Composant AndroidX pour configurer la couleur et les icônes de la barre d'état.
 */
public class UiUtils {
    
    /**
     * Configure la barre d'état système en blanc avec des icônes de statut sombres.
     * @param a L'activité Android à configurer
     */
    public static void lightStatusBar(Activity a) {
        // Instruction 1 : Récupère l'objet Window de l'activité
        Window w = a.getWindow();
        
        // Instruction 2 : Définit la couleur de fond de la barre d'état en blanc pur
        w.setStatusBarColor(Color.WHITE);
        
        // Instruction 3 : Active l'affichage des icônes sombres (batterie, heure, wifi) sur fond clair
        WindowCompat.getInsetsController(w, w.getDecorView()).setAppearanceLightStatusBars(true);
    }
}
