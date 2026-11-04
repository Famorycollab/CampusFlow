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
    // Clé Intent pour transmettre l'ID du service choisi depuis l'écran précédent
    public static final String EXTRA_SERVICE_ID = "service_id";
    
    // Service universitaire sélectionné (Scolarité, Bourses, etc.)
    private CampusService service;
    
    // Composant Spinner pour le choix du motif de visite administrative
    private Spinner spinMotif;

    // Liste des motifs prédéfinis avec leurs durées moyennes estimées
    private static final String[] MOTIFS = {
            "Retrait d'attestation d'inscription (3 min)",
            "Retrait de relevé de notes (4 min)",
            "Dossier de bourses / logement (8 min)",
            "Légalisation de documents (3 min)",
            "Autre demande administrative (5 min)"
    };

    // Launcher pour la caméra ZXing pour le scan de QR Code de guichet
    private final ActivityResultLauncher<ScanOptions> scanLauncher =
            registerForActivityResult(new ScanContract(), result -> {
                // Vérifie si le scan a retourné un contenu QR Code valide
                if (result.getContents() == null) return;
                // Analyse la chaîne QR Code pour extraire l'ID du service
                int id = QrUtils.parseServiceId(result.getContents());
                // Charge les informations du service ou affiche un message d'erreur
                if (id <= 0 || !bind(id)) {
                    Toast.makeText(this, "QR Code non reconnu", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_take_ticket);

        // Bouton retour en haut à gauche
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Initialisation et alimentation du Spinner des motifs de visite
        spinMotif = findViewById(R.id.spinMotif);
        spinMotif.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, MOTIFS));

        // Récupération de l'ID de service transmis par Intent
        int serviceId = getIntent().getIntExtra(EXTRA_SERVICE_ID, 0);
        if (!bind(serviceId)) {
            finish();
            return;
        }

        // Clic sur le bouton principal de validation "Prendre un ticket"
        findViewById(R.id.btnTake).setOnClickListener(v -> takeTicket());

        // Clic sur le bouton de scan QR Code de guichet
        findViewById(R.id.btnQr).setOnClickListener(v -> {
            ScanOptions o = new ScanOptions();
            o.setDesiredBarcodeFormats(ScanOptions.QR_CODE);
            o.setPrompt("Scannez le QR Code affiché sur le guichet");
            o.setBeepEnabled(false);
            o.setOrientationLocked(false);
            scanLauncher.launch(o);
        });
    }

    /**
     * Lit le service depuis la base Room et met à jour les vues (titre, attente, file).
     * @param serviceId ID unique du service
     * @return Vrai si le service existe en base, Faux sinon
     */
    private boolean bind(int serviceId) {
        AppDatabase db = AppDatabase.getInstance(this);
        CampusService s = db.serviceDao().getById(serviceId);
        if (s == null) return false;
        service = s;

        // Met à jour le nom du service dans l'en-tête
        ((TextView) findViewById(R.id.txtTitle)).setText("Service : " + s.name);
        
        // Compte le nombre d'étudiants actuellement en attente pour ce service
        int waiting = db.ticketDao().countWaiting(s.id);
        ((TextView) findViewById(R.id.txtWaiting))
                .setText(waiting + (waiting > 1 ? " personnes" : " personne"));
        
        // Calcule le temps d'attente estimé : (nombre de personnes + 1) * minutes par ticket
        ((TextView) findViewById(R.id.txtWait))
                .setText(((waiting + 1) * s.minutesPerTicket) + " min");
        return true;
    }

    /**
     * Vérifie l'éligibilité (horaires, guichet ouvert, absence de ticket actif)
     * et initie la procédure de création du ticket.
     */
    private void takeTicket() {
        AppDatabase db = AppDatabase.getInstance(this);
        
        // 1. Vérifie si le service est actuellement ouvert par l'administration
        if (!service.isOpen) {
            Toast.makeText(this, "Ce service est actuellement fermé", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // 2. Vérifie le respect des plages horaires officielles (ex. 08:00 - 16:30)
        if (Constants.ENFORCE_HOURS && !DateHelper.isWithinHours(service.openTime, service.closeTime)) {
            Toast.makeText(this, "Hors horaires : " + service.openTime + " - " + service.closeTime,
                    Toast.LENGTH_LONG).show();
            return;
        }
        
        // 3. Vérifie si l'étudiant connecté possède déjà un ticket actif
        SessionManager session = new SessionManager(this);
        if (db.ticketDao().getActiveTicket(session.getUserId()) != null) {
            Toast.makeText(this, "Vous avez déjà un ticket en cours d'attente", Toast.LENGTH_LONG).show();
            return;
        }

        // Récupère le motif sélectionné et sa durée estimée
        String motif = MOTIFS[spinMotif.getSelectedItemPosition()];
        int estMin = 5;
        if (motif.contains("3 min")) estMin = 3;
        else if (motif.contains("4 min")) estMin = 4;
        else if (motif.contains("8 min")) estMin = 8;

        // Récupère l'état de la case à cocher Prioritaire
        CheckBox cb = findViewById(R.id.checkPriority);
        boolean priority = cb != null && cb.isChecked();

        // Si l'étudiant demande la priorité, afficher un rappel justificatif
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

    /**
     * Crée physiquement le ticket via TicketManager, affiche une confirmation et ferme l'écran.
     */
    private void createTicket(boolean priority, String motif, int duration) {
        SessionManager session = new SessionManager(this);
        Ticket t = TicketManager.take(this, session.getUserId(), service, priority, motif, duration);
        Toast.makeText(this, "Ticket " + t.number + " créé (" + motif + ")", Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();
    }
}
