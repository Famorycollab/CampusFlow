# 🎓 Guide de Maîtrise Technique & Préparation à l'Oral de Soutenance (CampusFlow)

> [!IMPORTANT]
> **Ce document est votre guide d'entraînement à l'oral technique. Il vous fournit les explications ligne par ligne des blocs de code clés et les réponses prêtes à l'emploi aux questions pièges des professeurs.**

---

## 🔍 1. Explication Ligne par Ligne des Blocs de Code Critiques

### A. Le Singleton de la Base de Données (`AppDatabase.java`)

```java
// 1. Déclaration de la classe abstraite étendant RoomDatabase
@Database(entities = {User.class, CampusService.class, Ticket.class, ...}, version = 13, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    // 2. Méthode Singleton synchronisée pour éviter les accès concurrents
    private static AppDatabase instance;

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            // 3. Construction du fichier SQLite physique "campusflow.db"
            instance = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "campusflow.db")
                    .allowMainThreadQueries() // Permet l'exécution sur le fil principal pour les démos
                    .fallbackToDestructiveMigration() // Réinitialise proprement le schéma en cas de montée de version
                    .build();
        }
        return instance;
    }
}
```
* **Explication pour le jury** :
  - *« Nous avons utilisé le pattern **Singleton** avec le mot-clé `synchronized` pour garantir qu'une seule et unique instance de la base de données existe en mémoire. Cela évite les verrous de fichiers SQLite et les fuites mémoire. »*

---

### B. L'Algorithme de Position dans la File (`TicketDao.java`)

```java
@Query("SELECT COUNT(*) FROM tickets WHERE serviceId = :serviceId AND status = 'WAITING' AND (priority > :priority OR (priority = :priority AND id < :ticketId))")
int countAhead(int serviceId, int ticketId, int priority);
```
* **Explication pour le jury** :
  - *« Cette requête SQL compte le nombre d'étudiants en amont dans la file. Elle prend en compte deux critères : les tickets de priorité supérieure (`priority > :priority`, PMR/urgence), et à priorité égale, l'ordre d'arrivée chrono-logique (`id < :ticketId`). »*

---

### C. La Boucle de Rafraîchissement Asynchrone (`TicketFragment.java`)

```java
// 1. Déclaration d'un Handler associé au Looper du fil d'exécution principal (UI Thread)
private final Handler handler = new Handler(Looper.getMainLooper());

// 2. Runnable récurrent ré-exécuté toutes les 4 secondes
private final Runnable refresher = new Runnable() {
    @Override
    public void run() {
        refresh(); // Interroge Room DB et met à jour l'interface
        handler.postDelayed(this, 4000); // Replanifie la tâche dans 4000 ms
    }
};

@Override
public void onResume() { super.onResume(); handler.post(refresher); } // Démarre la boucle

@Override
public void onPause() { super.onPause(); handler.removeCallbacks(refresher); } // Stoppe la boucle pour la batterie
```
* **Explication pour le jury** :
  - *« Nous utilisons un mécanisme de **Polling Asynchrone** par `Handler` et `Runnable`. Pour préserver la batterie et le CPU du smartphone, la boucle est automatiquement arrêtée dans `onPause()` lorsque l'étudiant quitte le fragment. »*

---

### D. Le Hachage Cryptographique SHA-256 (`SecurityUtils.java`)

```java
public static String hash(String input) {
    try {
        // 1. Instance de l'algorithme SHA-256 de la bibliothèque Java Security
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));

        // 2. Conversion du tableau d'octets en chaîne hexadécimale
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    } catch (Exception e) {
        return input;
    }
}
```
* **Explication pour le jury** :
  - *« Les mots de passe et réponses de sécurité ne sont jamais stockés en clair. La méthode `hash` applique une fonction de hachage à sens unique **SHA-256** convertissant le texte en une empreinte hexadécimale irréversible de 64 caractères. »*

