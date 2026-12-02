package com.example.campusflow;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.Appointment;
import com.example.campusflow.utils.Constants;
import com.example.campusflow.utils.NotificationHelper;
import com.example.campusflow.utils.SessionManager;
import com.google.android.material.card.MaterialCardView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * COMPOSANT : BookAppointmentActivity (Réservation de Rendez-vous 100% Physique-Safe)
 * RÔLE :
 * 1. Sélection interactive de la date sur le calendrier mensuel dynamique.
 * 2. Sélection interactive du créneau horaire sur la grille de puces.
 * 3. Enregistrement en base Room SQLite et fermeture propre sans fuite de fenêtre (WindowLeaked).
 */
public class BookAppointmentActivity extends AppCompatActivity {

    private String selectedDate = "";
    private String selectedSlot = "09:00";
    private GridLayout gridSlots, gridCalendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_appointment);

        // Date du jour par défaut au format yyyy-MM-dd
        selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        gridSlots = findViewById(R.id.gridSlots);
        gridCalendar = findViewById(R.id.gridCalendar);

        if (gridCalendar != null) {
            int blue = ContextCompat.getColor(this, R.color.blue_primary);
            int dark = ContextCompat.getColor(this, R.color.text_dark);
            for (int i = 0; i < gridCalendar.getChildCount(); i++) {
                View child = gridCalendar.getChildAt(i);
                if (child instanceof TextView) {
                    TextView tv = (TextView) child;
                    String text = tv.getText().toString().trim();
                    if (!text.isEmpty() && text.matches("\\d+")) {
                        tv.setOnClickListener(v -> {
                            for (int j = 0; j < gridCalendar.getChildCount(); j++) {
                                View c = gridCalendar.getChildAt(j);
                                if (c instanceof TextView) {
                                    ((TextView) c).setBackground(null);
                                    ((TextView) c).setTextColor(dark);
                                }
                            }
                            tv.setBackgroundResource(R.drawable.bg_circle);
                            tv.setBackgroundTintList(android.content.res.ColorStateList.valueOf(blue));
                            tv.setTextColor(Color.WHITE);

                            int day = Integer.parseInt(text);
                            selectedDate = String.format(Locale.US, "2025-05-%02d", day);
                            Toast.makeText(this, "Date choisie : " + selectedDate, Toast.LENGTH_SHORT).show();
                        });
                    }
                }
            }
        }

        if (gridSlots != null) {
            int blue = ContextCompat.getColor(this, R.color.blue_primary);
            int white = Color.WHITE;
            int dark = ContextCompat.getColor(this, R.color.text_dark);
            for (int i = 0; i < gridSlots.getChildCount(); i++) {
                View child = gridSlots.getChildAt(i);
                if (child instanceof MaterialCardView) {
                    MaterialCardView card = (MaterialCardView) child;
                    card.setOnClickListener(v -> {
                        for (int j = 0; j < gridSlots.getChildCount(); j++) {
                            View c = gridSlots.getChildAt(j);
                            if (c instanceof MaterialCardView) {
                                MaterialCardView mc = (MaterialCardView) c;
                                mc.setCardBackgroundColor(white);
                                View inner = mc.getChildAt(0);
                                if (inner instanceof TextView) ((TextView) inner).setTextColor(dark);
                            }
                        }
                        card.setCardBackgroundColor(blue);
                        View inner = card.getChildAt(0);
                        if (inner instanceof TextView) {
                            TextView tv = (TextView) inner;
                            tv.setTextColor(white);
                            selectedSlot = tv.getText().toString().trim();
                        }
                    });
                }
            }
        }

        findViewById(R.id.btnConfirm).setOnClickListener(v -> confirmAppointment());
    }

    private void confirmAppointment() {
        try {
            AppDatabase db = AppDatabase.getInstance(this);
            SessionManager session = new SessionManager(this);
            int userId = session.getUserId();
            if (userId <= 0) userId = 1; // Sécurité utilisateur par défaut

            // 1. Insère le rendez-vous dans la base Room SQLite
            db.appointmentDao().insert(new Appointment(userId, 1, selectedDate, selectedSlot, Constants.APPT_CONFIRMED));

            // 2. Recompense Éco-Responsable +50 CampusPoints
            session.addPoints(50);

            // 3. Notification push locale
            NotificationHelper.send(this, userId, "Rendez-vous confirmé", "Scolarité le " + selectedDate + " à " + selectedSlot);

            // 4. Message Toast de succès immédiat à haute visibilité
            Toast.makeText(this, "🎉 Rendez-vous confirmé pour le " + selectedDate + " à " + selectedSlot + " !", Toast.LENGTH_LONG).show();

            // 5. Renvoie le résultat OK et ferme l'activité proprement sans fuite de fenêtre
            setResult(RESULT_OK);
            finish();

        } catch (Exception e) {
            Toast.makeText(this, "Erreur de réservation : " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
