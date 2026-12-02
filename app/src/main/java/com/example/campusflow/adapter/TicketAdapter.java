package com.example.campusflow.adapter;

// Importations nécessaires pour les vues, les adaptateurs et les modèles
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.campusflow.R;
import com.example.campusflow.model.Ticket;
import com.example.campusflow.utils.BadgeHelper;
import com.example.campusflow.utils.BadgeHelper.Tone;
import com.example.campusflow.utils.Constants;
import java.util.ArrayList;
import java.util.List;

/**
 * CLASSE : TicketAdapter (Adaptateur RecyclerView pour la File d'Attente Agent)
 * - RecyclerView.Adapter : Classe Android qui gère une liste dynamique de données.
 * - ViewHolder : Classe interne qui met en cache les éléments graphiques (TextView) 
 *   pour éviter les appels répétés à findViewById() et garantir 60 images par seconde.
 */
public class TicketAdapter extends RecyclerView.Adapter<TicketAdapter.VH> {

    // Interface de rappel (Callback) pour gérer les clics sur un ticket de la liste
    public interface OnTicketClick {
        void onClick(Ticket t); // Méthode appelée lorsqu'un agent touche un ticket
    }

    // Liste des objets Ticket à afficher dans le RecyclerView
    private List<Ticket> items = new ArrayList<>();
    
    // Écouteur d'événement de clic
    private final OnTicketClick listener;

    /**
     * CONSTRUCTEUR : Initialise l'adaptateur avec son écouteur de clic.
     * @param listener Callback de clic sur un ticket
     */
    public TicketAdapter(OnTicketClick listener) { 
        this.listener = listener; // Assigne l'écouteur reçu
    }

    /**
     * Met à jour la liste des tickets et notifie le RecyclerView pour qu'il se redessine.
     * @param list Nouvelle liste de tickets de la file d'attente
     */
    public void setItems(List<Ticket> list) {
        items = list; // Remplace l'ancienne liste par la nouvelle
        notifyDataSetChanged(); // Notifie l'adaptateur du changement de données
    }

    /**
     * Crée et gonfle (inflate) le fichier XML 'item_ticket.xml' pour chaque ligne.
     */
    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Convertit le fichier XML item_ticket.xml en objet View Java
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ticket, parent, false);
        return new VH(v); // Retourne le ViewHolder initialisé
    }

    /**
     * Lie (Bind) les données d'un objet Ticket aux composants graphiques de la ligne.
     */
    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        // Récupère le ticket à la position actuelle dans la liste
        Ticket t = items.get(position);
        
        // Affiche le numéro du ticket (ex: A-025)
        h.number.setText(t.number);

        // Applique le style de badge selon le statut du ticket
        BadgeHelper.forTicket(h.status, t);
        
        // Si le ticket est en pause (HOLD), affiche un badge spécial invitant à le rappeler
        if (Constants.STATUS_HOLD.equals(t.status)) {
            BadgeHelper.apply(h.status, "En pause · toucher pour rappeler", Tone.WARNING);
        }

        // Si le ticket est prioritaire (PMR), affiche le badge prioritaire
        if (t.priority == 1) {
            BadgeHelper.apply(h.priority, "★ Prioritaire", Tone.INFO);
        } else {
            h.priority.setVisibility(View.GONE); // Masque le badge si non prioritaire
        }
        
        // Écouteur de clic sur toute la ligne du ticket (pour rappeler ou gérer le ticket)
        h.itemView.setOnClickListener(v -> listener.onClick(t));
    }

    /**
     * Retourne le nombre total d'éléments dans la file d'attente.
     */
    @Override
    public int getItemCount() { 
        return items.size(); // Retourne la taille de la liste
    }

    /**
     * CLASSE INTERNE : ViewHolder
     * Stocke les références des composants graphiques (TextView) pour optimiser les performances.
     */
    static class VH extends RecyclerView.ViewHolder {
        TextView number, priority, status; // Composants texte de la ligne

        /**
         * Constructeur du ViewHolder : Fait le lien avec les IDs du fichier XML item_ticket.xml
         */
        VH(View v) {
            super(v);
            number = v.findViewById(R.id.txtNumber);       // Référence au numéro du ticket
            priority = v.findViewById(R.id.badgePriority); // Référence au badge de priorité
            status = v.findViewById(R.id.txtStatus);       // Référence au statut du ticket
        }
    }
}
