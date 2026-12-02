package com.example.campusflow;

// Importation des classes Android et bibliothèques graphiques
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
 * ====================================================================================
 * CLASSE : TakeTicketActivity (Activité de Prise de Ticket Virtuel)
 * VOCABULAIRE TECHNIQUE EXPLIQUÉ POUR LE PROFESSEUR :
 * - ActivityResultLauncher : Lanceur d'activité moderne pour recevoir le résultat d'un scan QR Code (ZXing).
 * - Spinner : Composant graphique de liste déroulante (Menu déroulant des motifs de visite).
 * - MaterialAlertDialogBuilder : Boîte de dialogue pop-up Material Design pour confirmer la priorité PMR.
 * ====================================================================================
 */
public class TakeTicketActivity extends AppCompatActivity {

    // Clé statique pour transmettre l'ID du service choisi depuis l'écran précédent via un Intent
    public static final String EXTRA_SERVICE_ID = "service_id";
    
    // Instance du service universitaire sélectionné
    private CampusService service;
    
    // Élément visuel de sélection du motif de visite
    private Spinner spinMotif;

    // Tableau statique des motifs administratifs disponibles avec leurs durées estimées
    private static final String[] MOTIFS = {
            "Retrait d'attestation d'inscription (3 min)",
            "Retrait de relevé de notes (4 min)",
            "Dossier de bourses / logement (8 min)",
            "Légalisation de documents (3 min)",
            "Autre demande administrative (5 min)"
    };

    // Lanceur d'activité pour la bibliothèque de scan de QR Code (ZXing)
    private final ActivityResultLauncher<ScanOptions> scanLauncher =
            registerForActivityResult(new ScanContract(), result -> {
                // Instruction 1 : Vérifie si le scan a retourné un contenu valide
                if (result.getContents() == null) return;
                
                // Instruction 2 : Analyse la chaîne du QR Code pour extraire l'ID du service
                int id = QrUtils.parseServiceId(result.getContents());
                
                // Instruction 3 : Charge le service correspondant ou affiche une erreur si le QR Code est invalide
                if (id <= 0 || !bind(id)) {
                    Toast.makeText(this, "QR Code non reconnu", Toast.LENGTH_SHORT).show();
                }
            });

    /**
     * CYCLE DE VIE : onCreate
     * Initialise l'interface de prise de ticket, alimente la liste déroulante des motifs et gère les clics.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_take_ticket); // Associe ce code au fichier XML 'activity_take_ticket.xml'

        // Instruction 1 : Bouton retour en haut à gauche pour quitter l'écran
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Instruction 2 : Initialisation du Spinner (liste déroulante) des motifs administratifs
        spinMotif = findViewById(R.id.spinMotif);
        spinMotif.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, MOTIFS));

        // Instruction 3 : Récupère l'ID du service transmis par l'Intent de l'écran précédent
        int serviceId = getIntent().getIntExtra(EXTRA_SERVICE_ID, 0);
        
        // Instruction 4 : Charge les informations du service en base Room ; ferme l'écran si le service est introuvable
        if (!bind(serviceId)) {
            finish();
            return;
        }

        // Instruction 5 : Clic sur le bouton principal "Prendre un ticket"
        findViewById(R.id.btnTake).setOnClickListener(v -> takeTicket());

        // Instruction 6 : Clic sur le bouton de scan QR Code de guichet
        findViewById(R.id.btnQr).setOnClickListener(v -> {
            ScanOptions o = new ScanOptions();
            o.setDesiredBarcodeFormats(ScanOptions.QR_CODE); // Format ciblé : QR Code
            o.setPrompt("Scannez le QR Code affiché sur le guichet");
            o.setBeepEnabled(false);
            o.setOrientationLocked(false);
            scanLauncher.launch(o); // Lance l'activité de la caméra
        });
    }

    /**
     * Charge le service depuis la base de données Room et met à jour les informations textuelles.
     * @param serviceId ID unique du service universitaire
     * @return Vrai si le service existe, Faux sinon
     */
    private boolean bind(int serviceId) {
        AppDatabase db = AppDatabase.getInstance(this); // Ouvre la base Room
        CampusService s = db.serviceDao().getById(serviceId); // Recherche le service par son ID
        if (s == null) return false;
        service = s; // Sauvegarde l'instance du service

        // Affiche le nom du service dans l'en-tête de la page
        ((TextView) findViewById(R.id.txtTitle)).setText("Service : " + s.name);
        
        // Compte le nombre d'étudiants en attente pour ce guichet
        int waiting = db.ticketDao().countWaiting(s.id);
        ((TextView) findViewById(R.id.txtWaiting))
                .setText(waiting + (waiting > 1 ? " personnes" : " personne"));
        
        // Calcule le temps d'attente estimé
        ((TextView) findViewById(R.id.txtWait))
                .setText(((waiting + 1) * s.minutesPerTicket) + " min");
        return true;
    }

    /**
     * Vérifie les conditions (service ouvert, horaires, absence d'autre ticket actif pour ce service) et initie la prise de ticket.
     */
    private void takeTicket() {
        AppDatabase db = AppDatabase.getInstance(this);
        
        // Instruction 1 : Vérifie si le service est ouvert par l'administration
        if (!service.isOpen) {
            Toast.makeText(this, "Ce service est actuellement fermé", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Instruction 2 : Vérifie le respect des horaires officiels (si activé)
        if (Constants.ENFORCE_HOURS && !DateHelper.isWithinHours(service.openTime, service.closeTime)) {
            Toast.makeText(this, "Hors horaires : " + service.openTime + " - " + service.closeTime,
                    Toast.LENGTH_LONG).show();
            return;
        }
        
        // Instruction 3 : Vérifie si l'étudiant possède déjà un ticket actif pour CE service spécifique
        SessionManager session = new SessionManager(this);
        if (db.ticketDao().getActiveTicketForService(session.getUserId(), service.id) != null) {
            Toast.makeText(this, "Vous avez déjà un ticket actif pour le service " + service.name, Toast.LENGTH_LONG).show();
            return;
        }

        // Instruction 4 : Récupère le motif sélectionné dans le Spinner et sa durée estimée
        String motif = MOTIFS[spinMotif.getSelectedItemPosition()];
        int estMin = 5;
        if (motif.contains("3 min")) estMin = 3;
        else if (motif.contains("4 min")) estMin = 4;
        else if (motif.contains("8 min")) estMin = 8;

        // Instruction 5 : Vérifie si la case "Prioritaire" (PMR / Urgence) est cochée
        CheckBox cb = findViewById(R.id.checkPriority);
        boolean priority = cb != null && cb.isChecked();

        // Instruction 6 : Si prioritaire, demande une confirmation par boîte de dialogue pop-up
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
     * Crée physiquement le ticket via le service métier TicketManager et déclenche l'animation de confettis.
     */
    private void createTicket(boolean priority, String motif, int duration) {
        SessionManager session = new SessionManager(this);
        
        // Crée et persiste le ticket en base Room via TicketManager
        Ticket t = TicketManager.take(this, session.getUserId(), service, priority, motif, duration);
        
        // Affiche l'animation festive de confettis (CelebrationDialog)
        CelebrationDialog.show(this, "🎉", "Ticket Généré !", "Votre ticket " + t.number + " a été émis avec succès.");
        
        // Affiche un message Toast de confirmation
        Toast.makeText(this, "Ticket " + t.number + " créé (" + motif + ")", Toast.LENGTH_SHORT).show();
        
        // Renvoie le résultat OK à l'appelant et ferme l'activité
        setResult(RESULT_OK);
        finish();
    }
}
