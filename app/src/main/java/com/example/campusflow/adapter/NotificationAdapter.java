package com.example.campusflow.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.campusflow.R;
import com.example.campusflow.model.AppNotification;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * CLASSE : NotificationAdapter (Adaptateur RecyclerView pour les Notifications)
 * VOCABULAIRE TECHNIQUE EXPLIQUÉ POUR LE PROFESSEUR :
 * - RecyclerView.Adapter : Classe d'Android pour relier une collection de données (List) 
 *   à un affichage de liste défilante haute performance.
 * - ViewHolder : Modèle interne qui met en cache les vues (TextView) pour éviter 
 *   des appels répétés et coûteux à findViewById().
 * - LayoutInflater : Outil convertissant un fichier XML de mise en page (item_notification.xml) 
 *   en un objet graphique View exploitable en Java.
 */
public class
NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.VH> {

    // Liste des objets de notification à afficher
    private final List<AppNotification> items;
    
    // Formatteur de date pour transformer les horodatages (timestamps) en dates lisibles (ex: 18/05 09:00)
    private final SimpleDateFormat fmt = new SimpleDateFormat("dd/MM HH:mm", Locale.FRANCE);

    /**
     * CONSTRUCTEUR : Initialise l'adaptateur avec la liste des notifications.
     * @param items Liste des notifications de l'utilisateur
     */
    public NotificationAdapter(List<AppNotification> items) { 
        this.items = items; // Assigne la liste reçue
    }

    /**
     * Crée et gonfle (inflate) la vue XML 'item_notification.xml' pour chaque ligne de la liste.
     * @param parent Le conteneur parent (RecyclerView)
     * @param viewType Type de vue (utile si plusieurs types de lignes)
     * @return Une instance du ViewHolder contenant la vue gonflée
     */
    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Convertit le fichier XML item_notification.xml en objet View Java
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new VH(v); // Retourne le ViewHolder initialisé
    }

    /**
     * Associe (Bind) les données d'une notification aux composants graphiques de la ligne.
     * @param h Le ViewHolder contenant les TextView
     * @param position L'index de l'élément dans la liste
     */
    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        // Récupère la notification à la position actuelle
        AppNotification n = items.get(position);
        
        // Remplit le titre de la notification (ex: "C'est votre tour !")
        h.title.setText(n.title);
        
        // Remplit le message détaillé de la notification
        h.message.setText(n.message);
        
        // Formatte et affiche la date de création de l'alerte
        h.date.setText(fmt.format(new Date(n.createdAt)));
    }

    /**
     * Retourne le nombre total d'éléments présents dans la liste.
     */
    @Override
    public int getItemCount() { 
        return items.size(); // Retourne la taille de la collection
    }

    /**
     * CLASSE INTERNE : ViewHolder
     * Stocke les références des composants graphiques (TextView) de la ligne 
     * pour optimiser la mémoire RAM et éviter les appels répétés à findViewById().
     */
    static class VH extends RecyclerView.ViewHolder {
        TextView title, message, date; // Composants texte de la ligne

        /**
         * Constructeur du ViewHolder : Lie les variables Java aux IDs du fichier XML item_notification.xml
         */
        VH(View v) {
            super(v);
            title = v.findViewById(R.id.txtTitle);     // Référence au titre de la notification
            message = v.findViewById(R.id.txtMessage); // Référence au message de la notification
            date = v.findViewById(R.id.txtDate);       // Référence à la date de l'alerte
        }
    }
}
