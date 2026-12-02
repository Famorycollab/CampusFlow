package com.example.campusflow.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.campusflow.BookAppointmentActivity;
import com.example.campusflow.CampusBotActivity;
import com.example.campusflow.DocumentAssistantActivity;
import com.example.campusflow.MainActivity;
import com.example.campusflow.NotificationsActivity;
import com.example.campusflow.R;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.Ticket;
import com.example.campusflow.utils.Constants;
import com.example.campusflow.utils.SessionManager;

/**
 * CLASSE : HomeFragment (Écran d'Accueil de l'Étudiant)
 * VOCABULAIRE TECHNIQUE EXPLIQUÉ POUR LE PROFESSEUR :
 * - public class HomeFragment extends Fragment : Déclare une classe publique qui hérite 
 *   (extends) de Fragment (un sous-écran modulaire affiché dans MainActivity).
 * - onViewCreated : Méthode appelée automatiquement par Android dès que la vue graphique 
 *   est créée, pour initialiser les boutons et charger les données.
 */
public class HomeFragment extends Fragment {

    public HomeFragment() { 
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        SessionManager session = new SessionManager(requireContext());
        AppDatabase db = AppDatabase.getInstance(requireContext());
        MainActivity main = (MainActivity) requireActivity();

        String name = session.getName();
        TextView txtHello = v.findViewById(R.id.txtHello);
        if (txtHello != null) {
            txtHello.setText("Bonjour " + name + " 👋");
        }

        // Carte Héros CampusBot (Assistant IA)
        View btnBotHome = v.findViewById(R.id.btnOpenBotHome);
        if (btnBotHome != null) {
            btnBotHome.setOnClickListener(x ->
                    startActivity(new Intent(requireContext(), CampusBotActivity.class)));
        }

        // Ticket en cours
        TextView txtNum = v.findViewById(R.id.txtTicketNumber);
        TextView txtPos = v.findViewById(R.id.txtTicketPos);
        TextView txtTime = v.findViewById(R.id.txtTicketTime);
        TextView txtStatus = v.findViewById(R.id.txtBadgeStatus);
        ProgressBar bar = v.findViewById(R.id.progressTicket);

        Ticket t = db.ticketDao().getActiveTicket(session.getUserId());
        
        if (txtNum != null) {
            if (t == null) {
                txtNum.setText("Aucun ticket");
                if (txtPos != null) txtPos.setText("Prenez un ticket pour patienter");
                if (txtTime != null) txtTime.setText("");
                if (txtStatus != null) txtStatus.setText("Libre");
                if (bar != null) bar.setProgress(0);
            } else {
                int pos = db.ticketDao().countAhead(t.serviceId, t.id, t.priority) + 1;
                txtNum.setText(t.number);
                
                if (txtPos != null) txtPos.setText("👥 " + pos + " personne(s) devant vous");
                if (txtTime != null) txtTime.setText("⏱️ Temps estimé : " + (pos * 5) + " min");
                
                if (txtStatus != null) {
                    if (Constants.STATUS_CALLED.equals(t.status)) {
                        txtStatus.setText("🟢 Votre tour");
                    } else {
                        txtStatus.setText("🟡 En attente");
                    }
                }
                if (bar != null) bar.setProgress(Math.max(10, 100 - (pos * 15)));
            }
        }

        // Grille des 6 boutons d'actions rapides
        
        // Bouton : Prendre un ticket -> Redirige vers l'onglet Services
        View btnTake = v.findViewById(R.id.btnTakeTicket);
        if (btnTake != null) btnTake.setOnClickListener(x -> main.goTo(R.id.nav_services));

        // Bouton : Rendez-vous -> Ouvre directement l'écran de réservation BookAppointmentActivity !
        View btnAppt = v.findViewById(R.id.btnBookAppointment);
        if (btnAppt != null) btnAppt.setOnClickListener(x ->
                startActivity(new Intent(requireContext(), BookAppointmentActivity.class)));

        // Bouton : Services -> Redirige vers l'onglet Services
        View btnServ = v.findViewById(R.id.btnGoServices);
        if (btnServ != null) btnServ.setOnClickListener(x -> main.goTo(R.id.nav_services));

        // Bouton : Mes demandes -> Ouvre DocumentAssistantActivity
        View btnProc = v.findViewById(R.id.btnProcedures);
        if (btnProc != null) btnProc.setOnClickListener(x ->
                startActivity(new Intent(requireContext(), DocumentAssistantActivity.class)));

        // Bouton : Notifications -> Ouvre NotificationsActivity
        View btnNotif = v.findViewById(R.id.btnNotifications);
        if (btnNotif != null) btnNotif.setOnClickListener(x ->
                startActivity(new Intent(requireContext(), NotificationsActivity.class)));

        View btnBell = v.findViewById(R.id.btnBell);
        if (btnBell != null) btnBell.setOnClickListener(x ->
                startActivity(new Intent(requireContext(), NotificationsActivity.class)));

        // Bouton : Mon profil -> Redirige vers l'onglet Profil
        View btnProf = v.findViewById(R.id.btnGoProfile);
        if (btnProf != null) btnProf.setOnClickListener(x -> main.goTo(R.id.nav_profile));
    }
}
