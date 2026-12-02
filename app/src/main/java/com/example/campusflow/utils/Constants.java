package com.example.campusflow.utils;

/**
 * COMPOSANT : Constants (Constantes Globales de l'Application)
 * RÔLE :
 * Centralise toutes les constantes métiers (rôles utilisateurs, statuts des tickets,
 * statuts de rendez-vous, statuts de demandes administratives et questions secrètes).
 */
public class Constants {
    // --- RÔLES UTILISATEURS ---
    public static final String ROLE_STUDENT = "STUDENT"; // Étudiant
    public static final String ROLE_AGENT = "AGENT";     // Agent de guichet
    public static final String ROLE_ADMIN = "ADMIN";     // Administrateur système

    // --- STATUTS DES TICKETS DE FILE D'ATTENTE ---
    public static final String STATUS_WAITING = "WAITING";       // En attente dans la file
    public static final String STATUS_CALLED = "CALLED";         // Appelé au guichet
    public static final String STATUS_DONE = "DONE";             // Traité avec succès
    public static final String STATUS_CANCELLED = "CANCELLED";   // Annulé par l'étudiant
    public static final String STATUS_HOLD = "HOLD";             // Mis en attente par l'agent
    public static final String STATUS_ABSENT = "ABSENT";         // Absent lors de l'appel
    public static final String STATUS_NO_SHOW = "NO_SHOW";       // Non présenté

    // --- STATUTS DES RENDEZ-VOUS ---
    public static final String APPT_CONFIRMED = "CONFIRMED"; // Rendez-vous confirmé
    public static final String APPT_CANCELLED = "CANCELLED"; // Rendez-vous annulé

    // --- PARAMÈTRES HORAIRES ---
    public static final boolean ENFORCE_HOURS = false;       // Vrai pour bloquer hors horaires d'ouverture
    public static final long CONFIRM_DELAY_MS = 2 * 60 * 1000L; // Délai de confirmation en millisecondes

    // --- STATUTS DES DOSSIERS ADMINISTRATIFS (MES DEMANDES) ---
    public static final String REQ_SUBMITTED = "SUBMITTED";
    public static final String REQ_PROGRESS = "IN_PROGRESS"; // En cours de traitement
    public static final String REQ_VALIDATED = "VALIDATED";  // Dossier validé
    public static final String REQ_REJECTED = "REJECTED";    // Dossier rejeté

    /** Traduit le statut technique d'une demande en libellé français lisible */
    public static String requestLabel(String s) {
        if (s == null) return "Déposée";
        switch (s) {
            case REQ_PROGRESS:  return "En cours";
            case REQ_VALIDATED: return "Validée";
            case REQ_REJECTED:  return "Rejetée";
            default:            return "Déposée";
        }
    }

    /** Associe une couleur hexadécimale à chaque statut de demande administrative */
    public static String requestColor(String s) {
        if (s == null) return "#1E4FBF";
        switch (s) {
            case REQ_PROGRESS:  return "#E08A00";
            case REQ_VALIDATED: return "#1F9D55";
            case REQ_REJECTED:  return "#D64545";
            default:            return "#1E4FBF";
        }
    }

    // --- QUESTIONS SECRÈTES DE RÉCUPÉRATION DE MOT DE PASSE ---
    public static final String[] QUESTIONS = {
            "Quel est le prénom de votre meilleur(e) ami(e) d'enfance ?",
            "Dans quelle ville êtes-vous né(e) ?",
            "Quel est le nom de votre premier établissement scolaire ?"
    };
}
