# 🌟 Masterclass Soutenance 20/20 : Diapositive par Diapositive (CampusFlow ISGS Sousse)

> [!IMPORTANT]
> **Ce document est votre script et plan de présentation PowerPoint ultime. Chaque diapositive est pensée pour impressionner le jury par sa structure professionnelle, son vocabulaire technique rigoureux et son design visuel.**

---

## 🎨 Consignes de Design pour vos Slides PowerPoint :
- **Police** : Inter, Roboto ou Montserrat (Modern Sans-Serif).
- **Couleurs** : Fond Blanc épuré (`#FFFFFF`) ou Gris très clair (`#F8FAFC`), Titres en Bleu Nuit/Indigo (`#0F172A`), Accents en Bleu Électrique (`#0B5BE6`) et Vert Émeraude (`#10B981`).
- **Style** : Épuré, minimaliste (style Apple / Meta), puces courtes, graphiques visuels et captures d'écran de l'application.

---

## 📊 Structure des 10 Diapositive de la Présentation

### 📌 Diapositive 1 : Page de Garde (Titre & Identité)
* **Visuel suggéré** : Logo officiel CampusFlow + Photo de l'ISGS Sousse en arrière-plan flouté.
* **Titre Principal** : **CampusFlow**
* **Sous-titre** : Système Intelligent de Gestion des Files d'Attente et des Services Universitaires
* **Texte / Présentateurs** :
  - Présenté par : [Votre Nom & Nom de votre Binôme]
  - Encadré par : [Nom du Professeur / Encadrant]
  - Institution : Institut Supérieur de Gestion de Sousse (ISGS) — Licence en Informatique de Gestion
* **Ce que vous dites à l'oral** :
  > *« Bonjour Monsieur/Madame les membres du jury. Nous sommes ravis de vous présenter aujourd'hui **CampusFlow**, une application mobile Android native conçue pour révolutionner l'accueil, l'orientation et la gestion des files d'attente au sein de notre institut, l'ISGS de Sousse. »*

---

### 📌 Diapositive 2 : Problématique & Contexte
* **Visuel suggéré** : Icônes illustrant l'attente physique aux guichets, la perte de temps et la saturation administrative.
* **Points Clés (Puces)** :
  - **Symptôme** : Longues files d'attente physiques aux guichets de scolarité et de bourses.
  - **Conséquence** : Perte de temps considérable pour les étudiants, stress administratif et engorgement des services aux heures de pointe.
  - **Manque de visibilité** : Absence d'outils numériques de prévision d'affluence et de prise de ticket à distance.
* **Ce que vous dites à l'oral** :
  > *« Le constat quotidien à l'université est simple : des files d'attente interminables devant la scolarité, des étudiants qui se déplacent pour rien, et une administration sous pression. Notre problématique était donc de concevoir une solution mobile complète pour dématérialiser ce parcours. »*

---

### 📌 Diapositive 3 : Objectifs & Proposition de Valeur
* **Visuel suggéré** : Schéma en 3 piliers (Étudiant, Agent, Administration).
* **Points Clés (Puces)** :
  - **Dématérialisation totale** : Prise de ticket virtuel et réservation de rendez-vous depuis le smartphone.
  - **Optimisation Agent** : Outils de pilotage de file et d'appel vocal automatisé.
  - **Pilotage Décisionnel (BI)** : Tableaux de bord administratifs pour l'allocation optimale des ressources humaines.
* **Ce que vous dites à l'oral** :
  > *« Notre objectif avec CampusFlow n'est pas seulement de créer une application de tickets, mais un véritable écosystème intelligent qui connecte l'étudiant, l'agent de guichet et l'administrateur en temps réel. »*

---

### 📌 Diapositive 4 : Architecture Logicielle & Stack Technique
* **Visuel suggéré** : Schéma d'architecture en couches (UI ➔ Business Logic ➔ Room ORM ➔ SQLite).
* **Points Clés (Puces)** :
  - **Plateforme** : Android Native (Java / Android SDK API 34).
  - **Base de Données** : Jetpack Room ORM (SQLite local - Pattern Singleton).
  - **Design System** : Material Design 3 Expressive & Meta Design Language.
  - **Intégrations Natives** : Synthèse vocale Text-To-Speech (TTS), Agenda Android (`CalendarContract`), Caméra QR Code (ZXing).
* **Ce que vous dites à l'oral** :
  > *« Côté technique, nous avons respecté les standards stricts de Google. L'application repose sur une architecture propre avec Jetpack Room pour la persistance locale, garantissant rapidité et fonctionnement hors-ligne. »*

---

