# 📄 Documentation Technique Intégrale de Tous les Fichiers XML (CampusFlow)

> [!IMPORTANT]
> **Ce document répertorie et explique le rôle de chaque catégorie de fichiers XML dans le projet CampusFlow (Layouts, Styles, Valeurs, Drawables et Animations).**

---

## 📐 1. Les Fichiers de Mise en Page (`res/layout/`)

Les fichiers XML de layout définissent la structure visuelle et l'interface utilisateur (UI) de chaque écran et composant.

### A. Les Activités (Activities - Écrans Plein Écran)
- **`activity_splash.xml`** : Écran de démarrage avec logo mortier, slogan et bouton `Commencer →`.
- **`activity_login.xml`** : Écran de connexion avec en-tête vague bleue et champs de saisie.
- **`activity_register.xml`** : Écran d'inscription avec validation de mot de passe en temps réel.
- **`activity_forgot_password.xml`** : Récupération de compte en 2 étapes avec question secrète.
- **`activity_main.xml`** : Conteneur principal de l'espace étudiant avec la barre de navigation du bas (`BottomNavigationView`).
- **`activity_agent.xml`** : Tableau de bord de l'agent de guichet avec le compteur de file et le bouton d'appel TTS.
- **`activity_admin.xml`** : Tableau de bord administrateur avec supervision globale et cartes KPI.
- **`activity_campus_bot.xml`** : Interface de discussion du Chatbot IA (CampusBot).
- **`activity_book_appointment.xml`** : Calendrier mensuel interactif et grille de puces horaires.
- **`activity_take_ticket.xml`** : Écran de prise de ticket avec sélection de motif, priorité PMR et scan QR Code.
- **`activity_document_assistant.xml`** : Gestion des demandes administratives (Mes demandes) avec onglets et import de fichiers.
- **`activity_notifications.xml`** : Centre des notifications et alertes push.
- **`activity_student_badge.xml`** : Carte étudiante numérique avec QR Code d'identification.
- **`activity_campus_map.xml`** : Plan interactif 3D du campus ISGS.
- **`activity_stats.xml`** : Écran de statistiques détaillées et export CSV.
- **`activity_bi_dashboard.xml`** : Dashboard décisionnel Business Intelligence & simulation d'affluence.
- **`activity_edit_profile.xml`** : Modification du profil utilisateur et avatar.
- **`activity_history.xml`** : Historique complet des tickets passés de l'étudiant.
- **`activity_help.xml`** : Centre d'aide, FAQ et sélecteur de thèmes/langue.

### B. Les Fragments (Sous-onglets de `MainActivity`)
- **`fragment_home.xml`** : Écran d'accueil avec avatar Bixbi, carte ticket actif, tuiles d'actions rapides et bannière CampusBot.
- **`fragment_ticket.xml`** : Suivi du ticket en direct avec roue circulaire géante (**A-025**) et timeline d'étapes.
- **`fragment_appointments.xml`** : Liste des rendez-vous confirmés.
- **`fragment_services.xml`** : Catalogue des guichets universitaires avec recherche en temps réel.
- **`fragment_profile.xml`** : Espace profil et menu de démonstration 1-clic pour la soutenance.
- **`fragment_campus_map.xml`** : Vue fragment de la carte du campus.

### C. Les Éléments de Liste & Boîtes de Dialogue (Items & Dialogs)
- **`item_ticket.xml`**, **`item_appointment.xml`**, **`item_service.xml`**, **`item_notification.xml`**, **`item_history.xml`**, **`item_service_grid.xml`** : Modèles visuels (layouts) utilisés par les RecyclerViews pour afficher chaque ligne de liste.
- **`view_stat.xml`** : Carte KPI individuelle utilisée dans les grilles statistiques.
- **`dialog_service.xml`**, **`dialog_agent.xml`** : Formulaires modaux d'ajout/modification de services et d'agents par l'administrateur.

---

## 🎨 2. Les Fichiers de Styles & Valeurs (`res/values/`)

- **`colors.xml`** : Définit la palette de couleurs de l'application (bleu principal `@color/blue_primary`, gris de fond `@color/surface_bg`, rouge alerte `@color/red_alert`, vert émeraude `@color/green_ok`).
- **`strings.xml`** : Contient toutes les chaînes de caractères textuelles affichées dans l'application.
- **`styles.xml`** & **`styles_cf.xml`** : Définissent les styles globaux Material Design 3 pour les boutons (`Widget.CampusFlow.Button`), les cartes (`Widget.CampusFlow.Card` avec coins arrondis `26dp` et ombres `4dp`), les champs de saisie et les titres.
- **`themes.xml`** : Configure le thème principal de l'application et la barre d'état.
- **`values-night/themes.xml`** : Configure le Thème Sombre (Dark Mode) avec fond Slate sombre (`#0F172A`) et surfaces épurées (`#1E293B`).

---

## 🖼️ 3. Les Fichiers Graphiques Vectoriels & Formes (`res/drawable/`)

- **`img_agent_bg.xml`** & **`img_admin_bg.xml`** : Arrière-plans d'en-tête combinant la photo du campus ISGS et un filtre de surimpression sombre.
- **`bg_circle.xml`** : Forme de cercle parfaite pour les icônes et avatars.
- **`bg_badge.xml`** : Forme de pilule pour les badges de statut colorés.
- **`bg_header_gradient.xml`** : Dégradé bleu royal pour les bannières d'en-tête.
- **`bg_luxurious_card.xml`** : Style de carte luxueuse avec bordure fine et coins arrondis `26dp`.
- **Icônes SVG (`ic_logo_campusflow.xml`, `ic_bell.xml`, `ic_ticket.xml`, `ic_calendar.xml`, `ic_school.xml`, `ic_assignment.xml`, etc.)** : Icônes vectorielles officielles intégrées.

---

## ⚡ 4. Les Fichiers d'Animation & Configuration (`res/anim/` & `res/xml/`)

- **`anim/item_fade_up.xml`** : Animation de fondu et de glissement vers le haut (Fade-In & Slide-Up) pour les éléments de liste.
- **`anim/layout_fade_up.xml`** : Animation de chargement en cascade (Layout Animation) pour les RecyclerViews.
- **`xml/file_paths.xml`** : Configuration de sécurité pour le partage de fichiers (`FileProvider`) lors de l'exportation des rapports CSV.
