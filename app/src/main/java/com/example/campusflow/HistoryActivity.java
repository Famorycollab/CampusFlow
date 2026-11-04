package com.example.campusflow;

import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.campusflow.adapter.HistoryAdapter;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.Ticket;
import com.example.campusflow.utils.Constants;
import com.example.campusflow.utils.SessionManager;
import com.google.android.material.button.MaterialButtonToggleGroup;
import java.util.ArrayList;
import java.util.List;

/**
 * ====================================================================================
 * COMPOSANT : HistoryActivity (Historique Complet des Tickets)
 * RÔLE :
 * 1. Récupère l'historique complet des tickets créés par l'étudiant depuis Room.
 * 2. Permet le filtrage par groupe de boutons basculables (Tous, Traités, Annulés/Absents).
 * ====================================================================================
 */
public class HistoryActivity extends AppCompatActivity {
    private List<Ticket> all;
    private RecyclerView rv;
    private View txtEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        txtEmpty = findViewById(R.id.txtEmpty);
        rv = findViewById(R.id.recyclerHistory);
        rv.setLayoutManager(new LinearLayoutManager(this));

        // Chargement de la liste des tickets depuis SQLite/Room
        int userId = new SessionManager(this).getUserId();
        all = AppDatabase.getInstance(this).ticketDao().getHistory(userId);

        // Groupe de boutons de filtrage
        MaterialButtonToggleGroup group = findViewById(R.id.toggleFilter);
        group.addOnButtonCheckedListener((g, id, checked) -> {
            if (checked) apply(id);
        });
        group.check(R.id.fAll);
    }

    /**
     * Filtre la liste des tickets selon le filtre sélectionné.
     */
    private void apply(int checkedId) {
        List<Ticket> out = new ArrayList<>();
        for (Ticket t : all) {
            boolean lost = Constants.STATUS_CANCELLED.equals(t.status)
                    || Constants.STATUS_NO_SHOW.equals(t.status);
            if (checkedId == R.id.fAll
                    || (checkedId == R.id.fDone && Constants.STATUS_DONE.equals(t.status))
                    || (checkedId == R.id.fLost && lost)) {
                out.add(t);
            }
        }
        txtEmpty.setVisibility(out.isEmpty() ? View.VISIBLE : View.GONE);
        rv.setAdapter(new HistoryAdapter(this, out));
        rv.scheduleLayoutAnimation();
    }
}
