package com.example.campusflow.ui;

// Importations des classes Android et Material Design
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.campusflow.DocumentAssistantActivity;
import com.example.campusflow.EditProfileActivity;
import com.example.campusflow.HelpActivity;
import com.example.campusflow.HistoryActivity;
import com.example.campusflow.LoginActivity;
import com.example.campusflow.R;
import com.example.campusflow.StudentBadgeActivity;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.database.DataSeeder;
import com.example.campusflow.model.User;
import com.example.campusflow.utils.Constants;
import com.example.campusflow.utils.Navigator;
import com.example.campusflow.utils.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * CLASSE : ProfileFragment (Espace Profil & Menu Démonstration Soutenance)
/ * - Fragment : Sous-écran modulaire affiché à l'intérieur de MainActivity.
 * - MaterialAlertDialogBuilder : Boîte de dialogue pop-up pour basculer de rôle instantanément.
 */
public class ProfileFragment extends Fragment {

    // Constructeur associé au fichier XML 'fragment_profile.xml'
    public ProfileFragment() { 
        super(R.layout.fragment_profile); 
    }

    /**
     * Méthode exécutée à la création de la vue du profil.
     * @param v Vue racine du fragment
     * @param savedInstanceState État sauvegardé
     */
    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        // Animation d'apparition en fondu et glissement vers le haut (Fade-In & Slide-Up)
        v.setAlpha(0f);
        v.setTranslationY(30f);
        v.animate().alpha(1f).translationY(0f).setDuration(400).start();

        // 1. Bouton : Carte Étudiant Numérique -> Ouvre StudentBadgeActivity
        View rowStudentCard = v.findViewById(R.id.rowStudentCard);
        if (rowStudentCard != null) {
            rowStudentCard.setOnClickListener(x -> 
                startActivity(new Intent(requireContext(), StudentBadgeActivity.class)));
        }

        // 2. Bouton : Paramètres -> Ouvre EditProfileActivity
        View btnSettings = v.findViewById(R.id.btnSettings);
        if (btnSettings != null) {
            btnSettings.setOnClickListener(x -> 
                startActivity(new Intent(requireContext(), EditProfileActivity.class)));
        }

        // 3. Bouton : Modifier le profil -> Ouvre EditProfileActivity
        View rowEdit = v.findViewById(R.id.rowEdit);
        if (rowEdit != null) {
            rowEdit.setOnClickListener(x -> 
                startActivity(new Intent(requireContext(), EditProfileActivity.class)));
        }

        // 4. Bouton : Historique des tickets -> Ouvre HistoryActivity
        View rowHistory = v.findViewById(R.id.rowHistory);
        if (rowHistory != null) {
            rowHistory.setOnClickListener(x -> 
                startActivity(new Intent(requireContext(), HistoryActivity.class)));
        }

        // 5. Bouton : Mes demandes -> Ouvre DocumentAssistantActivity
        View rowAssistant = v.findViewById(R.id.rowAssistant);
        if (rowAssistant != null) {
            rowAssistant.setOnClickListener(x -> 
                startActivity(new Intent(requireContext(), DocumentAssistantActivity.class)));
        }

        // 6. Bouton : Paramètres généraux -> Ouvre HelpActivity
        View rowSettings = v.findViewById(R.id.rowSettings);
        if (rowSettings != null) {
            rowSettings.setOnClickListener(x -> 
                startActivity(new Intent(requireContext(), HelpActivity.class)));
        }

        // 7. Bouton : Aide & Support -> Ouvre HelpActivity
        View rowHelp = v.findViewById(R.id.rowHelp);
        if (rowHelp != null) {
            rowHelp.setOnClickListener(x -> 
                startActivity(new Intent(requireContext(), HelpActivity.class)));
        }

