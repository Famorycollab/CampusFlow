# 🎓 CampusFlow — Système Intelligent de Gestion des Files d'Attente & Services Universitaires

![Android SDK](https://img.shields.io/badge/Android%20SDK-API%2034-0064E0?style=for-the-badge&logo=android&logoColor=white)
![Java/Kotlin](https://img.shields.io/badge/Language-Java%20%2F%20Android-007396?style=for-the-badge&logo=java&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-Clean%20%2B%20Room%20ORM-4285F4?style=for-the-badge)
![UI Design](https://img.shields.io/badge/UI--System-Material%203%20%2F%20Meta--Style-0064E0?style=for-the-badge)
![Build Status](https://img.shields.io/badge/Build-Passing%20100%25-10B981?style=for-the-badge)

**CampusFlow** est une application mobile Android native conçue pour digitaliser et optimiser la gestion des files d'attente, la réservation de rendez-vous et le dépôt en ligne de dossiers administratifs à l'**Institut Supérieur de Gestion de Sousse (ISGS)**.

---

## 🌟 Fonctionnalités Principales

### 👨‍🎓 1. Espace Étudiant
- 🎟️ **Tickets Virtuels en Temps Réel** : Prise de ticket à distance, calcul du temps d'attente estimé, suivi dynamique de position et annulation avec option d'annulation temporaire (*Undo*).
- 🔊 **Annonce Vocale au Guichet** : Synthèse vocale Android (*Text-To-Speech*) appelant les tickets à haute voix lors de la convocation par l'agent.
- 📈 **Prévision d'Affluence par Moyenne Mobile** : Moteur prédictif basé sur l'algorithme des moyennes mobiles (*TD de prévision ISGS*) conseillant les meilleures heures de visite.
- 📄 **Dépôt & Suivi de Dossiers en Ligne** : Sélecteur de fichiers natif (*PDF / Scans / Images*) pour soumettre des pièces justificatives et suivre le traitement en direct (*En cours*, *Validée*, *Rejetée*).
- 🗺️ **Plan Interactif du Campus & GPS Piéton** : Carte isométrique 3D du campus ISGS avec repères cliquables et guidage d'itinéraire piéton.
- 📅 **Synchronisation Agenda Native** : Réservation de rendez-vous synchronisée avec l'Agenda natif Android (`CalendarContract.Events`) et rappel 30 min avant.
- 🪪 **Carte Étudiante Numérique** : Carte d'étudiant avec QR Code d'identification matriciel ZXing.

### 👮 2. Espace Agent de Guichet
- 📞 **Appel du Ticket Suivant** : Convocation automatique du prochain ticket prioritaire avec déclenchement simultané de la synthèse vocale et d'une notification push.
- 📂 **Vérification & Validation de Dossiers** : Inspection des pièces justificatives des étudiants avec option d'import/export de fichiers.
- 📊 **Compteurs KPI en Direct** : Suivi des statistiques de la journée (*Nombre d'étudiants en attente*, *Tickets traités*).

### 📊 3. Espace Administrateur & Décisionnel (BI)
- 📊 **Tableau de Bord & KPIs** : Supervision du taux de service (SLA), temps moyen de traitement, taux d'annulation et score de satisfaction (1 à 5 étoiles).
- ⚙️ **Gestion des Guichets & Agents** : Création de services, modification des horaires, génération de QR Codes et réinitialisation sécurisée des mots de passe.
- 📄 **Exportation de Rapports CSV** : Génération et partage en 1 clic de rapports d'activité mensuels par Mail ou WhatsApp via `FileProvider`.

---

## 🛠️ Architecture Logicielle & Stack Technique

- **Langage** : Java (Android SDK API 34)
- **Base de Données** : Jetpack Room ORM (SQLite `campusflow.db` - Version 12)
- **Design System** : Material Design 3 Expressive & Meta Design Language (Threads / Instagram palette)
- **Composants Clés** :
  - `RoomDatabase` (Pattern Singleton)
  - `BottomNavigationView` & `FragmentManager` (Transistions de Fragments)
  - `TextToSpeech` (API Vocale Android)
  - `FileProvider` (Partage sécurisé de fichiers CSV/Rapports)
  - `ZXing` (BarcodeEncoder / Camera Scanner QR Code)
- **Sécurité** : Hachage des mots de passe en `SHA-256` avec sel et protection anti force-brute.

---

## 🔑 Comptes de Démonstration

| Rôle | Email | Mot de passe | Description |
| :--- | :--- | :--- | :--- |
| **👨‍🎓 Étudiant** | `etudiant@isgs.tn` | `123456` | Espace étudiant complet (ou bouton *Continuer avec Google*) |
| **👮 Agent** | `agent@isgs.tn` | `agent123` | Espace guichet et appel vocal de la file |
| **📊 Admin** | `admin@isgs.tn` | `admin123` | Supervision globale, BI et exports CSV |

---

## 💻 Installation & Exécution

### Prérequis :
- Android Studio Jellyfish / Koala (ou version ultérieure)
- JDK 17
- Appareil Android ou Émulateur (API 24+)

### Étapes :
```bash
# 1. Cloner le dépôt Git
git clone https://github.com/votre-compte/CampusFlow.git

# 2. Ouvrir le projet dans Android Studio
# File -> Open -> Sélectionner le dossier CampusFlow

# 3. Assembler le projet avec Gradle
./gradlew assembleDebug

# 4. Exécuter les tests unitaires
./gradlew testDebugUnitTest
```

---

## 📜 Licence

Ce projet est sous licence MIT - voir le fichier [LICENSE](LICENSE) pour plus de détails.

---

*Développé pour l'Institut Supérieur de Gestion de Sousse (ISGS).* 🎓🚀
