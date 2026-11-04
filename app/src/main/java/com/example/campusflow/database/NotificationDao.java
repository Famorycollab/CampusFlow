package com.example.campusflow.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.campusflow.model.AppNotification;
import java.util.List;

/**
 * ====================================================================================
 * DATA ACCESS OBJECT (DAO) : NotificationDao
 * RÔLE : Requêtes SQL pour le stockage et l'affichage des notifications.
 * ====================================================================================
 */
@Dao
public interface NotificationDao {
    @Insert
    long insert(AppNotification n);

    /** Récupère la liste des notifications destinées à un utilisateur */
    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY id DESC")
    List<AppNotification> getForUser(int userId);

    /** Compte les notifications non lues par l'étudiant */
    @Query("SELECT COUNT(*) FROM notifications WHERE userId = :userId AND id > :lastId")
    int countUnread(int userId, int lastId);
}