---

### E. La Synchronisation avec l'Agenda Android (`CalendarIntegration.java`)

```java
Intent intent = new Intent(Intent.ACTION_INSERT)
        .setData(CalendarContract.Events.CONTENT_URI)
        .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startCal.getTimeInMillis())
        .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endCal.getTimeInMillis())
        .putExtra(CalendarContract.Events.TITLE, "📌 Rendez-vous CampusFlow - " + serviceName)
        .putExtra(CalendarContract.Events.EVENT_LOCATION, "ISGS Sousse");

intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
context.startActivity(intent);
```
* **Explication pour le jury** :
  - *« Nous utilisons un **Intent Implicite** pointant vers le Content Provider de l'Agenda Android (`CalendarContract.Events`). Cela permet d'insérer le rendez-vous directement dans le calendrier natif du téléphone de l'étudiant sans nécessiter de serveur distant. »*

---

## ❓ 2. Réponses Prêtes à l'Emploi aux Questions Pièges des Professeurs

### Q1 : « Pourquoi avoir choisi Room au lieu de SQLiteOpenHelper natif ? »
* **Réponse** :
  - *« SQLiteOpenHelper nécessite l'écriture manuelle de requêtes SQL longues et sujettes aux erreurs de frappe. Room est l'ORM officiel d'Android Jetpack. Il offre la vérification des requêtes SQL à la compilation, la conversion automatique en objets Java, et une maintenance du code nettement plus propre. »*

### Q2 : « Comment assurez-vous que 2 étudiants n'obtiennent pas le même numéro de ticket ? »
* **Réponse** :
  - *« La création de ticket est centralisée dans la méthode `TicketManager.take()`. Elle interroge la base de données Room dans un bloc d'exécution synchronisé pour récupérer le dernier numéro émis sur le service, incrémenter le compteur et générer un numéro unique type `A-025`. »*

### Q3 : « Pourquoi l'application fonctionne-t-elle sans serveur web externe ? »
* **Réponse** :
  - *« C'est un choix d'architecture **Offline-First**. En stockant les données localement dans la base SQLite Room du téléphone, l'application reste ultra-rapide, ne dépend pas d'une connexion internet instable sur le campus, et garantit un fonctionnement continu pour l'étudiant. »*

### Q4 : « Comment fonctionne le calcul du temps d'attente estimé ? »
* **Réponse** :
  - *« Le temps d'attente estimé est le produit du nombre de personnes en amont (`countAhead`) par la durée moyenne de traitement par ticket configurée pour chaque guichet (`minutesPerTicket`). Exemple : 3 personnes devant × 4 min = 12 minutes estimées. »*

---

## 📝 3. Résumé des Rôles des Fichiers Principaux

| Fichier Java | Rôle Métier Simplifié |
| :--- | :--- |
| **`MainActivity.java`** | Contrôleur principal gérant la barre de navigation du bas (4 onglets). |
| **`HomeFragment.java`** | Fragment de l'écran d'accueil affichant le ticket actif, les raccourcis et CampusBot. |
| **`TicketFragment.java`** | Fragment de suivi du ticket en direct avec boucle de rafraîchissement 4s et vibration. |
| **`AgentActivity.java`** | Interface de l'agent de guichet avec bouton d'appel vocal et validation de dossiers. |
| **`AdminActivity.java`** | Interface administrateur avec supervision des guichets, statistiques et réinitialisation agents. |
| **`CampusBotActivity.java`** | Chatbot IA conversationnel avec moteur de reconnaissance de texte NLP. |
| **`StatsActivity.java`** | Écran de statistiques avec tracé de courbe de tendance et nuage de points Canvas. |
| **`ReportExporter.java`** | Générateur de rapports d'activité mensuels CSV partageables via FileProvider. |
| **`DataSeeder.java`** | Alimentateur de base de données démo avec 120 tickets d'historique. |

---
