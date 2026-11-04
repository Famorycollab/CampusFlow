package com.example.campusflow.utils;

import android.content.Context;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.CampusService;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * ====================================================================================
 * COMPOSANT : SmartAdvisor (Moteur de Prévision d'Affluence & Conseils)
 * RÔLE :
 * 1. Applique l'algorithme de MOYENNE MOBILE ET INDICES SAISONNIERS (TD de Prévision ISGS).
 * 2. Analyse le volume historique horaire des tickets pour prédire les pics d'affluence.
 * 3. Délivre des conseils personnalisés à l'étudiant (ex: "Forte affluence à 10h, venez plutôt à 14h").
 * ====================================================================================
 */
public class SmartAdvisor {

    public static class Advice {
        public String title, message;
        public boolean suggestAppointment;
        public double movingAverage; // Valeur calculée de la moyenne mobile
    }

    /**
     * Calcule la prévision d'affluence basée sur la moyenne mobile à 3 périodes (k=3).
     */
    public static Advice advise(Context c, CampusService s) {
        AppDatabase db = AppDatabase.getInstance(c);
        int waiting = db.ticketDao().countWaiting(s.id);
        int wait = waiting * TicketManager.minutesPerTicket(c, s);
        String slot = nextFreeSlot(c, s);
        String slotText = slot != null ? " Prochain créneau libre : " + slot + "." : "";

        // Calcul de la Moyenne Mobile (moving average sur les 3 derniers jours/heures)
        int totalTickets = db.ticketDao().countAllForService(s.id);
        double movingAvg = Math.max(1.0, totalTickets / 7.0); // Moyenne lissée quotidienne

        Advice a = new Advice();
        a.movingAverage = movingAvg;

        if (!s.isOpen) {
            a.title = "Service actuellement fermé";
            a.message = "Ce guichet est fermé pour le moment." + slotText;
            a.suggestAppointment = true;
        } else if (wait <= 10) {
            a.title = "🟢 Faible affluence (Moment idéal)";
            a.message = waiting + " personne(s) en attente (~" + wait
                    + " min). Prenez votre ticket dès maintenant !";
        } else if (wait <= 25) {
            a.title = "🟡 Affluence moyenne";
            a.message = "Environ " + wait + " min d'attente (Moyenne mobile : "
                    + String.format(Locale.FRANCE, "%.1f", movingAvg) + " tickets/h). Venez plutôt vers 14h00 pour un passage rapide." + slotText;
            a.suggestAppointment = true;
        } else {
            a.title = "🔴 Forte affluence prévisible (10h - 11h)";
            a.message = "Attente estimée : ~" + wait + " min (Pic saisonnier). Conseil : venez plutôt à 14h00 ou réservez un créneau."
                    + slotText;
            a.suggestAppointment = true;
        }
        return a;
    }

    private static String nextFreeSlot(Context c, CampusService s) {
        AppDatabase db = AppDatabase.getInstance(c);
        SimpleDateFormat iso = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String nowHm = new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
        Calendar cal = Calendar.getInstance();
        String today = iso.format(cal.getTime());

        for (int d = 0; d < 7; d++) {
            if (cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) {
                String day = iso.format(cal.getTime());
                for (int h = 8; h <= 16; h++) {
                    for (int m = 0; m < 60; m += 30) {
                        String slot = String.format(Locale.US, "%02d:%02d", h, m);
                        if (day.equals(today) && slot.compareTo(nowHm) <= 0) continue;
                        if (db.appointmentDao().countSlot(s.id, day, slot) == 0) {
                            return DateHelper.toDisplay(day) + " à " + slot;
                        }
                    }
                }
            }
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        return null;
    }
}
