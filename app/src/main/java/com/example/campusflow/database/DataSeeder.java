package com.example.campusflow.database;

import android.content.Context;
import com.example.campusflow.model.AppAnnouncement;
import com.example.campusflow.model.AppNotification;
import com.example.campusflow.model.Appointment;
import com.example.campusflow.model.CampusService;
import com.example.campusflow.model.ProcedureRequest;
import com.example.campusflow.model.Ticket;
import com.example.campusflow.model.User;
import com.example.campusflow.utils.Constants;
import com.example.campusflow.utils.DateHelper;
import com.example.campusflow.utils.SecurityUtils;
import java.util.Locale;

/**
 * COMPOSANT : DataSeeder (Gestionnaire du Jeu de Données de Démonstration ISGS)
 * RÔLE :
 * Remplit automatiquement la base SQLite Room et la base SQLite Native (DatabaseHelper)
 * avec des comptes, services, tickets, rendez-vous et étudiants d'un réalisme parfait.
 */
public class DataSeeder {

    public static void seedIfEmpty(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);

        // 1. Insertion des Guichets / Services ISGS Sousse
        if (db.serviceDao().count() == 0) {
            db.serviceDao().insert(new CampusService("Scolarité", "Guichet 1 - 3 · Bâtiment A", true, 4, "A"));
            db.serviceDao().insert(new CampusService("Bourses & Logement", "Guichet 4 - 5 · Bâtiment B", true, 5, "B"));
            db.serviceDao().insert(new CampusService("Secrétariat & Attestations", "Guichet 6 - 7 · Bâtiment A", true, 3, "C"));
            db.serviceDao().insert(new CampusService("Bibliothèque Universitaire", "Guichet 8 · Bâtiment D", true, 2, "D"));
            db.serviceDao().insert(new CampusService("Service Informatique & Carte", "Guichet 9 · Bâtiment C", true, 6, "E"));
        }

        // 2. Insertion des Comptes Utilisateurs Démo (Étudiants, Agents, Admin)
        if (db.userDao().count() == 0) {
            insertUser(db, "Super Administrateur ISGS", "admin@isgs.tn", "admin123", Constants.ROLE_ADMIN, 0);
            insertUser(db, "Agent Mohamed Ben Ali", "agent@isgs.tn", "agent123", Constants.ROLE_AGENT, 1);
            insertUser(db, "Agent Salma Mansour", "bourses@isgs.tn", "bourses123", Constants.ROLE_AGENT, 2);
            insertUser(db, "Bixbi", "etudiant@isgs.tn", "123456", Constants.ROLE_STUDENT, 0);
            insertUser(db, "Sarra Ben Salem", "sarra@isgs.tn", "123456", Constants.ROLE_STUDENT, 0);
        }

        // 3. Insertion des Communiqués et Annonces Officiels
        if (db.announcementDao().getAll().isEmpty()) {
            db.announcementDao().insert(new AppAnnouncement("📢 Inscriptions L3 & M1 ISGS",
                    "Les réclamations pour les dossiers d'inscription sont ouvertes jusqu'au 30 avril. Présentation des originaux obligatoire.", System.currentTimeMillis() - 86400000L * 2, true));
            db.announcementDao().insert(new AppAnnouncement("ℹ️ Guichet Bourses & Allocations",
                    "Avis aux étudiants : la présentation du RIB bancaire est obligatoire pour les versements de bourses du 2ème trimestre.", System.currentTimeMillis() - 86400000L * 4, false));
        }

        // 4. Insertion des Demandes Administratives Bixbi (Validées, En cours, Rejetées)
        User student = db.userDao().findByEmail("etudiant@isgs.tn");
        int studentId = student != null ? student.id : 4;

        if (db.requestDao().getForUser(studentId).isEmpty()) {
            db.requestDao().insert(new ProcedureRequest(studentId, "attestation", "Attestation de scolarité", 1, "VALIDATED", System.currentTimeMillis() - 86400000L * 1));
            db.requestDao().insert(new ProcedureRequest(studentId, "inscription", "Inscription universitaire", 1, "IN_PROGRESS", System.currentTimeMillis() - 86400000L * 3));
            db.requestDao().insert(new ProcedureRequest(studentId, "releve", "Relevé de notes officiel", 1, "REJECTED", System.currentTimeMillis() - 86400000L * 5));
            db.requestDao().insert(new ProcedureRequest(studentId, "carte", "Carte étudiant numérique", 5, "VALIDATED", System.currentTimeMillis() - 86400000L * 10));
            db.requestDao().insert(new ProcedureRequest(studentId, "bourse", "Dossier de bourses & logement", 2, "IN_PROGRESS", System.currentTimeMillis() - 86400000L * 12));
        }

