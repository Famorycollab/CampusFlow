package com.example.campusflow;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.User;
import com.example.campusflow.utils.Constants;
import com.example.campusflow.utils.Navigator;
import com.example.campusflow.utils.SecurityUtils;
import com.example.campusflow.utils.SessionManager;
import com.example.campusflow.utils.UiUtils;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * ====================================================================================
 * COMPOSANT : RegisterActivity (Module d'Inscription des Étudiants)
 * RÔLE :
 * 1. Création d'un nouveau compte étudiant dans la base de données Room.
 * 2. Calcul dynamique et temps réel de la force du mot de passe via TextWatcher.
 * 3. Hachage sécurisé du mot de passe (SHA-256) et de la réponse de sécurité.
 * 4. Contrôle de l'unicité de l'email en base (interdiction des doublons).
 * ====================================================================================
 */
public class RegisterActivity extends AppCompatActivity {

    // Conteneurs de saisie Material Design
    private TextInputLayout layoutName, layoutEmail, layoutPassword, layoutConfirm, layoutAnswer;
    private TextInputEditText editName, editEmail, editPassword, editConfirm, editAnswer;
    // Liste déroulante des questions de sécurité
    private Spinner spinQuestion;
    // Jauge de progression et texte d'évaluation de la force du mot de passe
    private LinearProgressIndicator barStrength;
    private TextView txtStrength;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Configuration de la barre de statut claire
        UiUtils.lightStatusBar(this);

        // Liaison des vues XML
        layoutName = findViewById(R.id.layoutName);
        layoutEmail = findViewById(R.id.layoutEmail);
        layoutPassword = findViewById(R.id.layoutPassword);
        layoutConfirm = findViewById(R.id.layoutConfirm);
        layoutAnswer = findViewById(R.id.layoutAnswer);
        editName = findViewById(R.id.editName);
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        editConfirm = findViewById(R.id.editConfirm);
        editAnswer = findViewById(R.id.editAnswer);

        barStrength = findViewById(R.id.barStrength);
        txtStrength = findViewById(R.id.txtStrength);

        // --- ÉTAPE 1 : Écouteur en temps réel de la force du mot de passe ---
        editPassword.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override
            public void afterTextChanged(Editable s) {
                // Calcule et affiche la jauge de force du mot de passe à chaque modification
                showStrength(s.toString());
            }
        });

        // --- ÉTAPE 2 : Alimentation du Spinner des questions de sécurité ---
        spinQuestion = findViewById(R.id.spinQuestion);
        spinQuestion.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Constants.QUESTIONS));

        // Binds de clics boutons
        findViewById(R.id.btnCreate).setOnClickListener(v -> register());
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        View txtHaveAccount = findViewById(R.id.txtHaveAccount);
        if (txtHaveAccount != null) txtHaveAccount.setOnClickListener(v -> finish());
    }

    /**
     * Analyse la complexité du mot de passe saisi et met à jour l'indicateur visuel.
     * @param p Le mot de passe saisi par l'utilisateur.
     */
    private void showStrength(String p) {
        int score = 0;
        if (p.length() >= 6) score++; // Longueur minimale de 6 caractères
        if (p.length() >= 10) score++; // Bonus longueur 10+ caractères
        if (p.matches(".*[a-z].*") && p.matches(".*[A-Z].*")) score++; // Présence majuscule + minuscule
        if (p.matches(".*\\d.*")) score++; // Présence d'un chiffre
        if (p.matches(".*[^A-Za-z0-9].*")) score++; // Présence d'un caractère spécial

        String label;
        int colorRes;
        if (p.isEmpty()) {
            score = 0;
            label = "Force du mot de passe";
            colorRes = R.color.text_muted;
        } else if (score <= 2) {
            label = "Force : faible";
            colorRes = R.color.red_alert;
        } else if (score == 3) {
            label = "Force : moyenne";
            colorRes = R.color.orange_warn;
        } else {
            label = "Force : forte";
            colorRes = R.color.green_ok;
        }

        // Met à jour la couleur et le pourcentage de la barre de progression Material
        int color = ContextCompat.getColor(this, colorRes);
        barStrength.setIndicatorColor(color);
        barStrength.setProgressCompat(score * 20, true);
        txtStrength.setText(label);
        txtStrength.setTextColor(color);
    }

    /**
     * Valide le formulaire et insère le nouvel utilisateur dans la base de données Room.
     */
    private void register() {
        String name = editName.getText() != null ? editName.getText().toString().trim() : "";
        String email = editEmail.getText() != null ? editEmail.getText().toString().trim().toLowerCase() : "";
        String pass = editPassword.getText() != null ? editPassword.getText().toString() : "";
        String confirm = editConfirm.getText() != null ? editConfirm.getText().toString() : "";
        String answer = editAnswer.getText() != null ? editAnswer.getText().toString().trim() : "";
        boolean ok = true;

        // Contrôles de validation des champs
        if (name.length() < 3) { layoutName.setError("Nom trop court"); ok = false; }
        else layoutName.setError(null);

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { layoutEmail.setError("Email invalide"); ok = false; }
        else layoutEmail.setError(null);

        if (pass.length() < 6) { layoutPassword.setError("6 caractères minimum"); ok = false; }
        else layoutPassword.setError(null);

        if (!pass.equals(confirm)) { layoutConfirm.setError("Les mots de passe diffèrent"); ok = false; }
        else layoutConfirm.setError(null);

        if (answer.length() < 3) { layoutAnswer.setError("Réponse trop courte"); ok = false; }
        else layoutAnswer.setError(null);

        if (!ok) return;

        // --- ÉTAPE 3 : Vérification de l'unicité de l'email en base ---
        AppDatabase db = AppDatabase.getInstance(this);
        if (db.userDao().findByEmail(email) != null) {
            layoutEmail.setError("Cet email est déjà utilisé");
            return;
        }

        // --- ÉTAPE 4 : Création et insertion de l'utilisateur ---
        User user = new User(name, email, SecurityUtils.hash(pass), Constants.ROLE_STUDENT, 0);
        user.securityQuestion = Constants.QUESTIONS[spinQuestion.getSelectedItemPosition()];
        user.securityAnswerHash = SecurityUtils.hashAnswer(answer);
        // Exécute la requête INSERT SQL via Room et récupère l'identifiant généré
        user.id = (int) db.userDao().insert(user);

        // Enregistre la session active et redirige vers l'accueil
        new SessionManager(this).save(user);
        Navigator.openHome(this, user.role);
    }
}
