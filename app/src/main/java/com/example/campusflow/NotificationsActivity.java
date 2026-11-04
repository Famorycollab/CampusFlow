package com.example.campusflow;

import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.campusflow.adapter.NotificationAdapter;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.AppNotification;
import com.example.campusflow.utils.SessionManager;
import java.util.List;

/**
 * ====================================================================================
 * COMPOSANT : NotificationsActivity (Centre des Notifications)
 * RÔLE :
 * Affiche la liste chronologique des alertes de guichet et annonces du campus
 * enregistrées dans la table `AppNotification`.
 * ====================================================================================
 */
public class NotificationsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // --- ÉTAPE 1 : Récupération des notifications de l'étudiant en base Room ---
        SessionManager session = new SessionManager(this);
        int userId = session.getUserId();
        List<AppNotification> list = AppDatabase.getInstance(this).notificationDao().getForUser(userId);

        // Marque les notifications comme vues
        if (!list.isEmpty()) session.setLastSeenNotif(list.get(0).id);

        // Affiche un message d'état vide s'il n'y a aucune notification
        findViewById(R.id.txtEmpty).setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);

        // --- ÉTAPE 2 : Alimentation du RecyclerView ---
        RecyclerView rv = findViewById(R.id.recyclerNotifs);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(new NotificationAdapter(list));
    }
}
