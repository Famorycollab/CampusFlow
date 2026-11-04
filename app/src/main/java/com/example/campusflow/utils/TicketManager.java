package com.example.campusflow.utils;

import android.content.Context;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.database.TicketDao;
import com.example.campusflow.model.CampusService;
import com.example.campusflow.model.Ticket;
import java.util.Locale;

/**
 * ====================================================================================
 * COMPOSANT : TicketManager (Gestionnaire Central de la Logique Métier / Business Logic)
 * ARCHITECTURE : Service Métier Statique (Business Layer)
 * RÔLE :
 * 1. Génération et attribution des tickets de file d'attente (Génération des numéros A-001, B-002...).
 * 2. Contrôle de la transition des états de cycle de vie d'un ticket :
 *    WAITING (En attente) ➔ CALLED (Appelé) ➔ DONE (Traité) / CANCELLED (Annulé) / ABSENT / HOLD.
 * 3. Déclenchement automatique des synthèses vocales (VoiceAnnouncer - TTS) lors de l'appel au guichet.
 * 4. Déclenchement automatique des notifications push locales (NotificationHelper) pour avertir l'étudiant.
 * 5. Estimation dynamique intelligente du temps d'attente basée sur les statistiques historiques.
 * ====================================================================================
 */
public class TicketManager {

    /**
     * Crée et persiste un nouveau ticket dans la base de données Room.
     * 
     * @param c Contexte de l'application
     * @param userId ID de l'étudiant
     * @param s Service universitaire concerné
     * @param priority Vrai si l'étudiant est prioritaire (handicap, femmes enceintes, etc.)
     * @param motif Motif de la visite administrative
     * @param estimatedMinutes Durée estimée du traitement
     * @return Le ticket généré et enregistré en base
     */
    public static Ticket take(Context c, int userId, CampusService s, boolean priority, String motif, int estimatedMinutes) {
        AppDatabase db = AppDatabase.getInstance(c);

        // Compte les tickets déjà générés pour ce service pour calculer le numéro suivant
        int n = db.ticketDao().countAllForService(s.id) + 1;
        // Formatage du numéro de ticket (ex: "S-001" pour Scolarité, "F-002" pour Financier)
        String number = s.prefix + "-" + String.format(Locale.US, "%03d", n);

        // Instanciation de l'objet Ticket avec le statut initial WAITING et l'horodatage courant
        Ticket t = new Ticket(number, s.id, userId, Constants.STATUS_WAITING, System.currentTimeMillis());
        t.priority = priority ? 1 : 0;
        t.motif = motif;
        t.estimatedMinutes = estimatedMinutes;

        // Insère le ticket en base de données Room
        t.id = (int) db.ticketDao().insert(t);
        return t;
    }

    /** Annule un ticket en cours à la demande de l'étudiant */
    public static void cancel(Context c, Ticket t) {
        t.status = Constants.STATUS_CANCELLED;
        AppDatabase.getInstance(c).ticketDao().update(t);
    }

    /** Clôture le ticket actuellement appelé au guichet en le marquant comme traité (DONE) */
    public static void finishCurrent(Context c, int serviceId) {
        AppDatabase db = AppDatabase.getInstance(c);
        Ticket current = db.ticketDao().getCurrent(serviceId);
        if (current != null) {
            current.status = Constants.STATUS_DONE;
            current.doneAt = System.currentTimeMillis(); // Enregistre l'horodatage de fin de traitement
            db.ticketDao().update(current);
        }
    }

    /** Met en attente (reporte temporairement) le ticket en cours d'appel par l'agent */
    public static void holdCurrent(Context c, int serviceId) {
        AppDatabase db = AppDatabase.getInstance(c);
        Ticket current = db.ticketDao().getCurrent(serviceId);
        if (current != null) {
            current.status = Constants.STATUS_HOLD;
            db.ticketDao().update(current);

            // Avertit l'étudiant par notification que son passage a été suspendu
            NotificationHelper.send(c, current.userId, "Ticket mis en attente",
                    "Ticket " + current.number + " : votre passage a été reporté par l'agent.");
        }
    }

    /** Marque l'étudiant comme absent s'il ne s'est pas présenté au guichet lors de l'appel */
    public static void markAbsent(Context c, int serviceId) {
        AppDatabase db = AppDatabase.getInstance(c);
        Ticket current = db.ticketDao().getCurrent(serviceId);
        if (current != null) {
            current.status = Constants.STATUS_ABSENT;
            db.ticketDao().update(current);

            // Avertit l'étudiant par notification qu'il a été marqué absent
            NotificationHelper.send(c, current.userId, "Marqué absent",
                    "Ticket " + current.number + " : vous étiez absent lors de l'appel.");
        }
    }

    /** Rappelle un ticket précédemment suspendu (statut HOLD) */
    public static boolean recall(Context c, Ticket t) {
        AppDatabase db = AppDatabase.getInstance(c);
        // Empêche le rappel s'il y a déjà un autre ticket actif au guichet
        if (db.ticketDao().getCurrent(t.serviceId) != null) return false;
        t.status = Constants.STATUS_CALLED;
        db.ticketDao().update(t);
        return true;
    }

    /**
     * CLÉ DE L'APPLICATION : Clôture le ticket actuel, appelle le suivant dans la file,
     * déclenche l'ANNONCE VOCALE (Text-To-Speech) et envoie la notification push.
     * 
     * @param c Contexte d'exécution
     * @param serviceId ID du guichet de l'agent
     * @return Le nouveau ticket appelé au guichet
     */
    public static Ticket callNext(Context c, int serviceId) {
        // 1. Clôture le ticket en cours s'il existe
        finishCurrent(c, serviceId);

        AppDatabase db = AppDatabase.getInstance(c);
        // 2. Sélectionne le ticket suivant prioritaire dans la file d'attente
        Ticket next = db.ticketDao().getNextWaiting(serviceId);
        if (next != null) {
            // Passe le ticket au statut CALLED (Appelé)
            next.status = Constants.STATUS_CALLED;
            db.ticketDao().update(next);

            CampusService s = db.serviceDao().getById(serviceId);
            String serviceName = s != null ? s.name : "Guichet";

            // 3. Déclenche l'annonce vocale système Android (Synthèse vocale Text-to-Speech)
            VoiceAnnouncer.announceTicket(c, next.number, serviceName);

            // 4. Envoie une notification push au téléphone de l'étudiant appelé
            NotificationHelper.send(c, next.userId, "C'est votre tour !",
                    "Ticket " + next.number + " : présentez-vous au guichet du service " + serviceName + ".");

            // 5. Avertit préventivement le 2ème étudiant dans la file d'attente que son tour approche
            Ticket soon = db.ticketDao().getWaitingAt(serviceId, 1);
            if (soon != null) {
                NotificationHelper.send(c, soon.userId, "Votre tour approche",
                        "Ticket " + soon.number + " : vous êtes 2e dans la file.");
            }
        }
        return next;
    }

    /**
     * Calcule le temps moyen d'attente par ticket en minutes d'après les passages réels mesurés.
     */
    public static int minutesPerTicket(Context c, CampusService s) {
        TicketDao dao = AppDatabase.getInstance(c).ticketDao();
        // Si moins de 3 mesures en base : utiliser la valeur par défaut du service
        if (dao.countMeasured(s.id) < 3) return s.minutesPerTicket;

        int measured = (int) Math.round(dao.avgDurationMs(s.id) / 60000.0);
        int min = Math.max(1, s.minutesPerTicket / 2);
        int max = s.minutesPerTicket * 3;
        return Math.max(min, Math.min(max, measured));
    }
}
