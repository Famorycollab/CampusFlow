package com.example.campusflow.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * ====================================================================================
 * ENTITÉ ROOM : AppAnnouncement (Table SQLite 'announcements')
 * RÔLE : Modèle de données pour les annonces et communiqués officiels du campus ISGS.
 * ====================================================================================
 */
@Entity(tableName = "announcements")
public class AppAnnouncement {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String title;
    public String content;
    public long createdAt;
    public boolean isImportant;

    public AppAnnouncement(String title, String content, long createdAt, boolean isImportant) {
        this.title = title;
        this.content = content;
        this.createdAt = createdAt;
        this.isImportant = isImportant;
    }
}
