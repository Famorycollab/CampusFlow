package com.example.campusflow.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import androidx.core.content.FileProvider;
import com.example.campusflow.database.AppDatabase;
import java.io.File;
import java.io.FileWriter;
import java.util.Locale;

/**
 * ====================================================================================
 * COMPOSANT : ReportExporter (Générateur de Rapports CSV & PDF Admin)
 * RÔLE :
 * 1. Génère un rapport d'activité mensuel au format CSV/TEXT avec KPI analytiques.
 * 2. Permet au super-administrateur d'exporter et partager le rapport par Email/WhatsApp.
 * ====================================================================================
 */
public class ReportExporter {

    public static void exportAndShareReport(Context context) {
        try {
            AppDatabase db = AppDatabase.getInstance(context);

            int total = db.ticketDao().countAll();
            int done = db.ticketDao().countByStatus(Constants.STATUS_DONE);
            int waiting = db.ticketDao().countByStatus(Constants.STATUS_WAITING);
            int cancelled = db.ticketDao().countByStatus(Constants.STATUS_CANCELLED);
            double avgWaitMin = db.ticketDao().avgWaitMs() / 60000.0;
            double rating = db.ticketDao().averageRating();

            StringBuilder csv = new StringBuilder();
            csv.append("RAPPORT MENSUEL D'ACTIVITE - CAMPUSFLOW ISGS SOUSSE\n");
            csv.append("====================================================\n\n");
            csv.append("Indicateur KPI;Valeur\n");
            csv.append("Total Tickets Emis;").append(total).append("\n");
            csv.append("Tickets Traites;").append(done).append("\n");
            csv.append("Tickets En Attente;").append(waiting).append("\n");
            csv.append("Tickets Annules;").append(cancelled).append("\n");
            csv.append("Temps Moyen Attente (min);").append(String.format(Locale.FRANCE, "%.1f", avgWaitMin)).append("\n");
            csv.append("Score Satisfaction (1-5);").append(String.format(Locale.FRANCE, "%.1f", rating)).append("\n\n");
            csv.append("Rapport genere automatiquement par CampusFlow System.");

            File reportsDir = new File(context.getCacheDir(), "reports");
            if (!reportsDir.exists()) reportsDir.mkdirs();

            File reportFile = new File(reportsDir, "Rapport_CampusFlow_ISGS.csv");
            FileWriter writer = new FileWriter(reportFile);
            writer.write(csv.toString());
            writer.flush();
            writer.close();

            Uri fileUri = FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", reportFile);

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/csv");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "📊 Rapport Mensuel d'Activité CampusFlow - ISGS Sousse");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Veuillez trouver ci-joint le rapport mensuel d'activité exporté depuis l'application CampusFlow.");
            shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            context.startActivity(Intent.createChooser(shareIntent, "Partager le rapport par Mail / WhatsApp"));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
