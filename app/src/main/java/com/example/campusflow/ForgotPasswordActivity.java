package com.example.campusflow;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.User;
import com.example.campusflow.utils.SecurityUtils;
import com.example.campusflow.utils.UiUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * ====================================================================================
 * COMPOSANT : ForgotPasswordActivity (Récupération de Mot de Passe Sécurisée)
 * RÔLE :
 * 1. Processus en 2 étapes : Recherche du compte par Email, puis vérification de la question de sécurité.
 * 2. Protection contre les attaques par force brute (Blocage temporaire après 3 échecs).
 * 3. Réinitialisation du mot de passe avec hachage SHA-256 en base Room.
 * ====================================================================================
 */
public class ForgotPasswordActivity extends AppCompatActivity {

    // Compteurs de sécurité pour contrer les attaques par force brute
    private static int attempts = 0;
    private static long lockedUntil = 0;

    private TextInputLayout layoutEmail, layoutAnswer, layoutNew, layoutConfirm;
    private TextInputEditText editEmail, editAnswer, editNew, editConfirm;
    private View layoutStep2;
    private TextView txtQuestion;
    private User user;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        UiUtils.lightStatusBar(this);
        db = AppDatabase.getInstance(this);

        layoutEmail = findViewById(R.id.layoutEmail);
        layoutAnswer = findViewById(R.id.layoutAnswer);
        layoutNew = findViewById(R.id.layoutNew);
        layoutConfirm = findViewById(R.id.layoutConfirm);
        editEmail = findViewById(R.id.editEmail);
        editAnswer = findViewById(R.id.editAnswer);
        editNew = findViewById(R.id.editNew);
        editConfirm = findViewById(R.id.editConfirm);
        layoutStep2 = findViewById(R.id.layoutStep2);
        txtQuestion = findViewById(R.id.txtQuestion);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnFind).setOnClickListener(v -> findAccount());
        findViewById(R.id.btnReset).setOnClickListener(v -> reset());
    }

    /**
     * ÉTAPE 1 : Recherche du compte étudiant par email et affichage de la question de sécurité.
     */
    private void findAccount() {
        String email = editEmail.getText() != null ? editEmail.getText().toString().trim().toLowerCase() : "";
        User u = db.userDao().findByEmail(email);

        if (u == null || u.securityQuestion == null || u.securityQuestion.isEmpty()) {
            layoutEmail.setError("Aucun compte récupérable pour cet email. Contactez l'administration.");
            layoutStep2.setVisibility(View.GONE);
            return;
        }

        layoutEmail.setError(null);
        user = u;
        txtQuestion.setText(u.securityQuestion); // Affiche la question de sécurité (ex: "Ville de naissance")
        layoutStep2.setVisibility(View.VISIBLE); // Affiche l'étape 2 du formulaire
    }

    /**
     * ÉTAPE 2 : Vérification de la réponse hachée et réinitialisation du mot de passe.
     */
    private void reset() {
        if (user == null) return;

        // Protection Brute-Force : Vérifie si l'écran est temporairement verrouillé
        long now = System.currentTimeMillis();
        if (now < lockedUntil) {
            long sec = (lockedUntil - now) / 1000 + 1;
            Toast.makeText(this, "Trop de tentatives. Réessayez dans " + sec + " s", Toast.LENGTH_LONG).show();
            return;
        }

        String answer = editAnswer.getText() != null ? editAnswer.getText().toString() : "";
        String newPass = editNew.getText() != null ? editNew.getText().toString() : "";
        String confirm = editConfirm.getText() != null ? editConfirm.getText().toString() : "";
        boolean ok = true;

        if (newPass.length() < 6) { layoutNew.setError("6 caractères minimum"); ok = false; }
        else layoutNew.setError(null);

        if (!passEquals(newPass, confirm)) { layoutConfirm.setError("Les mots de passe diffèrent"); ok = false; }
        else layoutConfirm.setError(null);

        if (!ok) return;

        // Compare la réponse saisie hachée avec le hash de sécurité enregistré
        if (!user.securityAnswerHash.equals(SecurityUtils.hashAnswer(answer))) {
            attempts++;
            if (attempts >= 3) {
                attempts = 0;
                lockedUntil = now + 60000; // Verrouille l'écran pendant 60 secondes après 3 échecs
                layoutAnswer.setError("Réponse incorrecte. Écran bloqué 60 secondes.");
            } else {
                layoutAnswer.setError("Réponse incorrecte (" + attempts + "/3)");
            }
            return;
        }

        // Succès : Réinitialise le compteur et enregistre le nouveau hash de mot de passe
        attempts = 0;
        layoutAnswer.setError(null);
        user.passwordHash = SecurityUtils.hash(newPass);
        db.userDao().update(user);

        Toast.makeText(this, "Mot de passe réinitialisé avec succès ! Connectez-vous.", Toast.LENGTH_LONG).show();
        finish();
    }

    private boolean passEquals(String a, String b) {
        return a != null && a.equals(b);
    }
}