        // 5. Insertion des Rendez-vous Confirmés Bixbi
        if (db.appointmentDao().getUpcoming(studentId, DateHelper.todayIso()).isEmpty()) {
            db.appointmentDao().insert(new Appointment(studentId, 1, DateHelper.todayIso(), "09:00", Constants.APPT_CONFIRMED));
            db.appointmentDao().insert(new Appointment(studentId, 2, DateHelper.todayIso(), "11:30", Constants.APPT_CONFIRMED));
            db.appointmentDao().insert(new Appointment(studentId, 4, DateHelper.todayIso(), "14:00", Constants.APPT_CONFIRMED));
        }

        // 6. Insertion des Notifications de Démo Multiples
        if (db.notificationDao().getForUser(studentId).isEmpty()) {
            db.notificationDao().insert(new AppNotification(studentId, "Votre tour approche !", "Votre ticket A-025 sera bientôt appelé au guichet Scolarité.", System.currentTimeMillis() - 300000L));
            db.notificationDao().insert(new AppNotification(studentId, "Dossier validé", "Votre demande d'Attestation N° DEM-2025-001 a été validée par la scolarité.", System.currentTimeMillis() - 3600000L * 2));
            db.notificationDao().insert(new AppNotification(studentId, "Dossier à réviser", "Votre demande de Relevé N° DEM-2025-003 a été rejetée. Motif : Pièce manquante.", System.currentTimeMillis() - 3600000L * 5));
            db.notificationDao().insert(new AppNotification(studentId, "Rappel Rendez-vous", "Rendez-vous aujourd'hui à 09:00 au service Scolarité.", System.currentTimeMillis() - 3600000L * 10));
        }

        // 7. Force l'insertion du ticket A-025 de Bixbi s'il n'en a pas
        seedDemoTickets(context);

        // 8. Amorçage de la base SQLite Native du cours (DatabaseHelper.java - Slides 5 & 9)
        try {
            DatabaseHelper nativeHelper = new DatabaseHelper(context);
            if (nativeHelper.getWritableDatabase() != null) {
                nativeHelper.ajouterEtudiant("Ben Ali", "Ahmed", 22);
                nativeHelper.ajouterEtudiant("Ben Salem", "Sarra", 21);
            }
        } catch (Exception ignored) {}
    }

    private static void insertUser(AppDatabase db, String name, String email, String pass, String role, int serviceId) {
        User u = new User(name, email, SecurityUtils.hash(pass), role, serviceId);
        u.securityQuestion = Constants.QUESTIONS[1];
        u.securityAnswerHash = SecurityUtils.hashAnswer("tunis");
        db.userDao().insert(u);
    }

    public static void seedDemoTickets(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        User student = db.userDao().findByEmail("etudiant@isgs.tn");
        int studentId = student != null ? student.id : 4;

        // Force l'insertion si Bixbi n'a aucun ticket actif en cours
        if (db.ticketDao().getActiveTicket(studentId) == null) {
            for (int i = 21; i <= 24; i++) {
                Ticket t = new Ticket("A-" + String.format(Locale.US, "%03d", i), 1, 0, Constants.STATUS_DONE, System.currentTimeMillis() - (25 - i) * 600000L);
                t.doneAt = System.currentTimeMillis() - (25 - i) * 300000L;
                t.rating = 5;
                db.ticketDao().insert(t);
            }

            Ticket active = new Ticket("A-025", 1, studentId, Constants.STATUS_WAITING, System.currentTimeMillis() - 300000L);
            active.motif = "Retrait d'attestation de scolarité";
            db.ticketDao().insert(active);

            for (int i = 26; i <= 30; i++) {
                db.ticketDao().insert(new Ticket("A-" + String.format(Locale.US, "%03d", i), 1, 0, Constants.STATUS_WAITING, System.currentTimeMillis()));
            }
        }
    }

    public static void generateHistory(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        java.util.List<CampusService> services = db.serviceDao().getAll();
        if (services.isEmpty()) return;
        java.util.Random r = new java.util.Random();

        for (int i = 0; i < 120; i++) {
            CampusService s = services.get(r.nextInt(services.size()));

            java.util.Calendar c = java.util.Calendar.getInstance();
            c.add(java.util.Calendar.DAY_OF_YEAR, -r.nextInt(7));
            c.set(java.util.Calendar.HOUR_OF_DAY, 8 + r.nextInt(9));
            c.set(java.util.Calendar.MINUTE, r.nextInt(60));
            long created = Math.min(c.getTimeInMillis(), System.currentTimeMillis() - 60000);

            int n = db.ticketDao().countAllForService(s.id) + 1;
            String number = s.prefix + "-" + String.format(java.util.Locale.US, "%03d", n);

            int roll = r.nextInt(100);
            String status = roll < 75 ? Constants.STATUS_DONE
                    : roll < 90 ? Constants.STATUS_CANCELLED : Constants.STATUS_ABSENT;

            Ticket t = new Ticket(number, s.id, -1, status, created);
            if (Constants.STATUS_DONE.equals(status)) {
                t.doneAt = created + (5 + r.nextInt(15)) * 60000L;
                t.rating = r.nextInt(100) < 70 ? 3 + r.nextInt(3) : -1;
            }
            db.ticketDao().insert(t);
        }
    }
}
