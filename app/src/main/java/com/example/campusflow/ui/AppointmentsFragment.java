package com.example.campusflow.ui;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.campusflow.BookAppointmentActivity;
import com.example.campusflow.MainActivity;
import com.example.campusflow.R;
import com.example.campusflow.adapter.AppointmentAdapter;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.database.AppointmentDao;
import com.example.campusflow.model.Appointment;
import com.example.campusflow.utils.Constants;
import com.example.campusflow.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;

/**
 * COMPOSANT : AppointmentsFragment (Onglet Liste des Rendez-vous Étudiant)
 * RÔLE :
 * 1. Affiche la liste complète des rendez-vous confirmés de l'étudiant.
 * 2. Permet l'annulation de rendez-vous par glissement (Swipe to Dismiss) ou clic.
 * 3. Donne accès à l'écran de réservation `BookAppointmentActivity`.
 */
public class AppointmentsFragment extends Fragment {
    private RecyclerView rv;
    private View txtEmpty;
    private final List<Appointment> data = new ArrayList<>();
    private AppointmentAdapter adapter;

    public AppointmentsFragment() { super(R.layout.fragment_appointments); }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        rv = v.findViewById(R.id.recyclerAppointments);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        txtEmpty = v.findViewById(R.id.txtEmpty);

        adapter = new AppointmentAdapter(requireContext(), data, this::cancelAppointment);
        rv.setAdapter(adapter);

        v.findViewById(R.id.btnBook).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), BookAppointmentActivity.class)));

        // Swipe pour annuler un rendez-vous
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView r, @NonNull RecyclerView.ViewHolder a,
                                  @NonNull RecyclerView.ViewHolder b) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int direction) {
                int pos = vh.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) cancelAppointment(data.get(pos));
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView r,
                                    @NonNull RecyclerView.ViewHolder vh, float dX, float dY,
                                    int state, boolean active) {
                View item = vh.itemView;
                Paint p = new Paint();
                p.setColor(ContextCompat.getColor(requireContext(), R.color.red_soft));
                if (dX > 0) {
                    c.drawRect(item.getLeft(), item.getTop(), item.getLeft() + dX, item.getBottom(), p);
                } else if (dX < 0) {
                    c.drawRect(item.getRight() + dX, item.getTop(), item.getRight(), item.getBottom(), p);
                }
                super.onChildDraw(c, r, vh, dX, dY, state, active);
            }
        }).attachToRecyclerView(rv);
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        int userId = new SessionManager(requireContext()).getUserId();
        data.clear();
        data.addAll(AppDatabase.getInstance(requireContext())
                .appointmentDao().getAllConfirmedForUser(userId));
        adapter.notifyDataSetChanged();
        txtEmpty.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);
        rv.scheduleLayoutAnimation();
        ((MainActivity) requireActivity()).refreshBadges();
    }

    private void cancelAppointment(Appointment a) {
        int pos = data.indexOf(a);
        if (pos < 0) return;
        AppointmentDao dao = AppDatabase.getInstance(requireContext()).appointmentDao();

        a.status = Constants.APPT_CANCELLED;
        dao.update(a);
        data.remove(pos);
        adapter.notifyItemRemoved(pos);
        txtEmpty.setVisibility(data.isEmpty() ? View.VISIBLE : View.GONE);

        MainActivity main = (MainActivity) requireActivity();
        main.refreshBadges();
        main.showSnack("Rendez-vous annulé", "Annuler", x -> {
            a.status = Constants.APPT_CONFIRMED;
            dao.update(a);
            load();
        });
    }
}