        // --- ÉTAPE CLÉ DE SOUTENANCE : BASCULEMENT DE RÔLE INSTANTANÉ ---
        View btnSwitchRole = v.findViewById(R.id.btnSwitchRole);
        if (btnSwitchRole != null) {
            btnSwitchRole.setOnClickListener(x -> {
                // Tableau des choix de rôles pour la démonstration devant le professeur
                String[] roles = {
                        "👨‍🎓 Étudiant Bixbi (etudiant@isgs.tn)",
                        "👮 Agent Scolarité (agent@isgs.tn)",
                        "👮 Agent Bourses (bourses@isgs.tn)",
                        "📊 Administrateur ISGS (admin@isgs.tn)",
                        "🚀 Recharger le jeu de données démo (120 tickets)"
                };
                
                // Affiche une boîte de dialogue de choix de rôle
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("⚡ Menu Démonstration Soutenance")
                        .setItems(roles, (d, which) -> {
                            // Option 4 : Recharge tout le jeu de données de démo
                            if (which == 4) {
                                DataSeeder.seedIfEmpty(requireContext());
                                DataSeeder.seedDemoTickets(requireContext());
                                DataSeeder.generateHistory(requireContext());
                                Toast.makeText(requireContext(), "Jeu de données démo rechargé avec succès !", Toast.LENGTH_SHORT).show();
                                onResume();
                                return;
                            }

                            // Recherche le compte correspondant en base Room
                            AppDatabase db = AppDatabase.getInstance(requireContext());
                            User u;
                            if (which == 1) u = db.userDao().findByEmail("agent@isgs.tn");
                            else if (which == 2) u = db.userDao().findByEmail("bourses@isgs.tn");
                            else if (which == 3) u = db.userDao().findByEmail("admin@isgs.tn");
                            else u = db.userDao().findByEmail("etudiant@isgs.tn");

                            // Si l'utilisateur existe, met à jour la session et redirige vers son tableau de bord
                            if (u != null) {
                                new SessionManager(requireContext()).save(u);
                                Navigator.openHome(requireActivity(), u.role);
                                requireActivity().finish();
                            }
                        })
                        .show();
            });
        }

        // Bouton : Se déconnecter
        View btnLogout = v.findViewById(R.id.btnLogout);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(x -> logout());
        }
    }

    /**
     * CYCLE DE VIE : onResume
     * Charge et affiche les informations personnelles de l'utilisateur dans l'interface du profil.
     */
    @Override
    public void onResume() {
        super.onResume();
        View v = getView();
        if (v == null) return;

        // Récupère la session active et charge l'utilisateur depuis la base Room
        SessionManager session = new SessionManager(requireContext());
        User u = AppDatabase.getInstance(requireContext()).userDao().findById(session.getUserId());
        if (u == null) {
            logout(); // Déconnecte si l'utilisateur est introuvable
            return;
        }

        // Calcule les initiales du nom pour l'avatar circulaire
        String initials = "?";
        if (u.fullName != null && !u.fullName.trim().isEmpty()) {
            String[] parts = u.fullName.trim().split("\\s+");
            if (parts.length >= 2) {
                initials = (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
            } else {
                initials = u.fullName.substring(0, Math.min(2, u.fullName.length())).toUpperCase();
            }
        }

        // Affiche les initiales dans l'avatar
        TextView txtAvatar = v.findViewById(R.id.txtAvatar);
        if (txtAvatar != null) txtAvatar.setText(initials);

        // Affiche le nom complet
        TextView txtName = v.findViewById(R.id.txtName);
        if (txtName != null) txtName.setText(u.fullName);

        // Affiche l'adresse e-mail
        TextView txtEmail = v.findViewById(R.id.txtEmail);
        if (txtEmail != null) txtEmail.setText(u.email);

        // Affiche le libellé du rôle (Étudiant, Agent ou Administrateur) avec points
        TextView txtRole = v.findViewById(R.id.txtRole);
        if (txtRole != null) {
            String label = Constants.ROLE_ADMIN.equals(u.role) ? "Administrateur"
                    : Constants.ROLE_AGENT.equals(u.role) ? "Agent Guichet"
                    : "Étudiant · 🏆 " + session.getPoints() + " CampusPoints";
            txtRole.setText(label);
        }
    }

    /**
     * Efface la session active et redirige l'utilisateur vers l'écran de connexion (LoginActivity).
     */
    private void logout() {
        new SessionManager(requireContext()).logout(); // Efface la session
        Intent i = new Intent(requireContext(), LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i); // Ouvre la connexion
    }
}
