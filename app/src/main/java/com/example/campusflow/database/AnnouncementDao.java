package com.example.campusflow.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.campusflow.model.AppAnnouncement;
import java.util.List;

/**
 * ====================================================================================
 * DATA ACCESS OBJECT (DAO) : AnnouncementDao
 * RÔLE : Requêtes SQL pour l'affichage des annonces et communiqués du campus ISGS.
 * ====================================================================================
 */
@Dao
public interface AnnouncementDao {
    @Insert
    long insert(AppAnnouncement announcement);

    @Query("SELECT * FROM announcements ORDER BY id DESC")
    List<AppAnnouncement> getAll();
}
