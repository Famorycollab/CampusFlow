package com.example.campusflow.ui;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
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
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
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
 * ====================================================================================
 * COMPOSANT : TicketFragment (Onglet Suivi du Ticket en Temps Réel)
 * ARCHITECTURE : Fragment / Polling Loop via Handler & Runnable
 * RÔLE :
 * 1. Boucle de rafraîchissement périodique (Polling toutes les 4s) pour surveiller l'avancement.
 * 2. Calcul dynamique de la position dans la file (countAhead) et du temps estimé.
 * 3. Mise à jour de la jauge de progression ProgressBar et des 3 étapes visuelles.
 * 4. Signalisation par vibration haptique (Vibrator) lorsque le ticket est appelé au guichet.
 * 5. Ouverture d'une boîte de dialogue d'évaluation (RatingBar) une fois le traitement terminé.
 * ====================================================================================
 */
public class TicketFragment extends Fragment {

    // Handler rattaché au Looper principal (UI Thread) pour planifier les rafraîchissements
    private final Handler handler = new Handler(Looper.getMainLooper());
    
    // Tâche récurrente qui ré-exécute refresh() toutes les 4000 millisecondes (4 secondes)
    private final Runnable refresher = new Runnable() {
        @Override
        public void run() {
            refresh();
            handler.postDelayed(this, 4000);
        }
    };

    private View root;
    private Ticket current;
    private String lastStatus;
    private boolean ratingDialogOpen = false;

    public TicketFragment() { super(R.layout.fragment_ticket); }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        root = v;

        // Bouton de redirection vers la liste des services si aucun ticket n'est actif
        View btnGoServices = v.findViewById(R.id.btnGoServices);
        if (btnGoServices != null) {
            btnGoServices.setOnClickListener(x -> ((MainActivity) requireActivity()).goTo(R.id.nav_services));
        }

        // --- ÉTAPE 1 : Partage du Ticket via Intent Implicite ---
        int shareId = requireContext().getResources().getIdentifier("btnShareTicket", "id", requireContext().getPackageName());
        if (shareId != 0) {
            View btnShare = v.findViewById(shareId);
            if (btnShare != null) {
                btnShare.setOnClickListener(x -> {
                    if (current == null) return;
                    AppDatabase db = AppDatabase.getInstance(requireContext());
                    CampusService s = db.serviceDao().getById(current.serviceId);
                    String serviceName = s != null ? s.name : "Service";
                    String msg = "Mon ticket CampusFlow ISGS Sousse :\n"
                            + "Ticket " + current.number + " (" + serviceName + ")\n"
                            + "Motif : " + (current.motif != null ? current.motif : "Demande") + "\n"
                            + "Suivez l'avancement dans l'application CampusFlow !";

                    // Crée un Intent implicite de partage de texte vers d'autres applications (WhatsApp, Email, etc.)
                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
                    shareIntent.setType("text/plain");
                    shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Mon Ticket CampusFlow " + current.number);
                    shareIntent.putExtra(Intent.EXTRA_TEXT, msg);
                    startActivity(Intent.createChooser(shareIntent, "Partager mon ticket"));
                });
            }
        }

        // --- ÉTAPE 2 : Annulation du Ticket avec Option d'Annulation (Undo) ---
        View btnCancel = v.findViewById(R.id.btnCancel);
        if (btnCancel != null) {
            btnCancel.setOnClickListener(x -> {
                if (current == null) return;
                final Ticket t = current;
                final String previous = t.status;
                TicketManager.cancel(requireContext(), t);
                refresh();
                // Affiche un Snackbar temporaire avec un bouton d'action "Annuler" pour restaurer le ticket
                ((MainActivity) requireActivity()).showSnack("Ticket " + t.number + " annulé", "Annuler", a -> {
                    t.status = previous;
                    AppDatabase.getInstance(requireContext()).ticketDao().update(t);
                    refresh();
                });
            });
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Démarrage de la boucle de polling dès que le fragment est visible
        handler.post(refresher);
    }

    @Override
    public void onPause() {
        super.onPause();
        // Arrêt de la boucle de polling dès que le fragment passe en arrière-plan pour économiser la batterie
        handler.removeCallbacks(refresher);
    }

