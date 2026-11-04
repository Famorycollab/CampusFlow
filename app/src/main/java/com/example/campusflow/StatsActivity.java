package com.example.campusflow;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.database.DataSeeder;
import com.example.campusflow.model.CampusService;
import com.example.campusflow.utils.Constants;
import com.example.campusflow.utils.DateHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * ====================================================================================
 * COMPOSANT : StatsActivity (Statistiques & Graphiques d'Activité)
 * RÔLE :
 * 1. Présente les KPI statistiques globaux (attente moyenne, heure de pointe, service top).
 * 2. Dessine dynamiquement un histogramme d'activité sur 7 jours avec `LinearLayout` et `View`.
 * 3. Génération de données d'historique de démonstration (DataSeeder).
 * ====================================================================================
 */
public class StatsActivity extends AppCompatActivity {
    private AppDatabase db;
    private GridLayout gridKpi;
    private LinearLayout layoutChart, layoutTable;
    private String report = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        db = AppDatabase.getInstance(this);
        gridKpi = findViewById(R.id.gridKpi);
        layoutChart = findViewById(R.id.layoutChart);
        layoutTable = findViewById(R.id.layoutTable);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Partager le rapport par Intent
        findViewById(R.id.btnShare).setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_SUBJECT, "Rapport CampusFlow");
            i.putExtra(Intent.EXTRA_TEXT, report);
            startActivity(Intent.createChooser(i, "Partager le rapport"));
        });

        // Générer des données d'historique pour la démonstration devant le prof
        findViewById(R.id.btnDemo).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Données de démonstration")
                        .setMessage("Ajoute environ 120 tickets sur les 7 derniers jours pour illustrer les statistiques. À utiliser uniquement pour la démonstration.")
                        .setPositiveButton("Générer", (d, w) -> {
                            DataSeeder.generateHistory(this);
                            load();
                        })
                        .setNegativeButton("Annuler", null)
                        .show());

        findViewById(R.id.btnClearDemo).setOnClickListener(v -> {
            db.ticketDao().deleteDemoHistory();
            load();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        gridKpi.removeAllViews();
        layoutChart.removeAllViews();
        layoutTable.removeAllViews();

        int total = db.ticketDao().countAll();
        int done = db.ticketDao().countByStatus(Constants.STATUS_DONE);
        int cancelled = db.ticketDao().countByStatus(Constants.STATUS_CANCELLED);
        int noShow = db.ticketDao().countByStatus(Constants.STATUS_ABSENT);
        String avgWait = formatDuration(db.ticketDao().avgWaitMs());
        String peak = peakHour();
        String top = topService();
        String rate = total == 0 ? "0 %" : Math.round(100f * cancelled / total) + " %";
        String sat = db.ticketDao().countRated() == 0 ? "—"
                : String.format(Locale.FRANCE, "%.1f / 5", db.ticketDao().averageRating());

        addKpi(avgWait, "Attente moyenne");
        addKpi(peak, "Heure de pointe");
        addKpi(top, "Service le plus demandé");
        addKpi(rate, "Taux d'annulation");
        addKpi(String.valueOf(noShow), "Absences");
        addKpi(sat, "Satisfaction");

        StringBuilder sb = new StringBuilder();
        sb.append("Rapport CampusFlow du ").append(DateHelper.toDisplay(DateHelper.todayIso())).append("\n\n");
        sb.append("Indicateur;Valeur\n");
        sb.append("Tickets délivrés;").append(total).append("\n");
        sb.append("Tickets traités;").append(done).append("\n");
        sb.append("Tickets annulés;").append(cancelled).append("\n");
        sb.append("Absences;").append(noShow).append("\n");
        sb.append("Attente moyenne;").append(avgWait).append("\n");
        sb.append("Heure de pointe;").append(peak).append("\n");
        sb.append("Satisfaction;").append(sat).append("\n\n");
        sb.append("Service;Tickets;Traités;Annulés;Absents\n");

        drawChart();

        for (CampusService s : db.serviceDao().getAll()) {
            int n = db.ticketDao().countAllForService(s.id);
            int d = db.ticketDao().countByServiceAndStatus(s.id, Constants.STATUS_DONE);
            int c = db.ticketDao().countByServiceAndStatus(s.id, Constants.STATUS_CANCELLED);
            int a = db.ticketDao().countByServiceAndStatus(s.id, Constants.STATUS_ABSENT);

            TextView t = new TextView(this);
            t.setText(s.name + "\n" + n + " tickets · " + d + " traités · " + c + " annulés · " + a + " absents");
            t.setTextColor(ContextCompat.getColor(this, R.color.text_dark));
            t.setPadding(0, dp(6), 0, dp(6));
            layoutTable.addView(t);

            sb.append(s.name).append(";").append(n).append(";").append(d)
                    .append(";").append(c).append(";").append(a).append("\n");
        }
        report = sb.toString();
    }

    /**
     * Dessine dynamiquement l'histogramme des 7 derniers jours.
     */
    private void drawChart() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.DAY_OF_YEAR, -6);

        SimpleDateFormat fmt = new SimpleDateFormat("EEE", Locale.FRANCE);
        int[] counts = new int[7];
        String[] labels = new String[7];
        int max = 1;
        for (int i = 0; i < 7; i++) {
            long from = cal.getTimeInMillis();
            labels[i] = fmt.format(cal.getTime());
            cal.add(Calendar.DAY_OF_YEAR, 1);
            counts[i] = db.ticketDao().countBetween(from, cal.getTimeInMillis());
            max = Math.max(max, counts[i]);
        }

        int maxBarPx = dp(140);
        for (int i = 0; i < 7; i++) {
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);

            TextView value = new TextView(this);
            value.setText(String.valueOf(counts[i]));
            value.setTextSize(11);
            value.setGravity(Gravity.CENTER);
            value.setTextColor(ContextCompat.getColor(this, R.color.text_muted));

            int h = counts[i] == 0 ? dp(2) : Math.max(dp(4), maxBarPx * counts[i] / max);
            View bar = new View(this);
            bar.setBackgroundColor(ContextCompat.getColor(this, R.color.blue_primary));

            TextView label = new TextView(this);
            label.setText(labels[i]);
            label.setTextSize(11);
            label.setGravity(Gravity.CENTER);
            label.setTextColor(ContextCompat.getColor(this, R.color.text_dark));

            col.addView(value, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            col.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, h));
            col.addView(label, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            lp.setMargins(dp(3), 0, dp(3), 0);
            layoutChart.addView(col, lp);
        }
    }

    private void addKpi(String value, String label) {
        View v = getLayoutInflater().inflate(R.layout.view_stat, gridKpi, false);
        TextView tv = v.findViewById(R.id.txtValue);
        tv.setText(value);
        tv.setTextSize(value.length() > 8 ? 17 : 26);
        ((TextView) v.findViewById(R.id.txtLabel)).setText(label);
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED),
                GridLayout.spec(GridLayout.UNDEFINED, 1f));
        lp.width = 0;
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        gridKpi.addView(v, lp);
    }

    private String peakHour() {
        List<Long> all = db.ticketDao().getAllCreatedAt();
        if (all.isEmpty()) return "—";
        int[] hours = new int[24];
        Calendar c = Calendar.getInstance();
        for (long t : all) {
            c.setTimeInMillis(t);
            hours[c.get(Calendar.HOUR_OF_DAY)]++;
        }
        int best = 0;
        for (int i = 1; i < 24; i++) {
            if (hours[i] > hours[best]) best = i;
        }
        return String.format(Locale.US, "%02dh-%02dh", best, best + 1);
    }

    private String topService() {
        String best = "—";
        int max = 0;
        for (CampusService s : db.serviceDao().getAll()) {
            int n = db.ticketDao().countAllForService(s.id);
            if (n > max) {
                max = n;
                best = s.name;
            }
        }
        return best;
    }

    private String formatDuration(double ms) {
        if (ms <= 0) return "—";
        long sec = Math.round(ms / 1000.0);
        if (sec < 60) return sec + " s";
        return String.format(Locale.US, "%d min %02d s", sec / 60, sec % 60);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}
