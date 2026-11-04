package com.example.campusflow.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * ====================================================================================
 * ENTITÉ ROOM : CampusService (Table SQLite 'services')
 * RÔLE : Modèle de données représentant un guichet/service universitaire de l'ISGS.
 * EXEMPLES : Scolarité, Bourses, Secrétariat, Bibliothèque, Informatique.
 * ====================================================================================
 */
@Entity(tableName = "services")
public class CampusService {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String name;
    public String location;
    public boolean isOpen;
    public int minutesPerTicket;   // sert à estimer le temps d'attente
    public String prefix;          // lettre du ticket, ex. "A"
    public String openTime = "08:00";
    public String closeTime = "16:30";

    public CampusService(String name, String location, boolean isOpen, int minutesPerTicket, String prefix) {
        this.name = name;
        this.location = location;
        this.isOpen = isOpen;
        this.minutesPerTicket = minutesPerTicket;
        this.prefix = prefix;
    }
}
