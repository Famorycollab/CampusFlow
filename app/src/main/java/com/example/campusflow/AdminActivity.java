package com.example.campusflow;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Patterns;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.CampusService;
import com.example.campusflow.model.User;
import com.example.campusflow.utils.Constants;
import com.example.campusflow.utils.DateHelper;
import com.example.campusflow.utils.QrUtils;
import com.example.campusflow.utils.ReportExporter;
import com.example.campusflow.utils.SecurityUtils;
import com.example.campusflow.utils.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * PAGE ADMINISTRATEUR : AdminActivity (Supervision & Administration Globale ISGS)
 * ARCHITECTURE : Activity / Room Database Controller
 * RÔLE :
 * 1. Présentation des KPI analytiques (étudiants, tickets, rendez-vous, satisfaction).
 * 2. Visualisation graphique du volume de tickets par service (Histogramme horizontal).
 * 3. Gestion des guichets/services universitaires (ajout, modification, ouverture/fermeture).
 * 4. Navigation vers le Dashboard BI, les Statistiques Détaillées, CampusBot et les Exports.
 */
public class AdminActivity extends AppCompatActivity {

    private GridLayout gridStats;
    private LinearLayout layoutBars, layoutServices, layoutAgents;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        db = AppDatabase.getInstance(this);

        gridStats = findViewById(R.id.gridStats);
        layoutBars = findViewById(R.id.layoutBars);
        layoutServices = findViewById(R.id.layoutServices);
        layoutAgents = findViewById(R.id.layoutAgents);

