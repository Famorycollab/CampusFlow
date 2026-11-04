package com.example.campusflow.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.example.campusflow.model.AppAnnouncement;
import com.example.campusflow.model.Appointment;
import com.example.campusflow.model.AppNotification;
import com.example.campusflow.model.AuditLog;
import com.example.campusflow.model.CampusService;
import com.example.campusflow.model.ProcedureRequest;
import com.example.campusflow.model.Ticket;
import com.example.campusflow.model.User;

/**
 * ====================================================================================
 * BASE DE DONNÉES : AppDatabase (Gestionnaire ORM SQLite de l'Application)
 * ARCHITECTURE : Jetpack Room Database / Singleton Pattern
 * RÔLE :
 * 1. Définit les 8 entités (Tables SQLite) : User, CampusService, Ticket, AppNotification,
 *    Appointment, AppAnnouncement, AuditLog, ProcedureRequest.
 * 2. Déclare les méthodes abstraites permettant d'obtenir chaque DAO (Data Access Object).
 * 3. Garantit l'existence d'une instance unique (Pattern Singleton `getInstance`)
 *    pour éviter les conflits d'accès concurrents au fichier SQLite `campusflow.db`.
 * ====================================================================================
 */
@Database(
    entities = {
        User.class,
        CampusService.class,
        Ticket.class,
        AppNotification.class,
        Appointment.class,
        AppAnnouncement.class,
        AuditLog.class,
        ProcedureRequest.class
    },
    version = 12,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    // Interfaces d'accès aux requêtes SQL sécurisées (DAO)
    public abstract UserDao userDao();
    public abstract ServiceDao serviceDao();
    public abstract TicketDao ticketDao();
    public abstract NotificationDao notificationDao();
    public abstract AppointmentDao appointmentDao();
    public abstract AnnouncementDao announcementDao();
    public abstract AuditDao auditDao();
    public abstract RequestDao requestDao();

    // Variable statique contenant l'unique instance de la base de données (Singleton)
    private static AppDatabase instance;

    /**
     * Fournit l'instance unique (Pattern Singleton) de la base de données Room.
     * Le mot-clé `synchronized` garantit la sécurité d'accès multi-thread (Thread-Safety).
     * 
     * @param context Contexte d'exécution de l'application.
     * @return L'instance unique de AppDatabase.
     */
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            // Construit la base de données SQLite physique "campusflow.db"
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "campusflow.db")
                    .allowMainThreadQueries() // Autorise les requêtes directes pour la fluidité des tests/démos
                    .fallbackToDestructiveMigration() // Réinitialise proprement le schéma en cas de montée de version
                    .build();
        }
        return instance;
    }
}
