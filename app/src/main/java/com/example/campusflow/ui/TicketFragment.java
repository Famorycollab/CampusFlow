package com.example.campusflow.ui;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.campusflow.MainActivity;
import com.example.campusflow.R;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.CampusService;
import com.example.campusflow.model.Ticket;
import com.example.campusflow.utils.Constants;
import com.example.campusflow.utils.SessionManager;
import com.example.campusflow.utils.TicketManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * CLASSE : TicketFragment (Onglet Suivi du Ticket en Temps Réel)
 * - Handler / Looper : Mécanisme d'exécution asynchrone lié au fil principal (UI Thread)
 *   permettant de répéter une tâche périodiquement sans bloquer l'interface.
 * - Polling : Technique consistant à interroger la base de données Room toutes les 4 secondes 
 *   pour synchroniser l'affichage de la position de l'étudiant dans la file.
 * - Vibrator : Service matériel natif d'Android permettant de faire vibrer le téléphone.
 */
public class TicketFragment extends Fragment {

    // 1. Déclaration du Handler lié au fil principal (UI) pour exécuter des tâches asynchrones
    private final Handler handler = new Handler(Looper.getMainLooper());
    
    // 2. Tâche répétitive (Runnable) : Interroge la base de données puis se replanifie toutes les 4s
    private final Runnable refresher = new Runnable() {
        @Override
        public void run() {
            refresh(); // Actualise les données du ticket
            handler.postDelayed(this, 4000); // Relance cette même tâche dans 4000 millisecondes (4 secondes)
        }
    };

    private View root;
    private Ticket current;
    private String lastStatus;
    private boolean ratingDialogOpen = false;

    // Constructeur associé au fichier XML 'fragment_ticket.xml'
    public TicketFragment() { super(R.layout.fragment_ticket); }

    /**
     * Méthode exécutée à la création de la vue du fragment de suivi de ticket.
     */
    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        root = v;

        // Bouton de redirection vers la liste des services si l'étudiant n'a pas de ticket actif
        View btnGoServices = v.findViewById(R.id.btnGoServices);
        if (btnGoServices != null) {
            btnGoServices.setOnClickListener(x -> ((MainActivity) requireActivity()).goTo(R.id.nav_services));
        }

