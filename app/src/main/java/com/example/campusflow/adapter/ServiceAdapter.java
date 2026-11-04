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
 * ====================================================================================
 * ADAPTATEUR RECYCLERVIEW : ServiceAdapter
 * RÔLE :
 * Mappe les guichets/services universitaires (`CampusService`) vers `item_service.xml`.
 * Affiche l'état d'ouverture/fermeture et le nombre d'étudiants actuellement en attente.
 * ====================================================================================
 */
public class ServiceAdapter extends RecyclerView.Adapter<ServiceAdapter.VH> {

    public interface OnServiceClick {
        void onClick(CampusService service);
    }

    private final Context context;
    private final List<CampusService> items;
    private final OnServiceClick listener;

    public ServiceAdapter(Context context, List<CampusService> items, OnServiceClick listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_service, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        CampusService s = items.get(position);
        int waiting = AppDatabase.getInstance(context).ticketDao().countWaiting(s.id);

        h.icon.setImageResource(ServiceIcons.forName(s.name));
        h.name.setText(s.name);
        h.location.setText(s.location);
        h.status.setText(s.isOpen ? "Disponible" : "Fermé");
        h.status.setTextColor(ContextCompat.getColor(context, s.isOpen ? R.color.green_ok : R.color.red_alert));
        h.waiting.setText(s.isOpen ? waiting + " en attente" : s.openTime + " - " + s.closeTime);
        h.itemView.setOnClickListener(v -> listener.onClick(s));
    }

    @Override
    public int getItemCount() { return items.size(); }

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
