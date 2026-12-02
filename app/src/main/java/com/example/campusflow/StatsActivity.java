package com.example.campusflow;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Bundle;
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
 * CLASSE : StatsActivity (Statistiques Avancées & Graphiques Canvas 2D)
 * - onDraw(Canvas canvas) : Méthode graphique d'Android pour dessiner des formes géométriques
 *   et des courbes mathématiques directement sur l'écran (Line Chart & Scatter Plot).
 * - Paint & Path : Outils graphiques pour définir la couleur, l'épaisseur du trait et tracer le chemin.
 * - DataSeeder.generateHistory() : Générateur de 120 tickets factices pour illustrer les statistiques.
 */
public class StatsActivity extends AppCompatActivity {

    // Déclaration des variables de la base de données et des conteneurs graphiques
    private AppDatabase db;
    private GridLayout gridKpi;
    private LinearLayout layoutChart, layoutTable;
    private String report = "";

    /**
     * CYCLE DE VIE : onCreate
     * Initialise l'activité de statistiques et configure les boutons de partage et de démo.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats); // Associe ce code au fichier XML 'activity_stats.xml'

        // 1. Récupération de l'instance de la base de données Room
        db = AppDatabase.getInstance(this);
        
        // 2. Liaison des vues graphiques par leur ID
        gridKpi = findViewById(R.id.gridKpi);
        layoutChart = findViewById(R.id.layoutChart);
        layoutTable = findViewById(R.id.layoutTable);

        // 3. Bouton retour en arrière
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // 4. Bouton de partage du rapport statistique via un Intent implicite (texte brut)
        findViewById(R.id.btnShare).setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_SUBJECT, "Rapport CampusFlow");
            i.putExtra(Intent.EXTRA_TEXT, report);
            startActivity(Intent.createChooser(i, "Partager le rapport"));
        });

        // 5. Bouton de génération de données de démonstration (120 tickets sur 7 jours)
        findViewById(R.id.btnDemo).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Données de démonstration")
                        .setMessage("Ajoute environ 120 tickets sur les 7 derniers jours pour illustrer les statistiques.")
                        .setPositiveButton("Générer", (d, w) -> {
                            DataSeeder.generateHistory(this); // Appelle le générateur d'historique
                            load(); // Recharge les statistiques à l'écran
                        })
                        .setNegativeButton("Annuler", null)
                        .show());

        // 6. Bouton pour effacer les données de démonstration
        findViewById(R.id.btnClearDemo).setOnClickListener(v -> {
            db.ticketDao().deleteDemoHistory();
            load();
        });
    }

    /**
     * CYCLE DE VIE : onResume
     * Recharge toutes les statistiques dès que l'écran redevient visible.
     */
    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    /**
     * Interroge la base de données Room pour calculer les KPIs, dessiner le graphique et remplir le tableau.
     */
    private void load() {
        // Nettoie les anciens conteneurs pour éviter les doublons
        gridKpi.removeAllViews();
        layoutChart.removeAllViews();
        layoutTable.removeAllViews();

        // Requêtes SQL DAO pour extraire les indicateurs clés (KPIs)
        int total = db.ticketDao().countAll(); // Total de tickets
        int done = db.ticketDao().countByStatus(Constants.STATUS_DONE); // Tickets traités
        int cancelled = db.ticketDao().countByStatus(Constants.STATUS_CANCELLED); // Annulés
        int noShow = db.ticketDao().countByStatus(Constants.STATUS_ABSENT); // Absents
        
        String avgWait = formatDuration(db.ticketDao().avgWaitMs()); // Attente moyenne
        String peak = peakHour(); // Heure de pointe
        String top = topService(); // Service le plus demandé
        
        // Calcul du taux d'annulation en pourcentage
        String rate = total == 0 ? "0 %" : Math.round(100f * cancelled / total) + " %";
        
        // Note moyenne de satisfaction
        String sat = db.ticketDao().countRated() == 0 ? "—"
                : String.format(Locale.FRANCE, "%.1f / 5", db.ticketDao().averageRating());

        // Ajout des cartes KPI dans la grille
        addKpi(avgWait, "Attente moyenne");
        addKpi(peak, "Heure de pointe");
        addKpi(top, "Service le plus demandé");
        addKpi(rate, "Taux d'annulation");
        addKpi(String.valueOf(noShow), "Absences");
        addKpi(sat, "Satisfaction");

        // Construction du texte brut du rapport pour le partage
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

        // Dessine la courbe de tendance et le nuage de points Canvas
        drawChartAndScatter();

        // Parcourt tous les services pour afficher les statistiques détaillées par guichet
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
     * Prépare les données sur 7 jours et ajoute la vue personnalisée LineAndScatterChartView.
     */
    private void drawChartAndScatter() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        cal.add(Calendar.DAY_OF_YEAR, -6); // Remonte à 6 jours en arrière

        SimpleDateFormat fmt = new SimpleDateFormat("EEE", Locale.FRANCE);
        int[] counts = new int[7];
        String[] labels = new String[7];
        for (int i = 0; i < 7; i++) {
            long from = cal.getTimeInMillis();
            labels[i] = fmt.format(cal.getTime());
            cal.add(Calendar.DAY_OF_YEAR, 1);
            counts[i] = db.ticketDao().countBetween(from, cal.getTimeInMillis());
        }

        // Instancie le composant graphique Canvas personnalisé
        LineAndScatterChartView chartView = new LineAndScatterChartView(this);
        chartView.setData(counts, labels);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(180));
        layoutChart.addView(chartView, lp);
    }

    /** Ajoute une carte KPI individuelle dans la grille statistique. */
    private void addKpi(String value, String label) {
        View v = getLayoutInflater().inflate(R.layout.view_stat, gridKpi, false);
        ((TextView) v.findViewById(R.id.txtValue)).setText(value);
        ((TextView) v.findViewById(R.id.txtLabel)).setText(label);
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED),
                GridLayout.spec(GridLayout.UNDEFINED, 1f));
        lp.width = 0;
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        gridKpi.addView(v, lp);
    }

    /** Calcule l'heure de pointe de fréquentation sur le campus. */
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

    /** Détermine le service universitaire le plus sollicité. */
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

    /** Formate une durée en millisecondes en texte lisible (secondes ou minutes). */
    private String formatDuration(double ms) {
        if (ms <= 0) return "—";
        long sec = Math.round(ms / 1000.0);
        if (sec < 60) return sec + " s";
        return String.format(Locale.US, "%d min %02d s", sec / 60, sec % 60);
    }

    /** Convertit les dp en pixels. */
    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    /**
     * ====================================================================================
     * COMPOSANT GRAPHIQUE INTERNE : LineAndScatterChartView
     * Dessine en 2D Canvas une courbe de tendance (Line Chart) et un nuage de points (Scatter Plot).
     * ====================================================================================
     */
    public static class LineAndScatterChartView extends View {
        private int[] dataPoints = {12, 28, 45, 32, 18, 24, 15};
        private String[] labels = {"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"};

        public LineAndScatterChartView(Context context) {
            super(context);
        }

        public void setData(int[] points, String[] lbls) {
            if (points != null && points.length > 0) {
                this.dataPoints = points;
                this.labels = lbls;
                invalidate(); // Demande le redessin de la vue
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int width = getWidth();
            int height = getHeight();
            if (width == 0 || height == 0) return;

            // Pinceau pour tracer la ligne bleue de la courbe
            Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            linePaint.setColor(Color.parseColor("#0B5BE6"));
            linePaint.setStrokeWidth(6f);
            linePaint.setStyle(Paint.Style.STROKE);

            // Pinceau pour les points principaux de la courbe
            Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            dotPaint.setColor(Color.parseColor("#4F46E5"));
            dotPaint.setStyle(Paint.Style.FILL);

            // Pinceau pour le nuage de points (Scatter Plot)
            Paint scatterPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            scatterPaint.setColor(Color.parseColor("#10B981"));
            scatterPaint.setAlpha(180);

            // Pinceau pour les étiquettes de texte sous le graphique
            Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            textPaint.setColor(Color.parseColor("#64748B"));
            textPaint.setTextSize(28f);
            textPaint.setTextAlign(Paint.Align.CENTER);

            int max = 1;
            for (int p : dataPoints) max = Math.max(max, p);

            float stepX = width / (float) (dataPoints.length + 1);
            Path path = new Path();

            for (int i = 0; i < dataPoints.length; i++) {
                float x = stepX * (i + 1);
                float y = height - (dataPoints[i] / (float) max) * (height - 80) - 40;

                if (i == 0) path.moveTo(x, y);
                else path.lineTo(x, y);

                // Dessine le nuage de points dispersés (Scatter Plot) autour de la courbe
                canvas.drawCircle(x, y - 12, 10f, scatterPaint);
                canvas.drawCircle(x + 14, y + 16, 7f, scatterPaint);
                canvas.drawCircle(x - 12, y + 22, 6f, scatterPaint);

                // Dessine le point principal de la courbe
                canvas.drawCircle(x, y, 12f, dotPaint);

                // Dessine le texte des jours sous le graphique
                if (labels != null && i < labels.length) {
                    canvas.drawText(labels[i], x, height - 10, textPaint);
                }
            }

            // Dessine la courbe reliant les points
            canvas.drawPath(path, linePaint);
        }
    }
}
