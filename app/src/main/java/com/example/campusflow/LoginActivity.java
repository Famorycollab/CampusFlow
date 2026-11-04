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
 * ====================================================================================
 * COMPOSANT : LoginActivity (Module d'Authentification)
 * RÔLE :
 * 1. Vérification de la syntaxe des entrées (Regex Email, Longueur Mot de passe).
 * 2. Requête en base de données Room (UserDao) pour retrouver l'utilisateur par Email.
 * 3. Hachage sécurisé du mot de passe saisi (SHA-256 via SecurityUtils) et comparaison.
 * 4. Contrôle du statut du compte (Bloqué/Suspendu).
 * 5. Mémorisation de l'email via SharedPreferences ("Se souvenir de moi").
 * 6. Sauvegarde de la session active (SessionManager) et redirection selon le rôle (Navigator).
 * ====================================================================================
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputLayout layoutEmail, layoutPassword;
    private TextInputEditText editEmail, editPassword;
    private MaterialCheckBox checkRemember;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        UiUtils.lightStatusBar(this);
        prefs = getSharedPreferences("campusflow_login", MODE_PRIVATE);

        layoutEmail = findViewById(R.id.layoutEmail);
        layoutPassword = findViewById(R.id.layoutPassword);
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        checkRemember = findViewById(R.id.checkRemember);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);

        String saved = prefs.getString("email", "");
        if (!saved.isEmpty()) {
            editEmail.setText(saved);
            checkRemember.setChecked(true);
        }

        btnLogin.setOnClickListener(v -> {
            if (validate()) authenticate();
        });

        editPassword.setOnEditorActionListener((tv, actionId, event) -> {
            btnLogin.performClick();
            return true;
        });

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

        View btnRegister = findViewById(R.id.btnRegister);
        if (btnRegister != null) {
            btnRegister.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
        }

        View txtForgot = findViewById(R.id.txtForgot);
        if (txtForgot != null) {
            txtForgot.setOnClickListener(v -> startActivity(new Intent(this, ForgotPasswordActivity.class)));
        }
    }

    private boolean validate() {
        String email = editEmail.getText() != null ? editEmail.getText().toString().trim() : "";
        String pass = editPassword.getText() != null ? editPassword.getText().toString() : "";
        boolean ok = true;

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            layoutEmail.setError("Email invalide");
            ok = false;
        } else {
            layoutEmail.setError(null);
        }

        if (pass.length() < 6) {
            layoutPassword.setError("6 caractères minimum");
            ok = false;
        } else {
            layoutPassword.setError(null);
        }
        return ok;
    }

    private void authenticate() {
        String email = editEmail.getText() != null ? editEmail.getText().toString().trim().toLowerCase() : "";
        String pass = editPassword.getText() != null ? editPassword.getText().toString() : "";

        User user = AppDatabase.getInstance(this).userDao().findByEmail(email);

        if (user == null || !user.passwordHash.equals(SecurityUtils.hash(pass))) {
            layoutPassword.setError("Email ou mot de passe incorrect");
            return;
        }

        if (user.isBlocked) {
            layoutPassword.setError("Compte suspendu / bloqué par l'administration.");
            return;
        }

        prefs.edit().putString("email", checkRemember.isChecked() ? email : "").apply();
        new SessionManager(this).save(user);
        Navigator.openHome(this, user.role);
    }
}
