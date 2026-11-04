package com.example.campusflow.adapter;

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
 * ====================================================================================
 * ADAPTATEUR RECYCLERVIEW : TicketAdapter
 * RÔLE :
 * Mappe la liste des tickets de la file d'attente (`item_ticket.xml`) pour l'espace Agent.
 * Affiche la priorité (★ Prioritaire) et permet le rappel des tickets suspendus.
 * ====================================================================================
 */
public class TicketAdapter extends RecyclerView.Adapter<TicketAdapter.VH> {

    public interface OnTicketClick {
        void onClick(Ticket t);
    }

    private List<Ticket> items = new ArrayList<>();
    private final OnTicketClick listener;

    public TicketAdapter(OnTicketClick listener) { this.listener = listener; }

    public void setItems(List<Ticket> list) {
        items = list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ticket, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Ticket t = items.get(position);
        h.number.setText(t.number);

        BadgeHelper.forTicket(h.status, t);
        if (Constants.STATUS_HOLD.equals(t.status)) {
            BadgeHelper.apply(h.status, "En pause · toucher pour rappeler", Tone.WARNING);
        }

        if (t.priority == 1) {
            BadgeHelper.apply(h.priority, "★ Prioritaire", Tone.INFO);
        } else {
            h.priority.setVisibility(View.GONE);
        }
        h.itemView.setOnClickListener(v -> listener.onClick(t));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView number, priority, status;
        VH(View v) {
            super(v);
            number = v.findViewById(R.id.txtNumber);
            priority = v.findViewById(R.id.badgePriority);
            status = v.findViewById(R.id.txtStatus);
        }
    }
}
