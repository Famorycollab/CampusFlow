# 📊 Script de Présentation Officiel en 15 Diapositive (Soutenance PFE)

> [!IMPORTANT]
> **Ce document est votre conducteur pour la présentation PowerPoint de 15 slides. Il indique le titre de chaque diapositive et ce que vous et votre binôme devez dire à l'oral.**

---

### Slide 1 : Titre & Introduction
- **Titre à l'écran** : CampusFlow — Plateforme Intelligente de Gestion des Flux & Guichets Universitaires (ISGS Sousse).
- **Ce qu'il faut dire** : *"Bonjour Madame la professeure, bonjour les membres du jury. Nous avons le plaisir de vous présenter CampusFlow, notre application mobile Android dédiée à la dématérialisation des services administratifs et des files d'attente de l'ISGS."*

### Slide 2 : Problématique & Contexte
- **Titre à l'écran** : Les Défis de la Gestion Administrative Traditionnelle.
- **Ce qu'il faut dire** : *"Actuellement, les étudiants de l'ISGS font face à des files d'attente physiques interminables devant la scolarité, les bourses et la bibliothèque, entraînant une perte de temps considérable et un engorgement des guichets."*

### Slide 3 : Objectifs du Projet
- **Titre à l'écran** : Objectifs de CampusFlow.
- **Ce qu'il faut dire** : *"Notre objectif est triple : éliminer l'attente physique grâce aux tickets virtuels, fluidifier le travail des agents de guichet avec un système d'appel intelligent, et offrir aux administrateurs des outils d'analyse (BI) en temps réel."*

### Slide 4 : Architecture Logicielle (Clean Architecture)
- **Titre à l'écran** : Choix Technologiques & Architecture.
- **Ce qu'il faut dire** : *"Nous avons développé l'application en natif Java sous Android Studio, en adoptant une architecture Single-Activity pilotée par des Fragments, garantissant une navigation fluide et performante."*

### Slide 5 : Modélisation de la Base de Données (SQLite & Room)
- **Titre à l'écran** : Persistance des Données (Room ORM & SQLite Natif).
- **Ce qu'il faut dire** : *"L'application repose sur une base de données locale Room (9 tables relationnelles : users, services, tickets, appointments, requests...), complétée par la classe native `DatabaseHelper` conforme au cours sur SQLite."*

### Slide 6 : Fonctionnalité Clé — Le Ticket Virtuel & Suivi en Direct
- **Titre à l'écran** : Files d'Attente Virtuelles.
- **Ce qu'il faut dire** : *"L'étudiant choisit son guichet, prend un ticket virtuel depuis chez lui, et suit sa position exacte en temps réel (roue circulaire géante, nombre de personnes et temps estimé)."*

### Slide 7 : Innovation Majeure — L'Assistant IA CampusBot & Synthèse Vocale
- **Titre à l'écran** : Multimodalité & Intelligence Artificielle.
- **Ce qu'il faut dire** : *"CampusFlow intègre deux innovations majeures : un Chatbot IA conversationnel (CampusBot) pour renseigner l'étudiant 24h/24, et une synthèse vocale (Text-To-Speech) qui annonce les numéros de tickets à haute voix aux guichets."*

### Slide 8 : Prise de Rendez-vous & Synchronisation Agenda
- **Titre à l'écran** : Gestion des Rendez-vous & Agenda Android.
- **Ce qu'il faut dire** : *"L'étudiant peut planifier un rendez-vous avec un service. Le système synchronise automatiquement le créneau dans l'Agenda natif du téléphone avec un rappel programmé 30 minutes avant."*

### Slide 9 : Dépôt Numérique de Dossiers Administratifs
- **Titre à l'écran** : Dématérialisation des Démarches.
- **Ce qu'il faut dire** : *"L'étudiant peut déposer ses pièces justificatives (PDF/Scans) directement depuis son smartphone, suivre l'avancement de son dossier en direct, et célébrer sa validation grâce à notre module de confettis interactifs."*

### Slide 10 : Espace Agent — Gestion de Guichet en Temps Réel
- **Titre à l'écran** : Espace Agent de Guichet.
- **Ce qu'il faut dire** : *"Pour l'agent, l'application offre un tableau de bord épuré permettant d'appeler le prochain étudiant, de valider les dossiers transmis et de suivre la productivité quotidienne."*

### Slide 11 : Espace Administrateur — Business Intelligence & KPIs
- **Titre à l'écran** : Supervision Admin & Tableaux de Bord BI.
- **Ce qu'il faut dire** : *"L'administrateur dispose d'une vision globale grâce à 8 cartes KPI analytiques, un simulateur d'affluence (Business Intelligence), et la possibilité d'exporter des rapports mensuels au format CSV."*

### Slide 12 : Sécurité & Performance (Offline-First)
- **Titre à l'écran** : Sécurité, Hachage SHA-256 & Mode Hors-Ligne.
- **Ce qu'il faut dire** : *"Côté sécurité, les mots de passe sont hachés en SHA-256 avec protection anti-brute force. L'architecture Offline-First garantit un fonctionnement instantané même sans connexion Wi-Fi sur le campus."*

### Slide 13 : Démonstration en Direct (Scénario des 3 Minutes)
- **Titre à l'écran** : Démonstration Pratique.
- **Ce qu'il faut dire** : *"Nous allons maintenant vous faire une démonstration en direct : de la prise de ticket avec effet sonore et vocal, jusqu'à la synchronisation dans l'agenda du téléphone et l'inspection de la base SQLite."*

### Slide 14 : Perspectives & Évolutions Futures
- **Titre à l'écran** : Perspectives d'Évolution.
- **Ce qu'il faut dire** : *"Pour l'avenir, nous envisageons d'intégrer des notifications push cloud distantes via Firebase Cloud Messaging et une passerelle de paiement en ligne pour les frais d'inscription."*

### Slide 15 : Conclusion & Remerciements
- **Titre à l'écran** : Conclusion.
- **Ce qu'il faut dire** : *"CampusFlow démontre comment une application mobile native bien pensée peut transformer radicalement l'expérience universitaire. Nous vous remercions de votre attention et sommes à votre entière disposition pour vos questions."*