    /**
     * Interroge la base Room et met à jour dynamiquement tous les indicateurs visuels du ticket.
     */
    private void refresh() {
        if (!isAdded() || root == null) return;
        AppDatabase db = AppDatabase.getInstance(requireContext());
        SessionManager session = new SessionManager(requireContext());

        // Récupère le ticket actif de l'étudiant (Statut 'WAITING' ou 'CALLED')
        current = db.ticketDao().getActiveTicket(session.getUserId());
        View layoutEmpty = root.findViewById(R.id.layoutEmpty);
        View layoutTicket = root.findViewById(R.id.layoutTicket);

        // Si aucun ticket actif : afficher l'état vide et vérifier s'il faut évaluer un ticket précédent
        if (current == null) {
            if (layoutEmpty != null) layoutEmpty.setVisibility(View.VISIBLE);
            if (layoutTicket != null) layoutTicket.setVisibility(View.GONE);
            lastStatus = null;
            askRatingIfNeeded(db, session);
            return;
        }

        if (layoutEmpty != null) layoutEmpty.setVisibility(View.GONE);
        if (layoutTicket != null) layoutTicket.setVisibility(View.VISIBLE);

        CampusService s = db.serviceDao().getById(current.serviceId);
        TextView txtService = root.findViewById(R.id.txtService);
        if (txtService != null && s != null) txtService.setText("Service : " + s.name);

        TextView txtNumber = root.findViewById(R.id.txtNumber);
        if (txtNumber != null) txtNumber.setText((current.priority == 1 ? "★ " : "") + current.number);

        int motifId = requireContext().getResources().getIdentifier("txtMotif", "id", requireContext().getPackageName());
        if (motifId != 0) {
            TextView txtMotif = root.findViewById(motifId);
            if (txtMotif != null) {
                txtMotif.setText("📝 " + (current.motif != null ? current.motif : "Demande administrative"));
            }
        }

        TextView txtPosition = root.findViewById(R.id.txtPosition);
        TextView txtTime = root.findViewById(R.id.txtTime);
        TextView infoTitle = root.findViewById(R.id.txtInfoTitle);
        TextView infoText = root.findViewById(R.id.txtInfoText);
        View btnCancel = root.findViewById(R.id.btnCancel);
        ProgressBar bar = root.findViewById(R.id.progressQueue);

        boolean called = Constants.STATUS_CALLED.equals(current.status);
        if (called) {
            // Statut : CALLED (C'est votre tour)
            if (txtPosition != null) txtPosition.setText("Maintenant");
            if (txtTime != null) txtTime.setText("0 min");
            if (infoTitle != null) infoTitle.setText("C'est votre tour !");
            if (infoText != null && s != null) infoText.setText("Présentez-vous au guichet du service " + s.name + ".");
            if (btnCancel != null) btnCancel.setVisibility(View.GONE);
            if (bar != null) bar.setProgress(100, true);

            // Déclenche une vibration d'alerte si le ticket vient de passer à l'état 'CALLED'
            if (Constants.STATUS_WAITING.equals(lastStatus)) vibrate();
        } else {
            // Statut : WAITING (En attente dans la file)
            int position = db.ticketDao().countAhead(current.serviceId, current.id, current.priority) + 1;
            int total = db.ticketDao().countWaiting(current.serviceId);

            if (txtPosition != null) txtPosition.setText((position == 1 ? "1er" : position + "e") + " / " + total);
            if (txtTime != null && s != null) txtTime.setText((position * s.minutesPerTicket) + " min");

            if (infoTitle != null) {
                if (position <= 2) {
                    infoTitle.setText("Votre tour approche !");
                    if (infoText != null) infoText.setText("Vous êtes " + (position == 1 ? "1er" : "2e") + " dans la file.");
                } else {
                    infoTitle.setText("Patientez, tout est sous contrôle");
                    if (infoText != null) infoText.setText("Cet écran se met à jour automatiquement.");
                }
            }
            if (btnCancel != null) btnCancel.setVisibility(View.VISIBLE);

            // Calcule le pourcentage de progression de la file
            int pct = total <= 0 ? 0 : (int) (100f * (total - position) / total);
            if (bar != null) bar.setProgress(pct, true);
        }

        lastStatus = current.status;
        ((MainActivity) requireActivity()).refreshBadges();
        colorSteps(called);
    }

    /**
     * Propose une boîte de dialogue pour évaluer la qualité du passage au guichet (1 à 5 étoiles).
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
                .setMessage("Comment s'est passé votre passage ? (ticket " + t.number + ")")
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
     * Déclenche une vibration haptique pour prévenir l'étudiant que son tour est arrivé.
     */
    private void vibrate() {
        Vibrator vib = (Vibrator) requireContext().getSystemService(Context.VIBRATOR_SERVICE);
        if (vib == null || !vib.hasVibrator()) return;
        if (Build.VERSION.SDK_INT >= 26) {
            vib.vibrate(VibrationEffect.createOneShot(600, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vib.vibrate(600);
        }
    }

    /**
     * Colore dynamiquement les étapes 1, 2 et 3 selon l'avancement dans le traitement.
     */
    private void colorSteps(boolean called) {
        int blue = ContextCompat.getColor(requireContext(), R.color.blue_primary);
        int green = ContextCompat.getColor(requireContext(), R.color.green_ok);
        int idle = android.graphics.Color.parseColor("#C5D0E8");
        tint(R.id.txtStep1, called ? green : blue);
        tint(R.id.txtStep2, called ? blue : idle);
        tint(R.id.txtStep3, idle);
    }

    private void tint(int id, int color) {
        View v = root.findViewById(id);
        if (v != null) {
            v.setBackgroundTintList(ColorStateList.valueOf(color));
        }
    }
}
