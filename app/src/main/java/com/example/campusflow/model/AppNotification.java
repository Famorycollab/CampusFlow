package com.example.campusflow.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * ====================================================================================
 * ENTITÉ ROOM : AppNotification (Table SQLite 'notifications')
 * RÔLE : Modèle de données pour les notifications système et alertes de passage au guichet.
 * ====================================================================================
 */
@Entity(tableName = "notifications")
public class AppNotification {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int userId;
    public String title;
    public String message;
    public long createdAt;

    public AppNotification(int userId, String title, String message, long createdAt) {
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.createdAt = createdAt;
    }
}
