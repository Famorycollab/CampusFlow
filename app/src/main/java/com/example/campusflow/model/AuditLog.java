package com.example.campusflow.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * ====================================================================================
 * ENTITÉ ROOM : AuditLog (Table SQLite 'audit_logs')
 * RÔLE : Modèle de données pour la traçabilité et le journal d'activité d'administration.
 * ====================================================================================
 */
@Entity(tableName = "audit_logs")
public class AuditLog {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String actorName;
    public String action;
    public long timestamp;

    public AuditLog(String actorName, String action, long timestamp) {
        this.actorName = actorName;
        this.action = action;
        this.timestamp = timestamp;
    }
}
