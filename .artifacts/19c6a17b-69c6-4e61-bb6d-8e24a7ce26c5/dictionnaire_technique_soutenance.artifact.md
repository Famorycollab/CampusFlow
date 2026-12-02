# 📖 Dictionnaire Technique de Soutenance (Mots & Concepts Android / SQLite)

> [!IMPORTANT]
> **Ce dictionnaire liste tous les termes techniques et mots-clés que votre professeure est susceptible de pointer du doigt lors de la soutenance, avec des explications simples et directes à réciter à l'oral.**

---

## 🗄️ 1. Base de Données & Persistance (SQLite & Room)

- **SQLite** : *C'est quoi ?* Un système de gestion de base de données relationnelle léger, intégré nativement dans Android. Les données sont stockées dans un fichier local sur le téléphone (`campusflow.db`).
- **Room ORM** : *C'est quoi ?* Une bibliothèque officielle d'Android Jetpack qui facilite l'utilisation de SQLite en transformant les tables SQL en objets Java (ORM = Object-Relational Mapping). Elle vérifie nos requêtes SQL à la compilation.
- **DAO (Data Access Object)** : *C'est quoi ?* Une interface Java (`TicketDao`, `UserDao`) contenant toutes nos requêtes SQL (`@Query`, `@Insert`, `@Update`, `@Delete`) pour interagir avec la base de données.
- **Entity (@Entity)** : *C'est quoi ?* Une classe Java annotée (`User.class`, `Ticket.class`) qui représente une table dans la base de données SQLite. Chaque attribut de la classe correspond à une colonne SQL.
- **Singleton** : *C'est quoi ?* Un design pattern de conception qui garantit qu'une classe n'a qu'une seule et unique instance en mémoire (utilisé dans `AppDatabase.getInstance()`) pour éviter les conflits d'accès au fichier SQLite.
- **ContentValues** : *C'est quoi ?* Une structure de données clé-valeur utilisée en SQLite natif (`DatabaseHelper.java`) pour préparer les données avant une insertion (`INSERT`) ou une modification (`UPDATE`).
- **SQLiteOpenHelper** : *C'est quoi ?* La classe native d'Android (vue dans le cours) qui gère la création (`onCreate`) et la mise à jour (`onUpgrade`) de la base de données SQLite.

---

## 📱 2. Architecture Android (Activités, Fragments & Navigation)

- **Activity (Activité)** : *C'est quoi ?* Un écran de l'application doté d'une interface graphique et d'un cycle de vie (`onCreate`, `onResume`, `onDestroy`). Exemple : `LoginActivity`, `AgentActivity`.
- **Fragment** : *C'est quoi ?* Un sous-écran modulaire réutilisable qui s'affiche à l'intérieur d'une Activité (utilisé dans `MainActivity` pour basculer entre Accueil, Services, Profil sans changer d'activité).
- **Context (Contexte)** : *C'est quoi ?* Un objet système qui donne accès aux ressources de l'application (fichiers, bases de données, thèmes, lancement d'activités). `this` ou `requireContext()` renvoient un Context.
- **Intent (Intente)** : *C'est quoi ?* Un message de communication asynchrone utilisé pour passer d'un écran à un autre (`startActivity(new Intent(...))`) ou pour lancer des actions système (partage, appel, calendrier).
- **Bundle** : *C'est quoi ?* Un conteneur de données (dictionnaire clé-valeur) utilisé pour transmettre des paramètres d'un écran à un autre lors d'un changement d'activité ou de fragment.

---

## ⚡ 3. Performance & Asynchronisme

- **Handler & Looper** : *C'est quoi ?* Des mécanismes Java/Android permettant de planifier l'exécution de tâches (ex: la boucle de rafraîchissement de la file d'attente toutes les 4 secondes dans `TicketFragment`).
- **RecyclerView & Adapter** : *C'est quoi ?* Le composant visuel moderne d'Android pour afficher de longues listes de manière performante. L'**Adapter** fait le lien entre les données (la liste de tickets) et les éléments visuels, en recyclant les vues hors de l'écran pour économiser la mémoire RAM.
- **TextToSpeech (TTS)** : *C'est quoi ?* Le service de synthèse vocale natif d'Android utilisé dans `VoiceAnnouncer.java` pour prononcer à voix haute les numéros de tickets aux guichets.
- **SharedPreferences / SessionManager** : *C'est quoi ?* Un système de stockage persistant léger (clé-valeur) utilisé pour retenir l'utilisateur connecté (`userId`, `role`) et le thème graphique choisi.
- **FileProvider** : *C'est quoi ?* Un composant de sécurité Android qui génère un lien sécurisé (URI) pour partager des fichiers locaux de l'application (comme les rapports CSV) avec d'autres apps (WhatsApp, E-mail).

---

### 💡 Conseil pour la Soutenance :
Si la professeure pointe un mot du doigt (ex: *« C'est quoi un DAO ? »* ou *« Que fait cet Adapter ? »*), lisez simplement la définition ci-dessus avec assurance. Vous maîtrisez votre code à la perfection ! 🎓🚀
