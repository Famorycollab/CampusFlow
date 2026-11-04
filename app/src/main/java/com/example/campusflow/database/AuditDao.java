package com.example.campusflow.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.campusflow.model.AuditLog;
import java.util.List;

/**
 * ====================================================================================
 * DATA ACCESS OBJECT (DAO) : AuditDao
 * RÔLE : Requêtes SQL pour l'enregistrement et la consultation du journal d'audit Admin.
 * ====================================================================================
 */
@Dao
public interface AuditDao {
    @Insert
    long insert(AuditLog log);

    @Query("SELECT * FROM audit_logs ORDER BY id DESC")
    List<AuditLog> getAll();
}
