package com.example.campusflow.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.campusflow.model.User;

/**
 * ====================================================================================
 * COMPOSANT : SessionManager (Gestionnaire de Session Utilisateur SharedPreferences)
 * RÔLE :
 * Stocke et restaure la session active de l'utilisateur (ID, Nom, Rôle) dans un fichier
 * de préférences locales SharedPreferences (`campusflow_session`).
 * ====================================================================================
 */
public class SessionManager {
    private final SharedPreferences prefs;
    private final SharedPreferences ui;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences("campusflow_session", Context.MODE_PRIVATE);
        ui = context.getSharedPreferences("campusflow_ui", Context.MODE_PRIVATE);
    }

    /** Sauvegarde les informations de l'utilisateur connecté */
    public void save(User u) {
        prefs.edit()
                .putInt("id", u.id)
                .putString("name", u.fullName)
                .putString("role", u.role)
                .putInt("serviceId", u.serviceId)
                .apply();
    }

    /** Indique si un utilisateur est actuellement connecté */
    public boolean isLoggedIn() { return prefs.getInt("id", -1) != -1; }
    public int getUserId() { return prefs.getInt("id", -1); }
    public String getName() { return prefs.getString("name", ""); }
    public String getRole() { return prefs.getString("role", Constants.ROLE_STUDENT); }
    public int getServiceId() { return prefs.getInt("serviceId", 0); }
    
    /** Efface la session active (Déconnexion) */
    public void logout() { prefs.edit().clear().apply(); }

    /** Met à jour le nom dans la session après modification */
    public void updateName(String name) {
        prefs.edit().putString("name", name).apply();
    }

    public int getLastSeenNotif() { return ui.getInt("seen_" + getUserId(), 0); }
    public void setLastSeenNotif(int id) { ui.edit().putInt("seen_" + getUserId(), id).apply(); }
}
