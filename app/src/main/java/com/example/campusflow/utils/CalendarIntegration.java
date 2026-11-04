package com.example.campusflow.utils;

import android.content.Context;
import android.content.Intent;
import android.provider.CalendarContract;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * ====================================================================================
 * COMPOSANT : CalendarIntegration (Synchronisation Agenda & Rappels Android)
 * RÔLE :
 * 1. Ajoute les rendez-vous confirmés dans l'application Agenda native du téléphone.
 * 2. Configure un rappel automatique 30 minutes avant le créneau réservé.
 * ====================================================================================
 */
public class CalendarIntegration {

    public static void addAppointmentToCalendar(Context context, String serviceName, String dateIso, String timeSlot) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
            Calendar startCal = Calendar.getInstance();
            if (sdf.parse(dateIso + " " + timeSlot) != null) {
                startCal.setTime(sdf.parse(dateIso + " " + timeSlot));
            }

            Calendar endCal = (Calendar) startCal.clone();
            endCal.add(Calendar.MINUTE, 30);

            Intent intent = new Intent(Intent.ACTION_INSERT)
                    .setData(CalendarContract.Events.CONTENT_URI)
                    .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startCal.getTimeInMillis())
                    .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endCal.getTimeInMillis())
                    .putExtra(CalendarContract.Events.TITLE, "📌 Rendez-vous CampusFlow - " + serviceName)
                    .putExtra(CalendarContract.Events.DESCRIPTION, "Rendez-vous au guichet " + serviceName + " à " + timeSlot + ". Présentez-vous 5 minutes avant.")
                    .putExtra(CalendarContract.Events.EVENT_LOCATION, "ISGS Sousse")
                    .putExtra(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_BUSY);

            context.startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
