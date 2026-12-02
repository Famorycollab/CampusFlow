package com.example.campusflow.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.campusflow.model.Appointment;
import java.util.List;

/**
 * DATA ACCESS OBJECT (DAO) : AppointmentDao
 * RÔLE : Requêtes SQL pour la réservation et gestion des rendez-vous.
 */
@Dao
public interface AppointmentDao {
    @Insert
    long insert(Appointment a);

    @Update
    void update(Appointment a);

    /** Récupère la totalité des rendez-vous confirmés d'un utilisateur */
    @Query("SELECT * FROM appointments WHERE userId = :userId AND status = 'CONFIRMED' ORDER BY day DESC, slot ASC")
    List<Appointment> getAllConfirmedForUser(int userId);

    /** Récupère les prochains rendez-vous confirmés d'un utilisateur */
    @Query("SELECT * FROM appointments WHERE userId = :userId AND status = 'CONFIRMED' AND day >= :today ORDER BY day, slot")
    List<Appointment> getUpcoming(int userId, String today);

    /** Vérifie si un créneau horaire est déjà réservé pour un service donné */
    @Query("SELECT COUNT(*) FROM appointments WHERE serviceId = :serviceId AND day = :day AND slot = :slot AND status = 'CONFIRMED'")
    int countSlot(int serviceId, String day, String slot);

    /** Vérifie si l'étudiant a déjà un rendez-vous à la même date et heure */
    @Query("SELECT COUNT(*) FROM appointments WHERE userId = :userId AND day = :day AND slot = :slot AND status = 'CONFIRMED'")
    int countUserSlot(int userId, String day, String slot);

    /** Compte le nombre total de rendez-vous confirmés sur le campus */
    @Query("SELECT COUNT(*) FROM appointments WHERE status = 'CONFIRMED'")
    int countConfirmed();
}
