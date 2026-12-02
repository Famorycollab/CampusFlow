package com.example.campusflow;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.User;
import com.example.campusflow.utils.Navigator;
import com.example.campusflow.utils.SecurityUtils;
import com.example.campusflow.utils.SessionManager;
import com.example.campusflow.utils.UiUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * CLASSE : LoginActivity (Module d'Authentification & Connexion Sécurisée)
 * VOCABULAIRE TECHNIQUE EXPLIQUÉ POUR LE PROFESSEUR :
 * - AppCompatActivity : Classe de base d'Android pour créer un écran avec barres d'outils compatibles.
 * - TextInputLayout / TextInputEditText : Composants Material Design pour les champs de saisie élégants.
 * - SharedPreferences : Système de stockage local (clé-valeur) pour mémoriser l'e-mail de connexion.
 * - SecurityUtils.hash() : Fonction de hachage irréversible SHA-256 pour vérifier le mot de passe.
 */
public class LoginActivity extends AppCompatActivity {

    // Déclaration des composants graphiques de l'écran de connexion
    private TextInputLayout layoutEmail, layoutPassword;
    private TextInputEditText editEmail, editPassword;
    private MaterialCheckBox checkRemember;
    private SharedPreferences prefs;

    /**
     * CYCLE DE VIE : onCreate
     * Initialise l'interface graphique de connexion, restaure l'e-mail mémorisé et gère les clics.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login); // Lie cette classe au fichier XML 'activity_login.xml'

        UiUtils.lightStatusBar(this); // Rend la barre d'état claire
        prefs = getSharedPreferences("campusflow_login", MODE_PRIVATE); // Initialise le stockage local

        // Liaison des variables Java aux composants visuels du fichier XML par leur ID
        layoutEmail = findViewById(R.id.layoutEmail);
        layoutPassword = findViewById(R.id.layoutPassword);
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        checkRemember = findViewById(R.id.checkRemember);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);

        // Restauration de l'e-mail mémorisé ("Se souvenir de moi") si disponible
        String saved = prefs.getString("email", "");
        if (!saved.isEmpty()) {
            editEmail.setText(saved);
            checkRemember.setChecked(true);
        }

        // Clic sur le bouton de connexion principal
        btnLogin.setOnClickListener(v -> {
            if (validate()) authenticate(); // Valide d'abord les formats, puis authentifie en base
        });

        // Permet de valider la connexion en appuyant sur la touche 'Entrée' du clavier virtuel
        editPassword.setOnEditorActionListener((tv, actionId, event) -> {
            btnLogin.performClick();
            return true;
        });

        // Connexion rapide via le bouton Google (Utilisateur Bixbi par défaut)
        View btnGoogle = findViewById(R.id.btnGoogle);
        if (btnGoogle != null) {
            btnGoogle.setOnClickListener(v -> {
                User googleUser = AppDatabase.getInstance(this).userDao().findByEmail("etudiant@isgs.tn");
                if (googleUser != null) {
                    new SessionManager(this).save(googleUser);
                    Navigator.openHome(this, googleUser.role);
                }
            });
        }

        // Bouton : Pas encore de compte ? S'inscrire -> Redirige vers RegisterActivity
        View btnRegister = findViewById(R.id.btnRegister);
        if (btnRegister != null) {
            btnRegister.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
        }

        // Lien : Mot de passe oublié ? -> Ouvre ForgotPasswordActivity
        View txtForgot = findViewById(R.id.txtForgot);
        if (txtForgot != null) {
            txtForgot.setOnClickListener(v -> startActivity(new Intent(this, ForgotPasswordActivity.class)));
        }
    }

    /**
     * Valide le format de l'e-mail (Regex) et la longueur minimale du mot de passe (6 caractères).
     * @return Vrai si les champs sont valides, Faux si des erreurs sont détectées.
     */
    private boolean validate() {
        String email = editEmail.getText() != null ? editEmail.getText().toString().trim() : "";
        String pass = editPassword.getText() != null ? editPassword.getText().toString() : "";
        boolean ok = true;

        // Vérifie si l'e-mail respecte le format standard d'une adresse e-mail
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.setError("Email invalide");
            ok = false;
        } else {
            layoutEmail.setError(null); // Efface l'erreur
        }

        // Vérifie si le mot de passe comporte au moins 6 caractères
        if (pass.length() < 6) {
            layoutPassword.setError("6 caractères minimum");
            ok = false;
        } else {
            layoutPassword.setError(null);
        }
        return ok;
    }

    /**
     * Interroge la base de données Room pour authentifier l'utilisateur par e-mail et mot de passe haché (SHA-256).
     */
    private void authenticate() {
        String email = editEmail.getText() != null ? editEmail.getText().toString().trim().toLowerCase() : "";
        String pass = editPassword.getText() != null ? editPassword.getText().toString() : "";

        // Recherche l'utilisateur dans la base SQLite Room via le DAO UserDao
        User user = AppDatabase.getInstance(this).userDao().findByEmail(email);

        // Vérifie si l'utilisateur existe et si le hachage SHA-256 du mot de passe correspond
        if (user == null || !user.passwordHash.equals(SecurityUtils.hash(pass))) {
            layoutPassword.setError("Email ou mot de passe incorrect");
            return;
        }

        // Vérifie si le compte administrateur a bloqué cet utilisateur
        if (user.isBlocked) {
            layoutPassword.setError("Compte suspendu / bloqué par l'administration.");
            return;
        }

        // Mémorise ou efface l'e-mail selon l'état de la case "Se souvenir de moi"
        prefs.edit().putString("email", checkRemember.isChecked() ? email : "").apply();
        
        // Enregistre la session active de l'utilisateur (SessionManager)
        new SessionManager(this).save(user);
        
        // Redirige l'utilisateur vers son espace respectif (Étudiant, Agent ou Admin) via Navigator
        Navigator.openHome(this, user.role);
        finish(); // Ferme LoginActivity pour empêcher le retour en arrière après connexion
    }
}
