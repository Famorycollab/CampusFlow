package com.example.campusflow.database;

import android.content.Context;
import com.example.campusflow.model.AppAnnouncement;
import com.example.campusflow.model.CampusService;
import com.example.campusflow.model.Ticket;
import com.example.campusflow.model.User;
import com.example.campusflow.utils.Constants;
import com.example.campusflow.utils.SecurityUtils;

import java.util.Locale;

public class DataSeeder {
    public static void seedIfEmpty(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);

        if (db.serviceDao().count() == 0) {
            db.serviceDao().insert(new CampusService("Scolarité", "Guichet 1 - 3", true, 4, "A"));
            db.serviceDao().insert(new CampusService("Bourses", "Guichet 4 - 5", true, 5, "B"));
            db.serviceDao().insert(new CampusService("Secrétariat", "Guichet 6 - 7", true, 3, "C"));
            db.serviceDao().insert(new CampusService("Bibliothèque", "Guichet 8", true, 2, "D"));
            db.serviceDao().insert(new CampusService("Informatique", "Guichet 9", true, 6, "E"));
        }

        if (db.userDao().count() == 0) {
            insertUser(db, "Administrateur", "admin@isgs.tn", "admin123", Constants.ROLE_ADMIN, 0);
            insertUser(db, "Agent Scolarité", "agent@isgs.tn", "agent123", Constants.ROLE_AGENT, 1);
            insertUser(db, "Bixbi", "etudiant@isgs.tn", "123456", Constants.ROLE_STUDENT, 0);
        }

        if (db.announcementDao().getAll().isEmpty()) {
            db.announcementDao().insert(new AppAnnouncement("📢 Inscriptions L3 & M1",
                    "Les réclamations pour les dossiers d'inscription sont ouvertes jusqu'au 30 novembre.", System.currentTimeMillis(), true));
            db.announcementDao().insert(new AppAnnouncement("ℹ️ Guichet Bourses",
                    "Avis aux étudiants : présentation du RIB obligatoire pour les versements de bourses.", System.currentTimeMillis(), false));
        }
    }

    private static void insertUser(AppDatabase db, String name, String email, String pass, String role, int serviceId) {
        User u = new User(name, email, SecurityUtils.hash(pass), role, serviceId);
        u.securityQuestion = Constants.QUESTIONS[1];
        u.securityAnswerHash = SecurityUtils.hashAnswer("tunis");
        db.userDao().insert(u);
    }

    public static void seedDemoTickets(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        if (db.ticketDao().countAllForService(1) == 0) {
            for (int i = 1; i <= 10; i++) {
                db.ticketDao().insert(new Ticket(
                        "A-" + String.format(Locale.US, "%03d", i),
                        1, 0, Constants.STATUS_WAITING, System.currentTimeMillis()));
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

            com.example.campusflow.model.Ticket t =
                    new com.example.campusflow.model.Ticket(number, s.id, -1, status, created);
            if (Constants.STATUS_DONE.equals(status)) {
                t.rating = r.nextInt(100) < 70 ? 3 + r.nextInt(3) : -1;
            }
            db.ticketDao().insert(t);
        }
    }
}
