package com.example.campusflow.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * CLASSE : DateHelper (Gestionnaire de Formats de Dates et d'Horaires)
 * - SimpleDateFormat : Classe Java pour formater des objets Date en chaînes de caractères textuelles (ex: "yyyy-MM-dd").
 * - Calendar : Classe Java manipulant les composants temporels (Année, Mois, Jour, Heure, Minute).
 */
public class DateHelper {

    /**
     * Retourne la date courante du jour au format ISO (yyyy-MM-dd).
     * @return La date formatée (ex: "2025-05-18")
     */
    public static String todayIso() {
        // Crée un formateur ISO yyyy-MM-dd et l'applique à l'instant présent (new Date())
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    /**
     * Convertit une date ISO (yyyy-MM-dd) en format d'affichage français (dd/MM/yyyy).
     * @param iso Date en chaîne au format ISO
     * @return Date formatée en français (ex: "18/05/2025")
     */
    public static String toDisplay(String iso) {
        try {
            // Analyse la chaîne ISO pour la transformer en objet Date
            Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso);
            // Formate l'objet Date en format français dd/MM/yyyy
            return new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(d);
        } catch (ParseException e) {
            return iso; // En cas d'erreur de conversion, retourne la chaîne originale
        }
    }

    /**
     * Vérifie la validité d'une chaîne horaire au format HH:mm via une expression régulière (Regex).
     * @param s Chaîne d'heure à vérifier (ex: "08:30")
     * @return Vrai si le format est valide, Faux sinon
     */
    public static boolean isValidTime(String s) {
        // Expression régulière : Heure entre 00 et 23, Minutes entre 00 et 59
        return s != null && s.matches("([01]\\d|2[0-3]):[0-5]\\d");
    }

    /**
     * Vérifie si l'heure courante se trouve dans la plage horaire d'ouverture du guichet.
     * @param open Heure d'ouverture (ex: "08:00")
     * @param close Heure de fermeture (ex: "16:30")
     * @return Vrai si le guichet est actuellement ouvert, Faux le dimanche ou hors horaires
     */
    public static boolean isWithinHours(String open, String close) {
        // Récupère l'instant présent via l'objet Calendar
        Calendar now = Calendar.getInstance();
        
        // Fermé le dimanche
        if (now.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) return false;
        
        // Formate l'heure et la minute actuelles au format HH:mm
        String t = String.format(Locale.US, "%02d:%02d",
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE));
                
        // Compare lexicographiquement les chaînes d'heures
        return t.compareTo(open) >= 0 && t.compareTo(close) < 0;
    }
}
