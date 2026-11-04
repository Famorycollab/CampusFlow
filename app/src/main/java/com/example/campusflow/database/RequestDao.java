package com.example.campusflow.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.campusflow.model.ProcedureRequest;
import java.util.List;

/**
 * ====================================================================================
 * DATA ACCESS OBJECT (DAO) : RequestDao
 * RÔLE : Requêtes SQL pour la gestion et le suivi des dossiers administratifs déposés.
 * ====================================================================================
 */
@Dao
public interface RequestDao {
    @Insert
    long insert(ProcedureRequest r);

    @Update
    void update(ProcedureRequest r);

    /** Récupère la liste de toutes les demandes déposées par un étudiant */
    @Query("SELECT * FROM requests WHERE userId = :userId ORDER BY id DESC")
    List<ProcedureRequest> getForUser(int userId);

    /** Récupère la liste des demandes adressées à un guichet/service spécifique */
    @Query("SELECT * FROM requests WHERE serviceId = :serviceId ORDER BY id DESC")
    List<ProcedureRequest> getForService(int serviceId);

    /** Compte les dossiers actuellement ouverts en cours d'examen */
    @Query("SELECT COUNT(*) FROM requests WHERE userId = :userId AND procedureKey = :key AND status IN ('SUBMITTED','IN_PROGRESS')")
    int countOpen(int userId, String key);
}
