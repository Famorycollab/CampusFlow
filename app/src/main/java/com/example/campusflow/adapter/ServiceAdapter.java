package com.example.campusflow.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.campusflow.R;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.CampusService;
import com.example.campusflow.utils.ServiceIcons;
import java.util.List;

/**
 * CLASSE : ServiceAdapter (Adaptateur RecyclerView pour le Catalogue des Services)
 * - RecyclerView.Adapter : Classe Android pour lier une liste de données (`CampusService`) à une vue graphique.
 * - ViewHolder : Objet qui met en cache les composants graphiques pour garantir 60 images par seconde.
 */
public class ServiceAdapter extends RecyclerView.Adapter<ServiceAdapter.VH> {

    // Interface de rappel pour gérer le clic sur un service de la liste
    public interface OnServiceClick {
        void onClick(CampusService service); // Méthode appelée au clic
    }

    private final Context context;
    private final List<CampusService> items;
    private final OnServiceClick listener;

    /**
     * CONSTRUCTEUR : Initialise l'adaptateur avec le contexte, la liste des services et l'écouteur.
     */
    public ServiceAdapter(Context context, List<CampusService> items, OnServiceClick listener) {
        this.context = context;   // Contexte d'exécution
        this.items = items;       // Liste des services universitaires
        this.listener = listener; // Écouteur de clic
    }

    /**
     * Crée et gonfle le fichier XML 'item_service.xml' pour chaque ligne.
     */
    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Convertit le XML item_service.xml en objet View Java
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_service, parent, false);
        return new VH(v); // Retourne le ViewHolder initialisé
    }

    /**
     * Lie (Bind) les données d'un objet CampusService aux composants graphiques de la ligne.
     */
    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        // Récupère le service à la position actuelle
        CampusService s = items.get(position);
        
        // Interroge la base Room pour compter le nombre d'étudiants en attente sur ce service
        int waiting = AppDatabase.getInstance(context).ticketDao().countWaiting(s.id);

        // Assigne l'icône correspondante au service (ex: Scolarité, Bourses)
        h.icon.setImageResource(ServiceIcons.forName(s.name));
        
        // Affiche le nom du service (ex: "Scolarité")
        h.name.setText(s.name);
        
        // Affiche l'emplacement physique (ex: "Guichet 1 - 3 · Bâtiment A")
        h.location.setText(s.location);
        
        // Affiche l'état d'ouverture ("Disponible" en vert ou "Fermé" en rouge)
        h.status.setText(s.isOpen ? "Disponible" : "Fermé");
        h.status.setTextColor(ContextCompat.getColor(context, s.isOpen ? R.color.green_ok : R.color.red_alert));
        
        // Affiche le nombre d'en attente ou les horaires si fermé
        h.waiting.setText(s.isOpen ? waiting + " en attente" : s.openTime + " - " + s.closeTime);
        
        // Écouteur de clic sur le service pour prendre un ticket
        h.itemView.setOnClickListener(v -> listener.onClick(s));
    }

    /** Retourne le nombre total de services dans la liste. */
    @Override
    public int getItemCount() { 
        return items.size(); 
    }

    /**
     * CLASSE INTERNE : ViewHolder
     * Met en cache les références des composants visuels de la ligne item_service.xml.
     */
    static class VH extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView name, location, status, waiting;

        VH(View v) {
            super(v);
            icon = v.findViewById(R.id.imgIcon);
            name = v.findViewById(R.id.txtName);
            location = v.findViewById(R.id.txtLocation);
            status = v.findViewById(R.id.txtStatus);
            waiting = v.findViewById(R.id.txtWaiting);
        }
    }
}
