# 📋 Résumé Complet des 10 Tables de la Base de Données (Pour la Soutenance)

> [!IMPORTANT]
> **Ce document liste de manière claire et exhaustive les 10 tables créées dans l'application CampusFlow. Vous pouvez l'utiliser pour tout montrer à votre professeure lors de la soutenance.**

---

## 🏛️ Vue d'Ensemble des 10 Tables

| # | Nom de la Table SQL | Fichier Modèle (Entité Room / Natif) | Rôle Métier / Colonnes Principales |
| :-: | :--- | :--- | :--- |
| **1** | **`users`** | [`User.java`](file:///C:/Users/Famory%20Toure/AndroidStudioProjects/CampusFlow/app/src/main/java/com/example/campusflow/model/User.java) | Comptes utilisateurs (`id`, `fullName`, `email`, `passwordHash`, `role`, `serviceId`) |
| **2** | **`services`** | [`CampusService.java`](file:///C:/Users/Famory%20Toure/AndroidStudioProjects/CampusFlow/app/src/main/java/com/example/campusflow/model/CampusService.java) | Guichets universitaires (`id`, `name`, `location`, `isOpen`, `minutesPerTicket`, `prefix`) |
| **3** | **`tickets`** | [`Ticket.java`](file:///C:/Users/Famory%20Toure/AndroidStudioProjects/CampusFlow/app/src/main/java/com/example/campusflow/model/Ticket.java) | Files d'attente (`id`, `number`, `serviceId`, `userId`, `status`, `priority`, `rating`, `motif`) |
| **4** | **`appointments`** | [`Appointment.java`](file:///C:/Users/Famory%20Toure/AndroidStudioProjects/CampusFlow/app/src/main/java/com/example/campusflow/model/Appointment.java) | Rendez-vous (`id`, `userId`, `serviceId`, `day`, `slot`, `status`) |
| **5** | **`requests`** | [`ProcedureRequest.java`](file:///C:/Users/Famory%20Toure/AndroidStudioProjects/CampusFlow/app/src/main/java/com/example/campusflow/model/ProcedureRequest.java) | Dossiers administratifs (`id`, `userId`, `procedureKey`, `title`, `status`, `createdAt`) |
| **6** | **`notifications`**| [`AppNotification.java`](file:///C:/Users/Famory%20Toure/AndroidStudioProjects/CampusFlow/app/src/main/java/com/example/campusflow/model/AppNotification.java) | Alertes push (`id`, `userId`, `title`, `message`, `createdAt`) |
| **7** | **`announcements`**| [`AppAnnouncement.java`](file:///C:/Users/Famory%20Toure/AndroidStudioProjects/CampusFlow/app/src/main/java/com/example/campusflow/model/AppAnnouncement.java) | Communiqués officiels (`id`, `title`, `content`, `createdAt`, `isImportant`) |
| **8** | **`audit_logs`** | [`AuditLog.java`](file:///C:/Users/Famory%20Toure/AndroidStudioProjects/CampusFlow/app/src/main/java/com/example/campusflow/model/AuditLog.java) | Journaux de sécurité (`id`, `actorName`, `action`, `timestamp`) |
| **9** | **`service_reviews`**| [`ServiceReview.java`](file:///C:/Users/Famory%20Toure/AndroidStudioProjects/CampusFlow/app/src/main/java/com/example/campusflow/model/ServiceReview.java) | Avis et notes (`id`, `serviceId`, `userId`, `rating`, `comment`) |
| **10**| **`Etudiant`** | [`DatabaseHelper.java`](file:///C:/Users/Famory%20Toure/AndroidStudioProjects/CampusFlow/app/src/main/java/com/example/campusflow/database/DatabaseHelper.java) | Table native SQLite (`id`, `nom`, `prenom`, `age`) conforme aux slides du cours |

---

## 🔍 Comment les Présenter à la Professeure :

1. **Montrer la Base Room (9 Tables)** :
   - Ouvrez [`AppDatabase.java`](file:///C:/Users/Famory%20Toure/AndroidStudioProjects/CampusFlow/app/src/main/java/com/example/campusflow/database/AppDatabase.java) : Montrez la liste des `@Database(entities = {User.class, CampusService.class, ...})`.
   - Ouvrez l'outil **`App Inspection` ➔ `Database Inspector`** dans Android Studio pour lui montrer les 9 tables avec des données réelles en direct.

2. **Montrer la Table Native du Cours (1 Table)** :
   - Ouvrez [`DatabaseHelper.java`](file:///C:/Users/Famory%20Toure/AndroidStudioProjects/CampusFiles/app/src/main/java/com/example/campusflow/database/DatabaseHelper.java) : Montrez la méthode `onCreate(SQLiteDatabase db)` avec la requête explicite `CREATE TABLE Etudiant (...)`.
