package com.example.campusflow.database;

/**
 * RÉFÉRENCE SQL : Requêtes explicites de création de tables (CREATE TABLE)
 *
 * - CREATE TABLE : Instruction SQL pour créer une nouvelle table dans le fichier SQLite.
 * - PRIMARY KEY : Colonne identifiant unique de chaque ligne (ex: id).
 * - AUTOINCREMENT : Incrémente automatiquement l'ID à chaque nouvel ajout (+1).
 * - NOT NULL : Impose que le champ ne puisse jamais être vide (obligatoire).
 * - TEXT : Type SQL pour stocker du texte (chaînes de caractères).
 * - INTEGER : Type SQL pour stocker des nombres entiers.
 * - REAL : Type SQL pour stocker des nombres décimaux (ex: notes /5).
 */
@SuppressWarnings("unused")
public class SqlQueriesReference {

    /** 1. TABLE USERS : Stocke tous les comptes (Étudiants, Agents, Administrateur). */
    public static final String CREATE_USERS = 
        "CREATE TABLE IF NOT EXISTS users (" +
        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
        "fullName TEXT, " +
        "email TEXT, " +
        "passwordHash TEXT, " +
        "role TEXT, " +
        "serviceId INTEGER NOT NULL, " +
        "securityQuestion TEXT, " +
        "securityAnswerHash TEXT, " +
        "isBlocked INTEGER NOT NULL)";

    /** 2. TABLE SERVICES : Stocke les guichets de l'ISGS (Scolarité, Bourses, etc.). */
    public static final String CREATE_SERVICES = 
        "CREATE TABLE IF NOT EXISTS services (" +
        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
        "name TEXT, " +
        "location TEXT, " +
        "isOpen INTEGER NOT NULL, " +
        "minutesPerTicket INTEGER NOT NULL, " +
        "prefix TEXT, " +
        "openTime TEXT, " +
        "closeTime TEXT)";

    /** 3. TABLE TICKETS : Stocke les tickets virtuels de file d'attente. */
    public static final String CREATE_TICKETS = 
        "CREATE TABLE IF NOT EXISTS tickets (" +
        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
        "number TEXT, " +
        "serviceId INTEGER NOT NULL, " +
        "userId INTEGER NOT NULL, " +
        "status TEXT, " +
        "createdAt INTEGER NOT NULL, " +
        "calledAt INTEGER NOT NULL, " +
        "doneAt INTEGER NOT NULL, " +
        "priority INTEGER NOT NULL, " +
        "confirmed INTEGER NOT NULL, " +
        "confirmDeadline INTEGER NOT NULL, " +
        "rating INTEGER NOT NULL, " +
        "motif TEXT, " +
        "estimatedMinutes INTEGER NOT NULL, " +
        "comment TEXT)";

    /** 4. TABLE APPOINTMENTS : Stocke les rendez-vous pris par les étudiants. */
    public static final String CREATE_APPOINTMENTS = 
        "CREATE TABLE IF NOT EXISTS appointments (" +
        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
        "userId INTEGER NOT NULL, " +
        "serviceId INTEGER NOT NULL, " +
        "day TEXT, " +
        "slot TEXT, " +
        "status TEXT)";

    /** 5. TABLE REQUESTS : Stocke les demandes de dossiers administratifs (attestations, etc.). */
    public static final String CREATE_REQUESTS = 
        "CREATE TABLE IF NOT EXISTS requests (" +
        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
        "userId INTEGER NOT NULL, " +
        "procedureKey TEXT, " +
        "title TEXT, " +
        "serviceId INTEGER NOT NULL, " +
        "status TEXT, " +
        "createdAt INTEGER NOT NULL, " +
        "updatedAt INTEGER NOT NULL, " +
        "note TEXT)";

    /** 6. TABLE NOTIFICATIONS : Stocke les alertes push et rappels envoyés aux utilisateurs. */
    public static final String CREATE_NOTIFICATIONS = 
        "CREATE TABLE IF NOT EXISTS notifications (" +
        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
        "userId INTEGER NOT NULL, " +
        "title TEXT, " +
        "message TEXT, " +
        "createdAt INTEGER NOT NULL)";

    /** 7. TABLE ANNOUNCEMENTS : Stocke les communiqués officiels de l'administration. */
    public static final String CREATE_ANNOUNCEMENTS = 
        "CREATE TABLE IF NOT EXISTS announcements (" +
        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
        "title TEXT, " +
        "content TEXT, " +
        "createdAt INTEGER NOT NULL, " +
        "isImportant INTEGER NOT NULL)";

    /** 8. TABLE AUDIT_LOGS : Journaux de sécurité pour l'administration. */
    public static final String CREATE_AUDIT_LOGS = 
        "CREATE TABLE IF NOT EXISTS audit_logs (" +
        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
        "actorName TEXT, " +
        "action TEXT, " +
        "timestamp INTEGER NOT NULL)";

    /** 9. TABLE SERVICE_REVIEWS : Notes et commentaires laissés par les étudiants. */
    public static final String CREATE_SERVICE_REVIEWS = 
        "CREATE TABLE IF NOT EXISTS service_reviews (" +
        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
        "serviceId INTEGER NOT NULL, " +
        "userId INTEGER NOT NULL, " +
        "userName TEXT, " +
        "rating REAL NOT NULL, " +
        "comment TEXT, " +
        "createdAt INTEGER NOT NULL)";

    /** 10. TABLE ETUDIANT : Table SQLite native du cours (DatabaseHelper.java - Slides 5 & 9). */
    public static final String CREATE_ETUDIANT_NATIVE = 
        "CREATE TABLE Etudiant (" +
        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
        "nom TEXT, " +
        "prenom TEXT, " +
        "age INTEGER)";
}
