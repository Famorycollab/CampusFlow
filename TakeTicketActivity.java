package com.example.campusflow;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.CampusService;
import com.example.campusflow.model.Ticket;
import com.example.campusflow.utils.CelebrationDialog;
import com.example.campusflow.utils.Constants;
import com.example.campusflow.utils.DateHelper;
import com.example.campusflow.utils.QrUtils;
import com.example.campusflow.utils.SessionManager;
import com.example.campusflow.utils.TicketManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

/**
 * Activité permettant à un étudiant de prendre un ticket virtuel pour un service universitaire.
 * Gère le choix du motif de visite, la sélection de priorité (PMR/Femme enceinte),
 * le scan de QR Code de guichet, et le calcul dynamique du temps d'attente estimé.
 */
public class TakeTicketActivity extends AppCompatActivity {

    public static final String EXTRA_SERVICE_ID = "service_id";
    private CampusService service;
    private Spinner spinMotif;

    private static final String[] MOTIFS = {
            "Retrait d'attestation d'inscription (3 min)",
            "Retrait de relevé de notes (4 min)",
            "Dossier de bourses / logement (8 min)",
            "Légalisation de documents (3 min)",
            "Autre demande administrative (5 min)"
    };

    private final ActivityResultLauncher<ScanOptions> scanLauncher =
            registerForActivityResult(new ScanContract(), result -> {
                if (result.getContents() == null) return;
                int id = QrUtils.parseServiceId(result.getContents());
                if (id <= 0 || !bind(id)) {
                    Toast.makeText(this, "QR Code non reconnu", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_take_ticket);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        spinMotif = findViewById(R.id.spinMotif);
        spinMotif.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, MOTIFS));

        int serviceId = getIntent().getIntExtra(EXTRA_SERVICE_ID, 0);
        if (!bind(serviceId)) {
            finish();
            return;
        }

        findViewById(R.id.btnTake).setOnClickListener(v -> takeTicket());

        findViewById(R.id.btnQr).setOnClickListener(v -> {
            ScanOptions o = new ScanOptions();
            o.setDesiredBarcodeFormats(ScanOptions.QR_CODE);
            o.setPrompt("Scannez le QR Code affiché sur le guichet");
            o.setBeepEnabled(false);
            o.setOrientationLocked(false);
            scanLauncher.launch(o);
        });
    }

    private boolean bind(int serviceId) {
        AppDatabase db = AppDatabase.getInstance(this);
        CampusService s = db.serviceDao().getById(serviceId);
        if (s == null) return false;
        service = s;

        ((TextView) findViewById(R.id.txtTitle)).setText("Service : " + s.name);
        
        int waiting = db.ticketDao().countWaiting(s.id);
        ((TextView) findViewById(R.id.txtWaiting))
                .setText(waiting + (waiting > 1 ? " personnes" : " personne"));
        
        ((TextView) findViewById(R.id.txtWait))
                .setText(((waiting + 1) * s.minutesPerTicket) + " min");
        return true;
    }

    private void takeTicket() {
        AppDatabase db = AppDatabase.getInstance(this);
        
        if (!service.isOpen) {
            Toast.makeText(this, "Ce service est actuellement fermé", Toast.LENGTH_SHORT).show();
            return;
        }
        
        if (Constants.ENFORCE_HOURS && !DateHelper.isWithinHours(service.openTime, service.closeTime)) {
            Toast.makeText(this, "Hors horaires : " + service.openTime + " - " + service.closeTime,
                    Toast.LENGTH_LONG).show();
            return;
        }
        
        SessionManager session = new SessionManager(this);
        if (db.ticketDao().getActiveTicket(session.getUserId()) != null) {
            Toast.makeText(this, "Vous avez déjà un ticket en cours d'attente", Toast.LENGTH_LONG).show();
            return;
        }

        String motif = MOTIFS[spinMotif.getSelectedItemPosition()];
        int estMin = 5;
        if (motif.contains("3 min")) estMin = 3;
        else if (motif.contains("4 min")) estMin = 4;
        else if (motif.contains("8 min")) estMin = 8;

        CheckBox cb = findViewById(R.id.checkPriority);
        boolean priority = cb != null && cb.isChecked();

        if (priority) {
            final int duration = estMin;
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Ticket prioritaire")
                    .setMessage("Un justificatif pourra être demandé au guichet par l'agent. Confirmer ?")
                    .setPositiveButton("Confirmer", (d, w) -> createTicket(true, motif, duration))
                    .setNegativeButton("Annuler", null)
                    .show();
        } else {
            createTicket(false, motif, estMin);
        }
    }

    private void createTicket(boolean priority, String motif, int duration) {
        SessionManager session = new SessionManager(this);
        Ticket t = TicketManager.take(this, session.getUserId(), service, priority, motif, duration);
        CelebrationDialog.show(this, "🎉", "Ticket Généré !", "Votre ticket " + t.number + " a été émis avec succès.");
        Toast.makeText(this, "Ticket " + t.number + " créé (" + motif + ")", Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();
    }
}
