package com.example.campusflow.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.campusflow.model.User;
import java.util.List;

/**
 * ====================================================================================
 * DATA ACCESS OBJECT (DAO) : UserDao
 * RÔLE : Requêtes SQL pour la gestion des utilisateurs (Étudiants, Agents, Admin).
 * ====================================================================================
 */
@Dao
public interface UserDao {
    /** Insère un nouvel utilisateur et retourne son identifiant unique généré */
    @Insert
    long insert(User user);

    /** Met à jour les informations d'un utilisateur (nom, mot de passe, statut bloqué) */
    @Update
    void update(User user);

    /** Recherche un utilisateur par son adresse email unique */
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User findByEmail(String email);

    /** Recherche un utilisateur par son ID unique */
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    User findById(int id);

    /** Compte le nombre total d'utilisateurs inscrits */
    @Query("SELECT COUNT(*) FROM users")
    int count();

    /** Compte le nombre d'utilisateurs selon leur rôle ('STUDENT', 'AGENT', 'ADMIN') */
    @Query("SELECT COUNT(*) FROM users WHERE role = :role")
    int countByRole(String role);

    /** Récupère la liste de tous les agents de guichet ordonnée par nom */
    @Query("SELECT * FROM users WHERE role = 'AGENT' ORDER BY fullName")
    List<User> getAgents();
}