        // Bouton d'annulation du ticket avec option de restauration (Undo Snackbar)
        View btnCancel = v.findViewById(R.id.btnCancel);
        if (btnCancel != null) {
            btnCancel.setOnClickListener(x -> {
                if (current == null) return;
                final Ticket t = current;
                final String previous = t.status;
                
                // Annule le ticket via TicketManager
                TicketManager.cancel(requireContext(), t);
                refresh();
                
                // Affiche un message Snackbar permettant d'annuler l'annulation (Undo)
                ((MainActivity) requireActivity()).showSnack("Ticket " + t.number + " annulé", "Annuler", a -> {
                    t.status = previous;
                    AppDatabase.getInstance(requireContext()).ticketDao().update(t);
                    refresh();
                });
            });
        }
    }

    /**
     * CYCLE DE VIE : onResume
     * Démarre la boucle de rafraîchissement (Polling) dès que l'écran devient visible.
     */
    @Override
    public void onResume() {
        super.onResume();
        handler.post(refresher); // Lance la tâche immédiatement
    }

    /**
     * CYCLE DE VIE : onPause
     * Stoppe la boucle de rafraîchissement dès que l'étudiant quitte l'onglet pour économiser la batterie.
     */
    @Override
    public void onPause() {
        super.onPause();
        handler.removeCallbacks(refresher); // Retire la tâche de la file d'attente du Handler
    }

    /**
     * Interroge la base de données Room pour actualiser l'affichage du ticket et sa position.
     */
    private void refresh() {
        if (!isAdded() || root == null) return;
        AppDatabase db = AppDatabase.getInstance(requireContext());
        SessionManager session = new SessionManager(requireContext());

        // Récupère le ticket actif de l'étudiant connecté
        current = db.ticketDao().getActiveTicket(session.getUserId());
        View layoutEmpty = root.findViewById(R.id.layoutEmpty);
        View layoutTicket = root.findViewById(R.id.layoutTicket);

        // Si aucun ticket n'est actif, affiche l'écran vide et vérifie si une note est à demander
        if (current == null) {
            if (layoutEmpty != null) layoutEmpty.setVisibility(View.VISIBLE);
            if (layoutTicket != null) layoutTicket.setVisibility(View.GONE);
            lastStatus = null;
            askRatingIfNeeded(db, session);
            return;
        }

        // Si un ticket est actif, affiche les détails du suivi
        if (layoutEmpty != null) layoutEmpty.setVisibility(View.GONE);
        if (layoutTicket != null) layoutTicket.setVisibility(View.VISIBLE);

        CampusService s = db.serviceDao().getById(current.serviceId);

        TextView txtNumber = root.findViewById(R.id.txtNumber);
        if (txtNumber != null) txtNumber.setText((current.priority == 1 ? "★ " : "") + current.number);

        TextView txtPosition = root.findViewById(R.id.txtPosition);
        TextView txtTime = root.findViewById(R.id.txtTime);
        TextView txtService = root.findViewById(R.id.txtService);
        View btnCancel = root.findViewById(R.id.btnCancel);

        // Vérifie si l'état du ticket est "CALLED" (C'est le tour de l'étudiant)
        boolean called = Constants.STATUS_CALLED.equals(current.status);
        if (called) {
            if (txtPosition != null) txtPosition.setText("0");
            if (txtTime != null) txtTime.setText("0 min");
            if (txtService != null && s != null) txtService.setText("Service : " + s.name + " (C'est votre tour !)");
            if (btnCancel != null) btnCancel.setVisibility(View.GONE);

            // Si le ticket vient de passer à l'état CALLED, déclenche la vibration haptique d'alerte
            if (Constants.STATUS_WAITING.equals(lastStatus)) vibrate();
        } else {
            // Calcule le nombre de personnes en amont grâce à la méthode countAhead du DAO
            int position = db.ticketDao().countAhead(current.serviceId, current.id, current.priority) + 1;

            if (txtPosition != null) txtPosition.setText((position == 1 ? "1er" : position + "e"));
            if (txtTime != null && s != null) txtTime.setText((position * s.minutesPerTicket) + " min");
            if (txtService != null && s != null) txtService.setText("Service : " + s.name);
            if (btnCancel != null) btnCancel.setVisibility(View.VISIBLE);
        }

        lastStatus = current.status;
        ((MainActivity) requireActivity()).refreshBadges();
    }

    /**
     * Affiche une boîte de dialogue d'évaluation (RatingBar de 1 à 5 étoiles) une fois le ticket traité.
     */
    private void askRatingIfNeeded(AppDatabase db, SessionManager session) {
        if (ratingDialogOpen) return;
        Ticket t = db.ticketDao().getPendingRating(session.getUserId());
        if (t == null) return;

        ratingDialogOpen = true;
        RatingBar rb = new RatingBar(requireContext());
        rb.setNumStars(5);
        rb.setStepSize(1f);
        rb.setRating(5f);
        LinearLayout box = new LinearLayout(requireContext());
        box.setGravity(Gravity.CENTER);
        box.setPadding(0, 24, 0, 0);
        box.addView(rb, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Votre avis compte")
                .setMessage("Comment s'est passé votre passage au guichet ? (ticket " + t.number + ")")
                .setView(box)
                .setCancelable(false)
                .setPositiveButton("Envoyer", (d, w) -> {
                    t.rating = Math.max(1, (int) rb.getRating());
                    db.ticketDao().update(t);
                    ratingDialogOpen = false;
                })
                .setNegativeButton("Passer", (d, w) -> {
                    t.rating = -1;
                    db.ticketDao().update(t);
                    ratingDialogOpen = false;
                })
                .show();
    }

    /**
     * Déclenche une vibration haptique sur le téléphone de l'étudiant lorsque son tour arrive.
     */
    private void vibrate() {
        Vibrator vib = (Vibrator) requireContext().getSystemService(Context.VIBRATOR_SERVICE);
        if (vib == null || !vib.hasVibrator()) return;
        if (Build.VERSION.SDK_INT >= 26) {
            vib.vibrate(VibrationEffect.createOneShot(600, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vib.vibrate(600); // Rétrocompatibilité versions Android antérieures
        }
    }
}
