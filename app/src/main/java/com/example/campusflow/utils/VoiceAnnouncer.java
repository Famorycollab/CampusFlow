package com.example.campusflow.utils;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

/**
 * ====================================================================================
 * COMPOSANT : VoiceAnnouncer (Synthèse Vocale Text-To-Speech)
 * RÔLE :
 * Utilise l'API Android native Text-To-Speech (`TextToSpeech`) pour prononcer à voix haute
 * en français le numéro de ticket appelé par l'agent au guichet (ex: "Ticket A 25, guichet Scolarité").
 * ====================================================================================
 */
public class VoiceAnnouncer {
    private static TextToSpeech tts;

    /** Initialise l'imprimante vocale TextToSpeech en langue française */
    public static void init(Context context) {
        if (tts == null) {
            tts = new TextToSpeech(context.getApplicationContext(), status -> {
                if (status == TextToSpeech.SUCCESS && tts != null) {
                    tts.setLanguage(Locale.FRENCH);
                }
            });
        }
    }

    /** Prononce l'annonce du ticket appelé au guichet */
    public static void announceTicket(Context context, String ticketNumber, String serviceName) {
        init(context);
        String textToSpeak = "Ticket " + formatNumberForSpeech(ticketNumber) + ", veuillez vous présenter au service " + serviceName;
        if (tts != null) {
            tts.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "ANNOUNCE_ID");
        }
    }

    /** Formate le numéro de ticket (A-025) pour une prononciation fluide ("A 25") */
    private static String formatNumberForSpeech(String number) {
        if (number == null) return "";
        return number.replace("-00", " ").replace("-0", " ").replace("-", " ");
    }
}
