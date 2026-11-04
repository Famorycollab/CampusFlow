package com.example.campusflow;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.User;
import com.example.campusflow.utils.SecurityUtils;
import com.example.campusflow.utils.SessionManager;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * ====================================================================================
 * COMPOSANT : EditProfileActivity (Modification du Profil Utilisateur)
 * RÔLE :
 * 1. Permet à l'étudiant de modifier son nom complet dans Room et la session.
 * 2. Permet le changement sécurisé de mot de passe avec vérification de l'ancien mot de passe (SHA-256).
 * ====================================================================================
 */
public class EditProfileActivity extends AppCompatActivity {

    // Champs et conteneurs de formulaire Material Design
    private TextInputLayout layoutName, layoutCurrent, layoutNew, layoutConfirm;
    private TextInputEditText editName, editCurrent, editNew, editConfirm;
    private User user;
    private AppDatabase db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        // --- ÉTAPE 1 : Chargement de l'utilisateur connecté ---
        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);
        user = db.userDao().findById(session.getUserId());
        if (user == null) {
            finish();
            return;
        }

        // --- ÉTAPE 2 : Liaison des vues du Layout XML ---
        layoutName = findViewById(R.id.layoutName);
        layoutCurrent = findViewById(R.id.layoutCurrent);
        layoutNew = findViewById(R.id.layoutNew);
        layoutConfirm = findViewById(R.id.layoutConfirm);
        editName = findViewById(R.id.editName);
        editCurrent = findViewById(R.id.editCurrent);
        editNew = findViewById(R.id.editNew);
        editConfirm = findViewById(R.id.editConfirm);

        // Pré-remplit le nom actuel de l'étudiant
        editName.setText(user.fullName);

        // --- ÉTAPE 3 : Gestionnaires d'événements de clics ---
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnSaveName).setOnClickListener(v -> saveName());
        findViewById(R.id.btnSavePass).setOnClickListener(v -> savePassword());
    }

    /**
     * Enregistre le nouveau nom complet en base Room et dans la session.
     */
    private void saveName() {
        String name = editName.getText().toString().trim();
        if (name.length() < 3) {
            layoutName.setError("Nom trop court (minimum 3 caractères)");
            return;
        }
        layoutName.setError(null);
        user.fullName = name;
        db.userDao().update(user); // Met à jour la table SQLite 'users'
        session.updateName(name); // Met à jour SharedPreferences
        Toast.makeText(this, "Nom mis à jour avec succès !", Toast.LENGTH_SHORT).show();
        finish();
    }

    /**
     * Vérifie l'ancien mot de passe haché et enregistre le nouveau mot de passe haché en SHA-256.
     */
    private void savePassword() {
        String current = editCurrent.getText().toString();
        String newPass = editNew.getText().toString();
        String confirm = editConfirm.getText().toString();
        boolean ok = true;

        // 1. Vérifie si l'ancien mot de passe correspond au hash stocké
        if (!user.passwordHash.equals(SecurityUtils.hash(current))) {
            layoutCurrent.setError("Mot de passe actuel incorrect");
            ok = false;
        } else {
            layoutCurrent.setError(null);
        }

        // 2. Contrôle la longueur minimale
        if (newPass.length() < 6) {
            layoutNew.setError("6 caractères minimum");
            ok = false;
        } else if (newPass.equals(current)) {
            layoutNew.setError("Choisissez un mot de passe différent de l'ancien");
            ok = false;
        } else {
            layoutNew.setError(null);
        }

        // 3. Vérifie que la confirmation est identique au nouveau mot de passe
        if (!newPass.equals(confirm)) {
            layoutConfirm.setError("Les mots de passe diffèrent");
            ok = false;
        } else {
            layoutConfirm.setError(null);
        }

        if (!ok) return;

        // 4. Enregistre le hash du nouveau mot de passe en base SQLite
        user.passwordHash = SecurityUtils.hash(newPass);
        db.userDao().update(user);

        // Efface les champs texte
        editCurrent.setText("");
        editNew.setText("");
        editConfirm.setText("");
        Toast.makeText(this, "Mot de passe modifié avec succès !", Toast.LENGTH_SHORT).show();
    }
}
