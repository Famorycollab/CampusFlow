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
import com.example.campusflow.model.CampusService;
import com.example.campusflow.model.Ticket;
import com.example.campusflow.utils.BadgeHelper;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * ====================================================================================
 * ADAPTATEUR RECYCLERVIEW : HistoryAdapter
 * RÔLE :
 * Affiche l'historique complet des tickets passés de l'étudiant (`item_history.xml`)
 * avec date, heure, nom du guichet et badge de statut coloré.
 * ====================================================================================
 */
public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.VH> {
    private final Context context;
    private final List<Ticket> items;
    private final SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    public HistoryAdapter(Context context, List<Ticket> items) {
        this.context = context;
        this.items = items;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Ticket t = items.get(position);
        CampusService s = AppDatabase.getInstance(context).serviceDao().getById(t.serviceId);

        h.number.setText(t.number);
        h.info.setText((s != null ? s.name : "Service") + " · " + fmt.format(new Date(t.createdAt)));
        BadgeHelper.forTicket(h.status, t);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView number, info, status;
        VH(View v) {
            super(v);
            number = v.findViewById(R.id.txtNumber);
            info = v.findViewById(R.id.txtInfo);
            status = v.findViewById(R.id.txtStatus);
        }
    }
}
