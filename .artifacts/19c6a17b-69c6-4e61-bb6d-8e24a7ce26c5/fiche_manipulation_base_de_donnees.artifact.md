# 📑 Fiche Aide-Mémoire : Manipulations en Direct devant la Professeure (SQLite & Room)

> [!IMPORTANT]
> **Ce guide contient les étapes exactes et le code à taper si votre professeure vous demande, pendant la soutenance, de créer une table, d'ajouter, de modifier ou de supprimer un utilisateur.**

---

## 📍 CAS 1 : Méthode NATIVE du Cours (`DatabaseHelper.java`)

### A. Créer une nouvelle table en direct (Ex: Table `Club`)

Ouvrez `DatabaseHelper.java` et ajoutez dans la méthode `onCreate(SQLiteDatabase db)` :

```java
// 1. Déclarer le nom de la table et des colonnes en constantes
public static final String TABLE_CLUB = "Club";
public static final String COL_CLUB_ID = "id";
public static final String COL_CLUB_NOM = "nom";

// 2. Dans la méthode onCreate(), ajouter la requête SQL :
String queryClub = "CREATE TABLE " + TABLE_CLUB + " (" +
        COL_CLUB_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COL_CLUB_NOM + " TEXT)";

db.execSQL(queryClub);
```

---

### B. Ajouter un enregistrement (`INSERT`)

```java
public boolean ajouterClub(String nomClub) {
    SQLiteDatabase db = this.getWritableDatabase(); // 1. Ouvrir la base en écriture
    ContentValues values = new ContentValues();     // 2. Préparer les valeurs
    values.put("nom", nomClub);

    long resultat = db.insert("Club", null, values); // 3. Exécuter l'insertion
    return resultat != -1;
}
```

---

### C. Modifier un enregistrement (`UPDATE`)

```java
public boolean modifierClub(int id, String nouveauNom) {
    SQLiteDatabase db = this.getWritableDatabase();
    ContentValues values = new ContentValues();
    values.put("nom", nouveauNom);

    // 4. Exécuter l'UPDATE avec la clause WHERE
    int rows = db.update("Club", values, "id = ?", new String[]{String.valueOf(id)});
    return rows > 0;
}
```

---

### D. Supprimer un enregistrement (`DELETE`)

```java
public boolean supprimerClub(int id) {
    SQLiteDatabase db = this.getWritableDatabase();
    // 5. Exécuter le DELETE avec la clause WHERE
    int rows = db.delete("Club", "id = ?", new String[]{String.valueOf(id)});
    return rows > 0;
}
```

---

## 📍 CAS 2 : Méthode ROOM d'Android Jetpack (Base Applicative)

### A. Créer une nouvelle table / entité (Ex: `Enseignant.java`)

1. Créez un nouveau fichier `Enseignant.java` dans le dossier `model` :

```java
package com.example.campusflow.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "enseignants")
public class Enseignant {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String nom;
    public String matiere;

    public Enseignant(String nom, String matiere) {
        this.nom = nom;
        this.matiere = matiere;
    }
}
```

2. Ajoutez la classe dans `AppDatabase.java` au niveau de la liste `@Database` :

```java
@Database(entities = {User.class, CampusService.class, Ticket.class, Enseignant.class}, version = 14, exportSchema = false)
```

---

### B. Ajouter un Utilisateur (`INSERT` avec Room)

Dans n'importe quelle activité ou fragment (ex: `AdminActivity.java`) :

```java
// 1. Récupérer la base et le DAO
AppDatabase db = AppDatabase.getInstance(context);

// 2. Créer l'objet utilisateur
User nouveau = new User("Ahmed Ben Ali", "ahmed@isgs.tn", SecurityUtils.hash("123456"), Constants.ROLE_STUDENT, 0);

// 3. Exécuter l'insertion en base
db.userDao().insert(nouveau);
```

---

### C. Modifier un Utilisateur (`UPDATE` avec Room)

```java
AppDatabase db = AppDatabase.getInstance(context);

// 1. Récupérer l'utilisateur existant
User user = db.userDao().findByEmail("ahmed@isgs.tn");
if (user != null) {
    user.fullName = "Ahmed Ben Ali (Modifié)"; // 2. Modifier la propriété
    db.userDao().update(user);                 // 3. Exécuter la mise à jour SQL
}
```

---

### D. Supprimer un Utilisateur (`DELETE` avec Room)

```java
AppDatabase db = AppDatabase.getInstance(context);
User user = db.userDao().findByEmail("ahmed@isgs.tn");
if (user != null) {
    db.userDao().delete(user); // Exécute DELETE FROM users WHERE id = ?
}
```

---

## 💬 Discours Explicatif pour l'Oral

> *« Madame la professeure, si nous devons ajouter une table en méthode native du cours, nous déclarons la requête `CREATE TABLE` dans `DatabaseHelper.onCreate()` et exécutons `db.execSQL()`. Pour ajouter, modifier ou supprimer des lignes, nous préparons un objet `ContentValues` et appelons `db.insert()`, `db.update()` ou `db.delete()`.*
>
> *Si nous sommes dans le framework Android Jetpack Room, il nous suffit de créer la classe modèle avec l'annotation `@Entity`, et d'appeler les méthodes annotées `@Insert`, `@Update` ou `@Delete` du DAO correspondant. »*
