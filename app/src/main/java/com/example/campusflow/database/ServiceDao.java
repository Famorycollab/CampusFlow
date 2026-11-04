package com.example.campusflow.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.campusflow.model.CampusService;
import java.util.List;

/**
 * ====================================================================================
 * DATA ACCESS OBJECT (DAO) : ServiceDao
 * RÔLE : Requêtes SQL pour la gestion des guichets/services universitaires.
 * ====================================================================================
 */
@Dao
public interface ServiceDao {
    @Insert
    long insert(CampusService service);

    @Update
    void update(CampusService service);

    @Delete
    void delete(CampusService service);

    /** Récupère la liste de tous les services du campus */
    @Query("SELECT * FROM services ORDER BY id")
    List<CampusService> getAll();

    /** Récupère un service par son ID unique */
    @Query("SELECT * FROM services WHERE id = :id LIMIT 1")
    CampusService getById(int id);

    /** Compte le nombre de services créés */
    @Query("SELECT COUNT(*) FROM services")
    int count();

    /** Recherche un service par son nom exact */
    @Query("SELECT * FROM services WHERE name = :name LIMIT 1")
    CampusService getByName(String name);
}
