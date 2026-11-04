package com.example.campusflow.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * ====================================================================================
 * ENTITÉ ROOM : ProcedureRequest (Table SQLite 'requests')
 * RÔLE : Modèle de données pour les dossiers administratifs déposés en ligne par l'étudiant.
 * STATUTS : SUBMITTED (Déposé), IN_PROGRESS (En cours), VALIDATED (Validé), REJECTED (Rejeté).
 * ====================================================================================
 */
@Entity(tableName = "requests")
public class ProcedureRequest {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int userId;
    public String procedureKey;
    public String title;
    public int serviceId;
    public String status;     // SUBMITTED, IN_PROGRESS, VALIDATED, REJECTED
    public long createdAt;
    public long updatedAt;
    public String note = "";  // motif en cas de rejet

    public ProcedureRequest(int userId, String procedureKey, String title,
                            int serviceId, String status, long createdAt) {
        this.userId = userId;
        this.procedureKey = procedureKey;
        this.title = title;
        this.serviceId = serviceId;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }
}
