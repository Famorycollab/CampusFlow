package com.example.campusflow.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * ====================================================================================
 * ENTITÉ ROOM : Ticket (Table SQLite 'tickets')
 * RÔLE : Modèle de données pour les tickets virtuels de file d'attente.
 * CHAMP-CLÉ :
 * - number : Numéro affiché à l'écran (ex: A-025)
 * - status : WAITING (En attente), CALLED (Appelé), DONE (Traité), CANCELLED (Annulé)
 * - priority : 0 = Normal, 1 = Prioritaire (handicap, cas urgents)
 * - rating : Note d'évaluation du passage (1 à 5 étoiles)
 * ====================================================================================
 */
@Entity(tableName = "tickets")
public class Ticket {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String number;     // ex. A-025
    public int serviceId;
    public int userId;
    public String status;     // WAITING, CALLED, DONE, CANCELLED
    public long createdAt;
    public long calledAt;
    public long doneAt;
    public int priority;       // 0 = normal, 1 = prioritaire
    public int confirmed;      // 1 = présence confirmée
    public long confirmDeadline; // 0 = pas de confirmation demandée
    public int rating;         // 0 = pas encore noté, -1 = ignoré, 1 à 5 = note
    public String motif = "Retrait d'attestation";
    public int estimatedMinutes = 5;
    public String comment = "";

    public Ticket(String number, int serviceId, int userId, String status, long createdAt) {
        this.number = number;
        this.serviceId = serviceId;
        this.userId = userId;
        this.status = status;
        this.createdAt = createdAt;
        this.rating = 0;
        this.priority = 0;
        this.confirmed = 0;
        this.confirmDeadline = 0;
    }
}
