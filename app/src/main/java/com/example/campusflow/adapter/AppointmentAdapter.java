package com.example.campusflow.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.campusflow.R;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.Appointment;
import com.example.campusflow.model.CampusService;
import java.util.List;

/**
 * ====================================================================================
 * ADAPTATEUR RECYCLERVIEW : AppointmentAdapter
 * RÔLE :
 * 1. Mappe la liste des rendez-vous (`Appointment`) vers l'affichage graphique `item_appointment.xml`.
 * 2. Utilise le Pattern ViewHolder (`VH`) pour recycler les vues et optimiser la mémoire RAM.
 * 3. Écoute l'action d'annulation pour supprimer un rendez-vous.
 * ====================================================================================
 */
public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.VH> {

    // Interface de rappel (Callback) pour notifier le Fragment lors du clic sur Annuler
    public interface OnCancelClick {
        void onCancel(Appointment appointment);
    }

    private final Context context;
    private final List<Appointment> items;
    private final OnCancelClick listener;

    public AppointmentAdapter(Context context, List<Appointment> items, OnCancelClick listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    /**
     * Crée et gonfle (inflate) la vue XML `item_appointment.xml` pour un élément de liste.
     */
    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_appointment, parent, false);
        return new VH(v);
    }

    /**
     * Blesse et lie les données de l'objet `Appointment` aux composants graphiques du ViewHolder.
     */
    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Appointment a = items.get(position);
        CampusService s = AppDatabase.getInstance(context).serviceDao().getById(a.serviceId);

        h.service.setText(s != null ? s.name : "Service");
        h.when.setText("Le " + a.day + " à " + a.slot);
        h.cancel.setOnClickListener(v -> listener.onCancel(a));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /**
     * ViewHolder : Conserve les références vers les composants XML pour éviter les findViewById répétitifs.
     */
    static class VH extends RecyclerView.ViewHolder {
        TextView service, when, cancel;
        VH(View v) {
            super(v);
            service = v.findViewById(R.id.txtService);
            when = v.findViewById(R.id.txtWhen);
            cancel = v.findViewById(R.id.btnCancel);
        }
    }
}
