package com.example.campusflow.utils;

public class Constants {
    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_AGENT = "AGENT";
    public static final String ROLE_ADMIN = "ADMIN";

    public static final String STATUS_WAITING = "WAITING";
    public static final String STATUS_CALLED = "CALLED";
    public static final String STATUS_DONE = "DONE";
    public static final String STATUS_CANCELLED = "CANCELLED";
    public static final String STATUS_HOLD = "HOLD";
    public static final String STATUS_ABSENT = "ABSENT";
    public static final String STATUS_NO_SHOW = "NO_SHOW";

    public static final String APPT_CONFIRMED = "CONFIRMED";
    public static final String APPT_CANCELLED = "CANCELLED";

    public static final boolean ENFORCE_HOURS = false;

    public static final long CONFIRM_DELAY_MS = 2 * 60 * 1000L;

    public static final String REQ_SUBMITTED = "SUBMITTED";
    public static final String REQ_PROGRESS = "IN_PROGRESS";
    public static final String REQ_VALIDATED = "VALIDATED";
    public static final String REQ_REJECTED = "REJECTED";

    public static String requestLabel(String s) {
        if (s == null) return "Déposée";
        switch (s) {
            case REQ_PROGRESS:  return "En cours";
            case REQ_VALIDATED: return "Validée";
            case REQ_REJECTED:  return "Rejetée";
            default:            return "Déposée";
        }
    }

    public static String requestColor(String s) {
        if (s == null) return "#1E4FBF";
        switch (s) {
            case REQ_PROGRESS:  return "#E08A00";
            case REQ_VALIDATED: return "#1F9D55";
            case REQ_REJECTED:  return "#D64545";
            default:            return "#1E4FBF";
        }
    }

    public static final String[] QUESTIONS = {
            "Quel est le prénom de votre meilleur(e) ami(e) d'enfance ?",
            "Dans quelle ville êtes-vous né(e) ?",
            "Quel est le nom de votre premier établissement scolaire ?"
    };
}
