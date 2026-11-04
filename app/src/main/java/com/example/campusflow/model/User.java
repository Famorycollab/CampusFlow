package com.example.campusflow.model;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * ====================================================================================
 * ENTITÉ ROOM : User (Table SQLite 'users')
 * RÔLE : Modèle de données pour les utilisateurs (Étudiant, Agent, Admin)
 * ====================================================================================
 */
@Entity(tableName = "users", indices = {@Index(value = {"email"}, unique = true)})
public class User {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String fullName;
    public String email;
    public String passwordHash;
    public String role;      // STUDENT, AGENT ou ADMIN
    public int serviceId;    // service géré par l'agent (0 sinon)
    public String securityQuestion = "";
    public String securityAnswerHash = "";
    public boolean isBlocked = false; // Bloqué par l'administration ou pour absences répétées

    public User(String fullName, String email, String passwordHash, String role, int serviceId) {
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.serviceId = serviceId;
    }
}
