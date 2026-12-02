# 📑 Cahier des Charges Professionnel & Imbattable — CampusFlow

> [!IMPORTANT]
> **Ce document représente le cahier des charges officiel, normé et ultra-professionnel de l'application CampusFlow. Il est rédigé selon les standards académiques les plus exigeants pour votre Projet de Fin d'Études (PFE).**

---

## 1. 🎯 Fiche d'Identité du Projet
- **Nom du Projet** : CampusFlow
- **Sujet** : Plateforme Intelligente de Gestion des Flux, des Guichets et des Services Universitaires
- **Établissement** : Institut Supérieur de Gestion de Sousse (ISGS Sousse)
- **Technologie** : Application Mobile Native Android (Java / XML / SQLite / Room ORM)
- **Cible** : Étudiants, Agents administratifs et Administrateurs de l'université

---

## 2. 📋 Introduction & Contexte Métier
La gestion administrative dans les établissements d'enseignement supérieur souffre traditionnellement de files d'attente physiques engorgées, d'une opacité des temps d'attente et d'un manque d'outils de pilotage pour l'administration.

**CampusFlow** répond à cette problématique en proposant un écosystème numérique complet, intelligent (*Intelligence Artificielle NLP*) et temps réel (*Offline-First Room*), éliminant l'attente physique et fluidifiant les démarches des étudiants.

---

## 3. 👥 Expression des Besoins Fonctionnels (User Stories)

### A. Espace Étudiant
- **US-01 (Authentification Sécurisée)** : L'étudiant peut s'inscrire, se connecter (hachage `SHA-256`) et récupérer son mot de passe via une question secrète.
- **US-02 (Prise de Ticket Virtuel)** : L'étudiant sélectionne un guichet, indique son motif de visite, coche éventuellement une priorité (PMR) et émet son ticket virtuel.
- **US-03 (Suivi en Temps Réel)** : L'étudiant visualise sa position exacte dans la file d'attente (roue circulaire, nombre de personnes en amont, temps estimé) avec vibration haptique à son tour.
- **US-04 (Réservation de Rendez-vous)** : L'étudiant réserve un créneau horaire avec synchronisation automatique dans l'Agenda natif du téléphone.
- **US-05 (Dépôt de Dossiers en Ligne)** : L'étudiant importe des pièces justificatives réelles (PDF/scans) et suit le traitement de sa demande.
- **US-06 (Assistant IA CampusBot)** : L'étudiant discute avec un Chatbot NLP pour obtenir des réponses instantanées sur les guichets et horaires.
- **US-07 (Badge Numérique & Fidélité)** : L'étudiant consulte sa carte d'étudiant QR Code et cumule des points Éco-Responsables (**CampusPoints**).

### B. Espace Agent de Guichet
- **US-08 (Gestion de File d'Attente)** : L'agent appelle le prochain étudiant en un clic avec annonce vocale parlée à haute voix (**Text-To-Speech**).
- **US-09 (Vérification de Dossiers)** : L'agent consulte les pièces justificatives transmises et valide ou rejette les demandes administratives.

### C. Espace Administrateur
- **US-10 (Supervision Globale & KPIs)** : L'administrateur consulte 8 cartes KPI analytiques et des histogrammes de volume de tickets.
- **US-11 (Simulation Business Intelligence)** : L'administrateur simule l'impact de l'ajout d'agents pour optimiser le temps d'attente.
- **US-12 (Exportation de Rapports CSV)** : L'administrateur génère et partage des rapports d'activité mensuels par E-mail ou WhatsApp via `FileProvider`.

---

## 🛠️ 4. Spécifications Techniques & Architecture

- **Architecture Logicielle** : *Single-Activity Architecture* pilotée par des *Fragments* (Navigation fluide et modulaire).
- **Persistance des Données** :
  - **Room ORM (9 tables)** : `users`, `services`, `tickets`, `appointments`, `requests`, `notifications`, `announcements`, `audit_logs`, `service_reviews`.
  - **SQLite Natif (`DatabaseHelper.java`)** : Table `Etudiant` conforme aux exigences pédagogiques du cours.
- **Sécurité** : Chiffrement SHA-256, protection anti-brute force, sandbox d'isolation des données (`campusflow.db`).
- **Ergonomie UI/UX** : Material Design 3 Expressive, cartes flottantes à coins arrondis (`26dp`), badges pastels à fort contraste (norme WCAG AA), et animations Canvas 60 FPS (`CelebrationDialog`).

---
