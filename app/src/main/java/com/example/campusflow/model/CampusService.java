package com.example.campusflow.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * ENTITÉ ROOM : CampusService (Table SQLite 'services')
 * RÔLE : Modèle de données représentant un guichet/service universitaire de l'ISGS.
 * EXEMPLES : Scolarité, Bourses, Secrétariat, Bibliothèque, Informatique.
 */
@Entity(tableName = "services") // Indique à Room que cette classe correspond à la table SQLite 'services'
public class CampusService {
    
    @PrimaryKey(autoGenerate = true) // Clé primaire unique auto-incrémentée pour chaque service
    public int id;                   // Identifiant unique numérique du guichet
    
    public String name;              // Nom du service universitaire (ex: "Scolarité")
    
    public String location;          // Emplacement physique (ex: "Guichet 1 - 3 · Bâtiment A")
    
    public boolean isOpen;           // État d'ouverture en temps réel (true = ouvert, false = fermé)
    
    public int minutesPerTicket;     // Temps moyen estimé de traitement d'un ticket en minutes
    
    public String prefix;            // Lettre majuscule préfixant le ticket (ex: "A" pour Scolarité)
    
    public String openTime = "08:00";// Heure officielle d'ouverture réglementaire du guichet
    
    public String closeTime = "16:30";// Heure officielle de fermeture réglementaire du guichet

    /**
     * CONSTRUCTEUR : Initialise un nouveau guichet universitaire avec ses paramètres de base.
     * @param name Nom du service
     * @param location Localisation physique
     * @param isOpen État d'ouverture
     * @param minutesPerTicket Durée moyenne par ticket
     * @param prefix Préfixe du ticket
     */
    public CampusService(String name, String location, boolean isOpen, int minutesPerTicket, String prefix) {
        this.name = name;                           // Assigne le nom reçu en paramètre
        this.location = location;                   // Assigne l'emplacement reçu
        this.isOpen = isOpen;                       // Assigne l'état d'ouverture
        this.minutesPerTicket = minutesPerTicket;   // Assigne le temps moyen par ticket
        this.prefix = prefix;                       // Assigne le préfixe alphabétique du ticket
    }
}
