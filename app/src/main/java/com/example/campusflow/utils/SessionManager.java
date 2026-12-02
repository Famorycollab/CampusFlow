package com.example.campusflow.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.campusflow.model.User;

/**
 * CLASSE : SessionManager (Gestionnaire de Session, Préférences UI & CampusPoints)
 * - SharedPreferences : Système de stockage persistant léger d'Android sous forme de dictionnaire clé-valeur (XML).
 * - Context.MODE_PRIVATE : Mode de sécurité restreignant l'accès au fichier SharedPreferences à cette seule application.
 */
public class SessionManager {

    // Fichier SharedPreferences pour stocker les données de session (ID, nom, rôle)
    private final SharedPreferences prefs;
    
    // Fichier SharedPreferences pour stocker les préférences d'interface (thème, langue, points)
    private final SharedPreferences ui;

    /**
     * CONSTRUCTEUR : Initialise les fichiers de préférences locales SharedPreferences.
     * @param context Contexte d'exécution de l'application
     */
    public SessionManager(Context context) {
        // Instruction 1 : Ouvre ou crée le fichier 'campusflow_session' en mode privé
        prefs = context.getSharedPreferences("campusflow_session", Context.MODE_PRIVATE);
        
        // Instruction 2 : Ouvre ou crée le fichier 'campusflow_ui' en mode privé
        ui = context.getSharedPreferences("campusflow_ui", Context.MODE_PRIVATE);
    }

    /**
     * Enregistre les identifiants de la session de l'utilisateur connecté.
     * @param u L'utilisateur authentifié
     */
    public void save(User u) {
        // Instruction : Ouvre l'éditeur SharedPreferences, enregistre les clés id, name, role, serviceId et applique la modification (.apply())
        prefs.edit()
                .putInt("id", u.id)                    // Enregistre l'ID numérique unique
                .putString("name", u.fullName)         // Enregistre le nom complet
                .putString("role", u.role)             // Enregistre le rôle (STUDENT, AGENT, ADMIN)
                .putInt("serviceId", u.serviceId)      // Enregistre le service rattaché si agent
                .apply();                              // Sauvegarde asynchrone sur disque
    }

    /** Vérifie si un utilisateur est actuellement connecté. */
    public boolean isLoggedIn() { 
        // Renvoie vrai si l'ID utilisateur est différent de -1
        return prefs.getInt("id", -1) != -1; 
    }

    /** Récupère l'ID unique de l'utilisateur connecté. */
    public int getUserId() { 
        return prefs.getInt("id", -1); // Renvoie l'ID ou -1 par défaut
    }

    /** Récupère le nom complet de l'utilisateur connecté. */
    public String getName() { 
        return prefs.getString("name", ""); // Renvoie le nom ou une chaîne vide
    }

    /** Récupère le rôle de l'utilisateur connecté (STUDENT par défaut). */
    public String getRole() { 
        return prefs.getString("role", Constants.ROLE_STUDENT); 
    }

    /** Récupère l'ID du service rattaché à l'agent. */
    public int getServiceId() { 
        return prefs.getInt("serviceId", 0); 
    }

    /** Déconnecte l'utilisateur en effaçant le fichier de session. */
    public void logout() { 
        prefs.edit().clear().apply(); // Efface toutes les clés de session
    }

    /** Met à jour le nom complet de l'utilisateur dans la session. */
    public void updateName(String name) {
        prefs.edit().putString("name", name).apply(); // Enregistre le nouveau nom
    }

    /** Récupère l'ID de la dernière notification vue par l'utilisateur. */
    public int getLastSeenNotif() { 
        return ui.getInt("seen_" + getUserId(), 0); 
    }

    /** Enregistre l'ID de la dernière notification consultée. */
    public void setLastSeenNotif(int id) { 
        ui.edit().putInt("seen_" + getUserId(), id).apply(); 
    }

    /** Récupère la clé du thème graphique actif (indigo, teal, coral, dark). */
    public String getAppTheme() { 
        return ui.getString("app_theme", "indigo"); 
    }

    /** Enregistre le choix du thème graphique. */
    public void setAppTheme(String theme) { 
        ui.edit().putString("app_theme", theme).apply(); 
    }

    /** Récupère le total des points Éco-Responsables de l'étudiant (250 par défaut). */
    public int getPoints() { 
        return ui.getInt("pts_" + getUserId(), 250); 
    }

    /** Ajoute des points Éco-Responsables supplémentaires au compteur de l'étudiant (+50). */
    public void addPoints(int pts) { 
        ui.edit().putInt("pts_" + getUserId(), getPoints() + pts).apply(); 
    }
}