### 📌 Diapositive 5 : Fonctionnalités Clés — Espace Étudiant
* **Visuel suggéré** : Capture d'écran du Dashboard Accueil et de l'onglet Suivi de Ticket.
* **Points Clés (Puces)** :
  - **Ticket virtuel en direct** : Suivi de position, temps estimé et barre de progression.
  - **Sécurité et Annulation** : Option d'annulation avec Snackbar Undo et partage de ticket.
  - **Carte Étudiante Numérique** : Badge étudiant avec QR Code d'identification.
* **Ce que vous dites à l'oral** :
  > *« Pour l'étudiant, l'application offre un tableau de bord intuitif. L'étudiant prend son ticket, visualise sa position exacte dans la file en temps réel grâce à un rafraîchissement asynchrone, et reçoit des alertes push et haptiques quand son tour arrive. »*

---

### 📌 Diapositive 6 : Innovation — Prévision d'Affluence (Moyenne Mobile)
* **Visuel suggéré** : Capture d'écran d'un conseil d'affluence avec le texte de la moyenne mobile.
* **Points Clés (Puces)** :
  - **Application académique** : Utilisation des modèles de *Moyenne Mobile* et *Indices Saisonniers* vus en TD de prévision.
  - **Aide à la décision** : Analyse du volume historique pour prédire les pics d'affluence (ex: *"Forte affluence à 10h, venez à 14h"*).
* **Ce que vous dites à l'oral** :
  > *« C'est le point fort académique de notre projet : nous avons intégré notre cours de prévision statistique en calculant des moyennes mobiles sur l'historique des tickets pour conseiller aux étudiants les heures creuses, lissant ainsi l'affluence sur le campus. »*

---

### 📌 Diapositive 7 : Fonctionnalités Clés — Espace Agent & Synthèse Vocale
* **Visuel suggéré** : Capture d'écran de l'Espace Agent avec le bouton vert d'appel et les KPI.
* **Points Clés (Puces)** :
  - **Appel automatisé** : Bouton « Appeler le prochain » avec gestion des priorités (PMR).
  - **Synthèse Vocale (TTS)** : Annonce vocale à haute voix en français (*"Ticket A-25, guichet Scolarité"*).
  - **Vérification de dossiers** : Inspection des pièces justificatives et validation en direct.
* **Ce que vous dites à l'oral** :
  > *« Pour l'agent de guichet, l'interface a été conçue pour être ultra-rapide. Un clic sur 'Appeler le prochain' clôture le ticket en cours, appelle le suivant, et prononce vocalement le numéro via la synthèse vocale du téléphone. »*

---

### 📌 Diapositive 8 : Fonctionnalités Clés — Administration & Business Intelligence (BI)
* **Visuel suggéré** : Capture d'écran du Tableau de bord Admin et des graphiques d'activité.
* **Points Clés (Puces)** :
  - **KPIs globaux** : Suivi du taux de service (SLA), temps moyen et satisfaction.
  - **Simulation Managériale BI** : Outil de simulation d'impact en cas d'ajout d'agents.
  - **Exportation CSV** : Génération et partage par mail/WhatsApp du rapport mensuel via `FileProvider`.
* **Ce que vous dites à l'oral** :
  > *« Pour l'administration, CampusFlow propose un tableau de bord décisionnel complet. L'administrateur peut superviser les flux, simuler l'impact d'un renfort d'agents sur les temps d'attente, et exporter des rapports CSV en un clic. »*

---

### 📌 Diapositive 9 : Sécurité, Fiabilité & Tests
* **Visuel suggéré** : Icônes de cadenas, bouclier et icône de validation de tests verts.
* **Points Clés (Puces)** :
  - **Hachage cryptographique** : Mots de passe sécurisés en `SHA-256` avec protection contre la force brute.
  - **Couverture de tests** : 100% des tests unitaires validés (`7/7 tests JUnit réussis`).
  - **Intégrité Room** : Gestion robuste des migrations de schémas SQLite.
* **Ce que vous dites à l'oral** :
  > *« La sécurité n'a pas été négligée : les mots de passe sont hachés en SHA-256, un système anti-brute force protège la récupération de compte, et l'application dispose d'une suite de tests unitaires validés à 100%. »*

---

### 📌 Diapositive 10 : Conclusion & Perspectives
* **Visuel suggéré** : Image du campus ISGS Sousse + QR Code de téléchargement de l'application / Remerciements.
* **Points Clés (Puces)** :
  - **Bilan** : Application complète, stable, moderne et opérationnelle.
  - **Perspectives** : Déploiement réel sur le campus de l'ISGS Sousse et notification push cloud (Firebase).
  - **Remerciements** : Merci pour votre attention. Nous sommes à votre entière disposition pour vos questions et pour la démonstration live.
* **Ce que vous dites à l'oral** :
  > *« En conclusion, CampusFlow apporte une réponse concrète, élégante et techniquement rigoureuse aux défis d'accueil de notre institut. Nous vous remercions pour votre attention, et nous sommes prêts à vous faire une démonstration en direct de l'application. »*

---