        // Déconnexion
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            new SessionManager(this).logout();
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });

        // 1. Interface Statistiques & Rapport CSV
        View btnStats = findViewById(R.id.btnStats);
        if (btnStats != null) {
            btnStats.setOnClickListener(v -> {
                String[] options = {"📊 Voir les statistiques détaillées", "📄 Exporter & Partager le rapport mensuel (CSV)"};
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Rapports & Statistiques Admin")
                        .setItems(options, (d, which) -> {
                            if (which == 0) startActivity(new Intent(this, StatsActivity.class));
                            else ReportExporter.exportAndShareReport(this);
                        })
                        .show();
            });
        }

        // 2. Interface Dashboard BI & Simulation
        View btnBi = findViewById(R.id.btnBiDashboard);
        if (btnBi != null) {
            btnBi.setOnClickListener(v -> startActivity(new Intent(this, BiDashboardActivity.class)));
        }

        // 3. Bouton CampusBot Admin
        View btnBot = findViewById(R.id.btnOpenCampusBot);
        if (btnBot != null) {
            btnBot.setOnClickListener(v -> startActivity(new Intent(this, CampusBotActivity.class)));
        }

        // 4. Actions d'Ajout de Services et Agents
        findViewById(R.id.btnAddService).setOnClickListener(v -> showServiceDialog(null));
        findViewById(R.id.btnAddAgent).setOnClickListener(v -> showAgentDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        gridStats.removeAllViews();
        layoutBars.removeAllViews();
        layoutServices.removeAllViews();
        layoutAgents.removeAllViews();

        addStat(String.valueOf(db.userDao().countByRole(Constants.ROLE_STUDENT)), "Étudiants inscrits");
        addStat(String.valueOf(db.userDao().countByRole(Constants.ROLE_AGENT)), "Agents");
        addStat(String.valueOf(db.ticketDao().countAll()), "Tickets délivrés");
        addStat(String.valueOf(db.ticketDao().countByStatus(Constants.STATUS_DONE)), "Tickets traités");
        addStat(String.valueOf(db.ticketDao().countByStatus(Constants.STATUS_WAITING)), "En attente");
        addStat(String.valueOf(db.ticketDao().countByStatus(Constants.STATUS_CANCELLED)), "Tickets annulés");
        addStat(String.valueOf(db.appointmentDao().countConfirmed()), "Rendez-vous");
        addStat(db.ticketDao().countRated() == 0 ? "—"
                : String.format(Locale.FRANCE, "%.1f / 5", db.ticketDao().averageRating()), "Satisfaction");

        List<CampusService> services = db.serviceDao().getAll();
        int max = 1;
        for (CampusService s : services) {
            max = Math.max(max, db.ticketDao().countAllForService(s.id));
        }
        for (CampusService s : services) {
            addBar(s.name, db.ticketDao().countAllForService(s.id), max);
            addServiceRow(s);
        }

        for (User a : db.userDao().getAgents()) {
            CampusService s = db.serviceDao().getById(a.serviceId);
            TextView t = new TextView(this);
            t.setText(a.fullName + " · " + (s != null ? s.name : "sans service") + "\n" + a.email
                    + "\n(touchez pour réinitialiser le mot de passe)");
            t.setTextColor(ContextCompat.getColor(this, R.color.text_dark));
            t.setPadding(0, dp(6), 0, dp(6));
            t.setOnClickListener(v -> resetAgentPassword(a));
            layoutAgents.addView(t);
        }
    }

    private void resetAgentPassword(User a) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Réinitialiser le mot de passe ?")
                .setMessage("Un mot de passe temporaire sera généré pour " + a.fullName + ".")
                .setPositiveButton("Réinitialiser", (d, w) -> {
                    String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
                    java.security.SecureRandom r = new java.security.SecureRandom();
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < 8; i++) sb.append(chars.charAt(r.nextInt(chars.length())));
                    String temp = sb.toString();
                    a.passwordHash = SecurityUtils.hash(temp);
                    db.userDao().update(a);
                    new MaterialAlertDialogBuilder(this)
                            .setTitle("Mot de passe temporaire")
                            .setMessage(temp + "\n\nCommuniquez-le à l'agent, qui pourra ensuite le modifier dans son profil.")
                            .setPositiveButton("OK", null)
                            .show();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void addStat(String value, String label) {
        View v = getLayoutInflater().inflate(R.layout.view_stat, gridStats, false);
        ((TextView) v.findViewById(R.id.txtValue)).setText(value);
        ((TextView) v.findViewById(R.id.txtLabel)).setText(label);
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED),
                GridLayout.spec(GridLayout.UNDEFINED, 1f));
        lp.width = 0;
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        gridStats.addView(v, lp);
    }

    private void addBar(String name, int count, int max) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(6), 0, dp(6));

        TextView label = new TextView(this);
        label.setText(name);
        label.setWidth(dp(110));
        label.setTextColor(ContextCompat.getColor(this, R.color.text_dark));

        LinearLayout track = new LinearLayout(this);
        track.setOrientation(LinearLayout.HORIZONTAL);
        View bar = new View(this);
        bar.setBackgroundColor(ContextCompat.getColor(this, R.color.blue_primary));
        bar.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, count));
        View rest = new View(this);
        rest.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, max - count));
        track.addView(bar);
        track.addView(rest);

        TextView value = new TextView(this);
        value.setText(String.valueOf(count));
        value.setPadding(dp(8), 0, 0, 0);
        value.setTextColor(ContextCompat.getColor(this, R.color.text_muted));

        row.addView(label);
        row.addView(track, new LinearLayout.LayoutParams(0, dp(16), 1f));
        row.addView(value);
        layoutBars.addView(row);
    }

    private void addServiceRow(CampusService s) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        SwitchCompat sw = new SwitchCompat(this);
        sw.setText(s.name);
        sw.setTextColor(ContextCompat.getColor(this, R.color.text_dark));
        sw.setChecked(s.isOpen);
        sw.setPadding(0, dp(8), dp(12), dp(8));
        sw.setOnCheckedChangeListener((b, checked) -> {
            s.isOpen = checked;
            db.serviceDao().update(s);
        });

        row.addView(sw, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(action("QR Code", v -> showQr(s)));
        row.addView(action("Modifier", v -> showServiceDialog(s)));
        layoutServices.addView(row);
    }

    private TextView action(String text, View.OnClickListener listener) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTypeface(null, Typeface.BOLD);
        t.setTextColor(ContextCompat.getColor(this, R.color.blue_primary));
        t.setPadding(dp(10), dp(8), dp(6), dp(8));
        t.setOnClickListener(listener);
        return t;
    }

    private void showServiceDialog(CampusService existing) {
        View v = getLayoutInflater().inflate(R.layout.dialog_service, null);
        TextInputEditText name = v.findViewById(R.id.editSvcName);
        TextInputEditText location = v.findViewById(R.id.editSvcLocation);
        TextInputEditText minutes = v.findViewById(R.id.editSvcMinutes);
        TextInputEditText open = v.findViewById(R.id.editSvcOpen);
        TextInputEditText close = v.findViewById(R.id.editSvcClose);

        if (existing != null) {
            name.setText(existing.name);
            location.setText(existing.location);
            minutes.setText(String.valueOf(existing.minutesPerTicket));
            open.setText(existing.openTime);
            close.setText(existing.closeTime);
        } else {
            minutes.setText("5");
            open.setText("08:00");
            close.setText("16:30");
        }

        MaterialAlertDialogBuilder b = new MaterialAlertDialogBuilder(this)
                .setTitle(existing == null ? "Nouveau service" : "Modifier le service")
                .setView(v)
                .setPositiveButton("Enregistrer", null)
                .setNegativeButton("Annuler", null);
        if (existing != null) b.setNeutralButton("Supprimer", null);

        AlertDialog d = b.create();
        d.show();

        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x -> {
            String n = name.getText().toString().trim();
            String loc = location.getText().toString().trim();
            String o = open.getText().toString().trim();
            String cl = close.getText().toString().trim();
            int min;
            try {
                min = Integer.parseInt(minutes.getText().toString().trim());
            } catch (NumberFormatException e) {
                min = 0;
            }
            if (n.length() < 3) { name.setError("Nom trop court"); return; }
            if (min < 1 || min > 60) { minutes.setError("Entre 1 et 60"); return; }
            if (!DateHelper.isValidTime(o)) { open.setError("Format HH:mm"); return; }
            if (!DateHelper.isValidTime(cl)) { close.setError("Format HH:mm"); return; }
            if (o.compareTo(cl) >= 0) { close.setError("Après l'ouverture"); return; }

            if (existing == null) {
                CampusService ns = new CampusService(n, loc, true, min, nextPrefix(n));
                ns.openTime = o;
                ns.closeTime = cl;
                db.serviceDao().insert(ns);
            } else {
                existing.name = n;
                existing.location = loc;
                existing.minutesPerTicket = min;
                existing.openTime = o;
                existing.closeTime = cl;
                db.serviceDao().update(existing);
            }
            d.dismiss();
            load();
        });

        if (existing != null) {
            d.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(x -> {
                if (db.ticketDao().countAllForService(existing.id) > 0) {
                    Toast.makeText(this, "Ce service a un historique : fermez-le plutôt",
                            Toast.LENGTH_LONG).show();
                    return;
                }
                db.serviceDao().delete(existing);
                d.dismiss();
                load();
            });
        }
    }

    private String nextPrefix(String name) {
        Set<String> used = new HashSet<>();
        for (CampusService s : db.serviceDao().getAll()) used.add(s.prefix);
        String first = name.substring(0, 1).toUpperCase(Locale.ROOT);
        if (first.matches("[A-Z]") && !used.contains(first)) return first;
        for (char c = 'A'; c <= 'Z'; c++) {
            if (!used.contains(String.valueOf(c))) return String.valueOf(c);
        }
        return "Z";
    }

    private void showAgentDialog() {
        List<CampusService> services = db.serviceDao().getAll();
        if (services.isEmpty()) {
            Toast.makeText(this, "Créez d'abord un service", Toast.LENGTH_SHORT).show();
            return;
        }

        View v = getLayoutInflater().inflate(R.layout.dialog_agent, null);
        TextInputEditText name = v.findViewById(R.id.editAgentName);
        TextInputEditText email = v.findViewById(R.id.editAgentEmail);
        TextInputEditText pass = v.findViewById(R.id.editAgentPass);
        Spinner spin = v.findViewById(R.id.spinAgentService);

        List<String> names = new ArrayList<>();
        for (CampusService s : services) names.add(s.name);
        spin.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names));

        AlertDialog d = new MaterialAlertDialogBuilder(this)
                .setTitle("Nouvel agent")
                .setView(v)
                .setPositiveButton("Créer", null)
                .setNegativeButton("Annuler", null)
                .create();
        d.show();

        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x -> {
            String n = name.getText().toString().trim();
            String e = email.getText().toString().trim().toLowerCase();
            String p = pass.getText().toString();

            if (n.length() < 3) { name.setError("Nom trop court"); return; }
            if (!Patterns.EMAIL_ADDRESS.matcher(e).matches()) { email.setError("Email invalide"); return; }
            if (p.length() < 6) { pass.setError("6 caractères minimum"); return; }
            if (db.userDao().findByEmail(e) != null) { email.setError("Email déjà utilisé"); return; }

            CampusService s = services.get(spin.getSelectedItemPosition());
            db.userDao().insert(new User(n, e, SecurityUtils.hash(p), Constants.ROLE_AGENT, s.id));
            Toast.makeText(this, "Agent créé : " + n, Toast.LENGTH_SHORT).show();
            d.dismiss();
            load();
        });
    }

    private void showQr(CampusService s) {
        try {
            Bitmap bmp = new BarcodeEncoder().encodeBitmap(QrUtils.build(s.id), BarcodeFormat.QR_CODE, 700, 700);
            ImageView iv = new ImageView(this);
            iv.setImageBitmap(bmp);
            iv.setPadding(dp(24), dp(24), dp(24), dp(24));
            new MaterialAlertDialogBuilder(this)
                    .setTitle("QR Code : " + s.name)
                    .setView(iv)
                    .setPositiveButton("Fermer", null)
                    .show();
        } catch (Exception e) {
            Toast.makeText(this, "Impossible de générer le QR Code", Toast.LENGTH_SHORT).show();
        }
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}
