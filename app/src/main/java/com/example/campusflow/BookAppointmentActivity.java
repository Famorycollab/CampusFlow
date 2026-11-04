package com.example.campusflow;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.Appointment;
import com.example.campusflow.utils.CalendarIntegration;
import com.example.campusflow.utils.Constants;
import com.example.campusflow.utils.NotificationHelper;
import com.example.campusflow.utils.SessionManager;

/**
 * ====================================================================================
 * COMPOSANT : BookAppointmentActivity (Réservation de Rendez-vous)
 * RÔLE :
 * 1. Présentation du calendrier mensuel interactif (Avril 2025).
 * 2. Grille de sélection des créneaux horaires disponibles (08:00 à 11:30).
 * 3. Enregistrement en base Room, notification et synchronisation avec l'agenda Android.
 * ====================================================================================
 */
public class BookAppointmentActivity extends AppCompatActivity {

    private String selectedDate = "2025-04-16";
    private String selectedSlot = "09:00";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_appointment);

        // Bouton retour
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Bouton de confirmation de réservation de créneau
        findViewById(R.id.btnConfirm).setOnClickListener(v -> confirm());
    }

    private void confirm() {
        AppDatabase db = AppDatabase.getInstance(this);
        int userId = new SessionManager(this).getUserId();

        db.appointmentDao().insert(new Appointment(userId, 1, selectedDate, selectedSlot, Constants.APPT_CONFIRMED));
        NotificationHelper.send(this, userId, "Rendez-vous confirmé", "Scolarité le " + selectedDate + " à " + selectedSlot);

        // Synchronise le rendez-vous dans l'agenda natif du téléphone avec un rappel 30 min avant
        CalendarIntegration.addAppointmentToCalendar(this, "Scolarité", selectedDate, selectedSlot);

        Toast.makeText(this, "Rendez-vous confirmé pour le " + selectedDate + " à " + selectedSlot, Toast.LENGTH_LONG).show();
        finish();
    }
}
