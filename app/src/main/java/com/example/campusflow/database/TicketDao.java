package com.example.campusflow.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.campusflow.model.Ticket;
import java.util.List;

/**
 * DATA ACCESS OBJECT (DAO) : TicketDao
 * COMPOSANT : Jetpack Room DAO Interface
 * RÔLE :
 * 1. Interface de données traduisant automatiquement les annotations @Query en SQL SQLite.
 * 2. Gestion de l'algorithme de file d'attente (priorités, tickets devant, filtres par statut).
 * 3. Calculs statistiques analytiques pour le tableau de bord Admin (temps moyen d'attente, satisfaction).
 */
@Dao
public interface TicketDao {

    /** Insère un nouveau ticket dans la table SQLite 'tickets' et retourne l'identifiant généré */
    @Insert
    long insert(Ticket ticket);

    /** Met à jour les champs d'un ticket existant (changement de statut, note d'évaluation, etc.) */
    @Update
    void update(Ticket ticket);

    /** Récupère le ticket actif d'un étudiant (Statut WAITING ou CALLED) */
    @Query("SELECT * FROM tickets WHERE userId = :userId AND status IN ('WAITING','CALLED') LIMIT 1")
    Ticket getActiveTicket(int userId);

    /** Récupère le ticket actif d'un étudiant pour un service spécifique (Statut WAITING ou CALLED) */
    @Query("SELECT * FROM tickets WHERE userId = :userId AND serviceId = :serviceId AND status IN ('WAITING','CALLED') LIMIT 1")
    Ticket getActiveTicketForService(int userId, int serviceId);

    /**
     * ALGORITHME DE FILED'ATTENTE :
     * Compte combien de personnes précèdent le ticket donné dans la file en tenant compte
     * prioritairement des tickets 'Prioritaires' (priority=1), puis de l'ordre d'arrivée (id plus petit).
     */
    @Query("SELECT COUNT(*) FROM tickets WHERE serviceId = :serviceId AND status = 'WAITING' AND (priority > :priority OR (priority = :priority AND id < :ticketId))")
    int countAhead(int serviceId, int ticketId, int priority);

    /** Compte le nombre d'étudiants actuellement en attente pour un guichet donné */
    @Query("SELECT COUNT(*) FROM tickets WHERE serviceId = :serviceId AND status = 'WAITING'")
    int countWaiting(int serviceId);

    /** Compte le nombre total de tickets émis pour un service */
    @Query("SELECT COUNT(*) FROM tickets WHERE serviceId = :serviceId")
    int countAllForService(int serviceId);

    /** Sélectionne le prochain ticket en attente à appeler au guichet (Prioritaire d'abord, puis plus ancien) */
    @Query("SELECT * FROM tickets WHERE serviceId = :serviceId AND status = 'WAITING' ORDER BY priority DESC, id ASC LIMIT 1")
    Ticket getNextWaiting(int serviceId);

    /** Récupère le ticket actuellement en cours de traitement au guichet (CALLED) */
    @Query("SELECT * FROM tickets WHERE serviceId = :serviceId AND status = 'CALLED' ORDER BY id DESC LIMIT 1")
    Ticket getCurrent(int serviceId);

    /** Récupère la liste complète de la file d'attente ordonnée pour l'affichage Agent */
    @Query("SELECT * FROM tickets WHERE serviceId = :serviceId AND status IN ('WAITING','CALLED','HOLD') ORDER BY CASE WHEN status = 'CALLED' THEN 0 ELSE 1 END, priority DESC, id ASC")
    List<Ticket> getQueue(int serviceId);

    /** Compte le nombre total de tickets dans la base de données */
    @Query("SELECT COUNT(*) FROM tickets")
    int countAll();

    /** Compte le nombre de tickets selon un statut donné ('WAITING', 'CALLED', 'DONE', 'CANCELLED', 'ABSENT') */
    @Query("SELECT COUNT(*) FROM tickets WHERE status = :status")
    int countByStatus(String status);

    /** Récupère le ticket en attente situé à un index précis de décalage (OFFSET) */
    @Query("SELECT * FROM tickets WHERE serviceId = :serviceId AND status = 'WAITING' ORDER BY priority DESC, id ASC LIMIT 1 OFFSET :offset")
    Ticket getWaitingAt(int serviceId, int offset);

    /** Récupère la totalité de l'historique des tickets d'un étudiant par ordre décroissant */
    @Query("SELECT * FROM tickets WHERE userId = :userId ORDER BY id DESC")
    List<Ticket> getHistory(int userId);

    /** Récupère un ticket terminé n'ayant pas encore été évalué (rating = 0) */
    @Query("SELECT * FROM tickets WHERE userId = :userId AND status = 'DONE' AND rating = 0 ORDER BY id DESC LIMIT 1")
    Ticket getPendingRating(int userId);

    /** Calcule la moyenne générale de satisfaction des étudiants (Rating de 1 à 5 étoiles) */
    @Query("SELECT COALESCE(AVG(rating), 0) FROM tickets WHERE rating > 0")
    double averageRating();

    /** Compte le nombre de tickets ayant reçu une évaluation */
    @Query("SELECT COUNT(*) FROM tickets WHERE rating > 0")
    int countRated();

    /** Compte le nombre de tickets créés entre deux horodatages (pour les statistiques quotidiennes/mensuelles) */
    @Query("SELECT COUNT(*) FROM tickets WHERE createdAt >= :from AND createdAt < :to")
    int countBetween(long from, long to);

    /** Compte les tickets d'un service spécifique filtrés par statut */
    @Query("SELECT COUNT(*) FROM tickets WHERE serviceId = :serviceId AND status = :status")
    int countByServiceAndStatus(int serviceId, String status);

    /** Récupère les horodatages de création de tous les tickets */
    @Query("SELECT createdAt FROM tickets")
    List<Long> getAllCreatedAt();

    /** CALCUL KPI ANALYTICS : Temps moyen d'attente global en millisecondes (doneAt - createdAt) */
    @Query("SELECT COALESCE(AVG(doneAt - createdAt), 0) FROM tickets WHERE doneAt > 0 AND doneAt >= createdAt")
    double avgWaitMs();

    /** Compte le nombre de tickets mesurés pour un service donné */
    @Query("SELECT COUNT(*) FROM tickets WHERE serviceId = :serviceId AND status = 'DONE' AND doneAt > createdAt")
    int countMeasured(int serviceId);

    /** CALCUL KPI ANALYTICS : Durée moyenne de traitement par service en millisecondes */
    @Query("SELECT COALESCE(AVG(doneAt - createdAt), 0) FROM tickets WHERE serviceId = :serviceId AND status = 'DONE' AND doneAt > createdAt")
    double avgDurationMs(int serviceId);

    /** Nettoie l'historique temporaire de démo */
    @Query("DELETE FROM tickets WHERE userId = -1")
    void deleteDemoHistory();
}
