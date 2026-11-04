package com.example.campusflow.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateHelper {
    public static String todayIso() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public static String toDisplay(String iso) {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso);
            return new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(d);
        } catch (ParseException e) {
            return iso;
        }
    }

    public static boolean isValidTime(String s) {
        return s != null && s.matches("([01]\\d|2[0-3]):[0-5]\\d");
    }

    public static boolean isWithinHours(String open, String close) {
        Calendar now = Calendar.getInstance();
        if (now.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) return false;
        String t = String.format(Locale.US, "%02d:%02d",
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE));
        return t.compareTo(open) >= 0 && t.compareTo(close) < 0;
    }
}
