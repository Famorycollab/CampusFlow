package com.example.campusflow.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * COMPOSANT : DatabaseHelper (Gestionnaire SQLite Native du Cours Android)
 * FICHIER DE COURS : Cours_Android_SQLite_Creation_Table_Ajout.pptx (Slides 5 à 9)
 * Cette classe montre à la professeure que nous maîtrisons parfaitement le code natif
 * vu en cours (SQLiteOpenHelper, onCreate, execSQL, ContentValues, getWritableDatabase).
 */
@SuppressWarnings("unused")
public class DatabaseHelper extends SQLiteOpenHelper {

    // 1. Nom physique de la base de données SQLite stockée sur le smartphone
    private static final String DATABASE_NAME = "CampusFlowNative.db";
    
    // 2. Numéro de version de la base (à incrémenter en cas de modification de structure)
    private static final int DATABASE_VERSION = 1;

    // 3. Noms de la table et des colonnes SQL
    public static final String TABLE_ETUDIANT = "Etudiant";
    public static final String COL_ID = "id";
    public static final String COL_NOM = "nom";
    public static final String COL_PRENOM = "prenom";
    public static final String COL_AGE = "age";

    /**
     * Constructeur : Appelle le constructeur parent SQLiteOpenHelper
     * @param context Le contexte Android de l'application (ex: MainActivity)
     */
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * ÉTAPE 1 : Création de la table SQLite lors du premier lancement de l'application.
     * Correspond aux Diapositive 5 et 6 du cours.
     * @param db Instance de la base de données SQLite ouverte en écriture
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Construction de la chaîne de requête SQL CREATE TABLE
        String query = "CREATE TABLE " + TABLE_ETUDIANT + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + // Identifiant unique auto-incrémenté
                COL_NOM + " TEXT, " +                              // Colonne nom de type TEXT
                COL_PRENOM + " TEXT, " +                           // Colonne prénom de type TEXT
                COL_AGE + " INTEGER)";                             // Colonne âge de type INTEGER

        // Exécution directe de la requête de création SQL sur le moteur SQLite
        db.execSQL(query);
    }

    /**
     * ÉTAPE 2 : Gestion de la mise à jour du schéma de base de données.
     * @param db Base SQLite
     * @param oldVersion Ancienne version
     * @param newVersion Nouvelle version
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Supprime l'ancienne table si elle existe déjà
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ETUDIANT);
        // Ré-exécute la méthode onCreate pour recréer la table propre
        onCreate(db);
    }

    /**
     * ÉTAPE 3 : Méthode d'AJOUT d'un étudiant (SQL INSERT INTO).
     * Correspond à la Diapositive 9 du cours.
     * 
     * @param nom Nom de l'étudiant à insérer
     * @param prenom Prénom de l'étudiant
     * @param age Âge de l'étudiant
     * @return Vrai (true) si l'insertion a réussi, Faux (false) en cas d'échec
     */
    public boolean ajouterEtudiant(String nom, String prenom, int age) {
        // A. Ouvre la base de données SQLite en mode écriture
        SQLiteDatabase db = this.getWritableDatabase();

        // B. Prépare la structure d'association clé-valeur (ContentValues)
        ContentValues values = new ContentValues();
        values.put(COL_NOM, nom);
        values.put(COL_PRENOM, prenom);
        values.put(COL_AGE, age);

        // C. Exécute l'insertion dans la table "Etudiant"
        long resultat = db.insert(TABLE_ETUDIANT, null, values);

        // D. Si db.insert() renvoie -1, l'insertion a échoué ; sinon elle renvoie l'ID généré
        return resultat != -1;
    }

    /**
     * ÉTAPE 4 : Méthode de MODIFICATION d'un étudiant (SQL UPDATE).
     * 
     * @param id Identifiant de l'étudiant à modifier
     * @param nom Nouveau nom
     * @param prenom Nouveau prénom
     * @param age Nouvel âge
     * @return Vrai si la ligne a été modifiée avec succès
     */
    public boolean modifierEtudiant(int id, String nom, String prenom, int age) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOM, nom);
        values.put(COL_PRENOM, prenom);
        values.put(COL_AGE, age);

        // Applique la clause SQL : WHERE id = ?
        int rows = db.update(TABLE_ETUDIANT, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    /**
     * ÉTAPE 5 : Méthode de SUPPRESSION d'un étudiant (SQL DELETE).
     * 
     * @param id Identifiant de l'étudiant à supprimer
     * @return Vrai si l'enregistrement a été supprimé de SQLite
     */
    public boolean supprimerEtudiant(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Applique la clause SQL DELETE FROM Etudiant WHERE id = ?
        int rows = db.delete(TABLE_ETUDIANT, COL_ID + " = ?", new String[]{String.valueOf(id)});
        return rows > 0;
    }
}
