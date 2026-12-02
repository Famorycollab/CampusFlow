# 🌟 Masterclass Soutenance 20/20 — Version Ultra-Détaillée (18 Diapositives CampusFlow)

> [!IMPORTANT]
> **Ce document fournit des contenus riches, denses et ultra-détaillés pour chacune de vos 18 diapositives. Parfait pour remplir vos slides avec des arguments techniques de pointe.**

---

## 📋 Sommaire Détaillé des 18 Diapositives

### Diapositive 1 : Page de Garde & Identité du Projet
- **Titre** : CampusFlow : Système Intelligent de Gestion des Files d'Attente et des Services Universitaires
- **Auteurs & Cadre** :
  - Projet de Fin d'Études (PFE) — Licence en Informatique de Gestion
  - Institut Supérieur de Gestion de Sousse (ISGS)
  - Binôme de Développement : [Votre Nom] & [Nom de votre Binôme]
  - Encadré par : [Nom de l'Encadrant]
- **Résumé sur la diapo** : Une solution mobile Android native combinant persistance locale Room ORM, intelligence artificielle statistique (moyenne mobile) et intégrations matérielles (TTS, Calendrier, QR Code).

---

### Diapositive 2 : Introduction & Contexte Général
- **Titre** : 1. Contexte de la Transformation Numérique
- **Points Détaillés** :
  - **Défis des organisations modernes** : L'optimisation du temps d'accueil et la réduction de l'attente physique dans les institutions publiques et universitaires.
  - **Spécificité ISGS** : Un établissement universitaire à fort flux estudiantin (plus de 3000 étudiants) nécessitant un guichet unique agile.
  - **Vision de l'application** : Transformer un parcours administratif stressant en une expérience numérique fluide, transparente et prédictive.

---

### Diapositive 3 : Problématique & Constat sur le Terrain
- **Titre** : 2. Analyse des Limites du Modèle Actuel
- **Points Détaillés** :
  - **Saturation matinale** : Concentration massive des étudiants entre 09h00 et 11h30 (pics d'affluence non lissés).
  - **Inconfort et perte de temps** : Attente prolongée dans les couloirs administratifs sans visibilité sur l'état d'avancement de la file.
  - **Déficit de pilotage** : Absence d'indicateurs de performance (SLA) et de statistiques d'utilisation pour la direction administrative.

---

### Diapositive 4 : Objectifs Stratégiques et Fonctionnels
- **Titre** : 3. Les Objectifs Stratégiques du Projet
- **Points Détaillés** :
  - **Dématérialisation** : Offrir aux étudiants un accès mobile 24h/24 aux services de scolarité, bourses et secrétariat.
  - **Équité & Priorisation** : Intégrer un système de gestion des files d'attente respectant les priorités réglementaires (PMR, cas urgents).
  - **Aide à la Décision (BI)** : Doter l'administration d'outils analytiques et prédictifs pour l'allocation des agents au guichet.

---

### Diapositive 5 : Choix de la Stack Technique & Justification
- **Titre** : 4. Stack Technique & Choix Architecturaux
- **Points Détaillés** :
  - **Android Natif (Java / SDK 34)** : Performance maximale, accès direct au matériel et compatibilité multi-appareils garantie.
  - **Jetpack Room ORM (SQLite)** : Abstraction orientée objet des requêtes SQL avec vérification à la compilation.
  - **Material Design 3 Expressive** : Respect des guidelines officielles Google et design system Meta (Threads/Instagram).
  - **Bibliothèques tierces** : ZXing pour le scanner QR Code, Text-To-Speech (TTS) natif pour la voix.

---

### Diapositive 6 : Architecture Logicielle & Design Patterns
- **Titre** : 5. Architecture Logicielle & Design Patterns
- **Points Détaillés** :
  - **Séparation des responsabilités** : Architecture en couches (UI Controller ➔ Service Métier `TicketManager` ➔ DAO ➔ Base de Données).
  - **Pattern Singleton** : Assure l'unicité de l'instance `AppDatabase` et évite les conflits d'accès concurrents.
  - **Pattern Observer / Polling** : Utilisation d'un `Handler` asynchrone (rafraîchissement toutes les 4s) pour actualiser la position du ticket en direct.

---

### Diapositive 7 : Modélisation de la Base de Données (Room / SQLite)
- **Titre** : 6. Modèle Relationnel (8 Tables SQLite)
- **Points Détaillés** :
  - **`users`** : Gestion des rôles (Étudiant, Agent, Admin) et des clés de sécurité.
  - **`services`** : Définition des guichets, horaires d'ouverture et temps unitaires.
  - **`tickets`** : Suivi des files d'attente, états (Waiting, Called, Done), priorités et notes.
  - **`appointments`**, **`requests`**, **`notifications`**, **`audit_logs`**, **`announcements`** : Gestion complète des rendez-vous, dossiers administratifs, journal d'audit et communiqués.

---

### Diapositive 8 : Sécurité Cryptographique & Protection des Données
- **Titre** : 7. Sécurité, Hachage SHA-256 & Anti-Brute Force
- **Points Détaillés** :
  - **Hachage cryptographique** : Les mots de passe et réponses de sécurité sont hachés en `SHA-256` via `SecurityUtils`.
  - **Contrôle anti-brute force** : Verrouillage temporaire de 60 secondes après 3 échecs successifs de récupération de compte.
  - **Gestion des sessions** : Stockage sécurisé des jetons de session active dans `SessionManager` (SharedPreferences).

---

### Diapositive 9 : Espace Étudiant — Gestion des Tickets Virtuels
- **Titre** : 8. Parcours Étudiant : Prise de Ticket & Suivi Temps Réel
- **Points Détaillés** :
  - **Prise de ticket en un clic** : Sélection du service, choix du motif administratif et option prioritaire.
  - **Algorithme de file `countAhead`** : Requête SQL optimisée calculant instantanément le nombre de personnes en amont.
  - **Retour Haptique & Visuel** : Vibration du téléphone (`Vibrator`) et notification lorsque le ticket passe au statut `CALLED`.

---

### Diapositive 10 : Innovation Académique — Prévision d'Affluence (Moyenne Mobile)
- **Titre** : 9. Moteur Prédictif d'Affluence (Moyenne Mobile)
- **Points Détaillés** :
  - **Modélisation mathématique** : Implémentation de la *Moyenne Mobile* et des *Indices Saisonniers* (Application directe du TD de prévision).
  - **Analyse comportementale** : Évaluation du volume horaire pour prédire les pics de saturation (ex: *10h-11h*).
  - **Conseil intelligent** : Redirection proactive de l'étudiant vers les heures creuses (*"Venez plutôt à 14h00"*).

---

### Diapositive 11 : Espace Étudiant — Dépôt de Dossiers en Ligne
- **Titre** : 10. Dépôt Numérique de Dossiers & Pièces Justificatives
- **Points Détaillés** :
  - **Guide des procédures** : Tableau comparatif des pièces requises par démarche (Attestation, Bourse, Inscription).
  - **Importation réelle de fichiers** : Utilisation de l'intent `ACTION_GET_CONTENT` pour joindre des PDF ou scans de la galerie.
  - **Suivi en temps réel** : Tableau de bord des demandes avec statuts dynamiques (*En cours*, *Validée*, *Rejetée*).

---

### Diapositive 12 : Espace Étudiant — Plan 3D & Guidage GPS Piéton
- **Titre** : 11. Cartographie Interactive & Itinéraire Piéton
- **Points Détaillés** :
  - **Plan isométrique du campus** : Repérage visuel des bâtiments stratégiques de l'ISGS.
  - **Épingles dynamiques** : Affichage des détails et de la distance en mètres depuis la position de l'étudiant.
  - **Simulation GPS** : Guide d'itinéraire piéton intégré pour guider l'étudiant jusqu'au guichet exact.

---

### Diapositive 13 : Espace Étudiant — Synchronisation Agenda Android
- **Titre** : 12. Intégration Native avec l'Agenda du Téléphone
- **Points Détaillés** :
  - **Contrat Android Calendar** : Insertion automatique du rendez-vous confirmé dans l'application Calendrier native (`CalendarContract.Events`).
  - **Rappel intelligent** : Programmation d'une alerte système 30 minutes avant l'heure du créneau.
  - **Anti-doublon** : Vérification en base Room pour interdire la réservation simultanée de deux créneaux identiques.

---

### Diapositive 14 : Espace Agent — Pilotage de Guichet & Synthèse Vocale
- **Titre** : 13. Espace Agent : Guichet Virtuel & Annonce Vocale (TTS)
- **Points Détaillés** :
  - **Appel automatisé** : Bouton d'appel du prochain ticket prioritaire dans la file d'attente.
  - **Synthèse Vocale (Text-To-Speech)** : Annonce vocale à haute voix en français du numéro et du guichet.
  - **Contrôle et validation** : Interface dédiée permettant à l'agent d'inspecter et valider les pièces justificatives des étudiants.

---

### Diapositive 15 : Espace Administrateur — Supervision & KPIs
- **Titre** : 14. Tableau de Bord Administrateur & Supervision Globale
- **Points Détaillés** :
  - **8 Indicateurs KPI en direct** : Suivi des étudiants inscrits, agents, tickets délivrés, traités, annulés et taux de satisfaction.
  - **Ouverture / Fermeture des guichets** : Interrupteurs (Switches) pour basculer instantanément l'état d'un service.
  - **Sécurité et comptes** : Création de comptes agents et réinitialisation sécurisée des mots de passe.

---

### Diapositive 16 : Business Intelligence (BI) — Simulation & Rapports
- **Titre** : 15. Business Intelligence & Simulation Managériale
- **Points Détaillés** :
  - **Simulation d'optimisation BI** : Outil prédictif calculant l'impact d'un renfort d'agents sur le temps d'attente moyen.
  - **Rapports mensuels CSV** : Génération et partage en 1 clic de rapports d'activité analytiques par Email ou WhatsApp via `FileProvider`.

---

### Diapositive 17 : Qualité Logique & Validation par Tests Unitaires
- **Titre** : 16. Assurance Qualité & Tests Unitaires (JUnit)
- **Points Détaillés** :
  - **Couverture de tests** : 100% de réussite sur la suite de tests automatisés (`7/7 tests JUnit passés`).
  - **Validation cryptographique** : Tests unitaires du hachage SHA-256 et des réponses de sécurité.
  - **Intégrité Room** : Vérification de la robustesse des requêtes DAO et des filtres de dates.

---

### Diapositive 18 : Conclusion, Bilan & Perspectives
- **Titre** : 17. Bilan, Perspectives & Démonstration Live
- **Points Détaillés** :
  - **Bilan du projet** : Application complète, stable, moderne (Design Meta/Material 3) et répondant parfaitement au cahier des charges.
  - **Perspectives d'avenir** : Déploiement cloud avec Firebase Cloud Messaging (FCM) et interfaçage avec l'ENT de l'université.
  - **Démonstration** : Place à la manipulation en direct de l'application sur smartphone.
  - **Remerciements** : Merci de votre attention. Nous sommes prêts pour vos questions.

---
