package com.example.campusflow.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * ====================================================================================
 * ENTITÉ ROOM : Appointment (Table SQLite 'appointments')
 * RÔLE : Modèle de données représentant un rendez-vous réservé sur calendrier.
 * ====================================================================================
 */
@Entity(tableName = "appointments")
public class Appointment {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int userId;
    public int serviceId;
    public String day;     // format yyyy-MM-dd
    public String slot;    // format HH:mm
    public String status;  // CONFIRMED ou CANCELLED

    public Appointment(int userId, int serviceId, String day, String slot, String status) {
        this.userId = userId;
        this.serviceId = serviceId;
        this.day = day;
        this.slot = slot;
        this.status = status;
    }
}
