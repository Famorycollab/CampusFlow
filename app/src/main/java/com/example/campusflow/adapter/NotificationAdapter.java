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
 * ====================================================================================
 * ADAPTATEUR RECYCLERVIEW : NotificationAdapter
 * RÔLE :
 * Mappe la liste des notifications (`AppNotification`) vers la vue `item_notification.xml`
 * pour afficher les alertes de passage au guichet et annonces du campus.
 * ====================================================================================
 */
public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.VH> {
    private final List<AppNotification> items;
    private final SimpleDateFormat fmt = new SimpleDateFormat("dd/MM HH:mm", Locale.FRANCE);

    public NotificationAdapter(List<AppNotification> items) { this.items = items; }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        AppNotification n = items.get(position);
        h.title.setText(n.title);
        h.message.setText(n.message);
        h.date.setText(fmt.format(new Date(n.createdAt)));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, message, date;
        VH(View v) {
            super(v);
            title = v.findViewById(R.id.txtTitle);
            message = v.findViewById(R.id.txtMessage);
            date = v.findViewById(R.id.txtDate);
        }
    }
}
