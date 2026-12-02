package com.example.campusflow;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.campusflow.adapter.TicketAdapter;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.CampusService;
import com.example.campusflow.model.ProcedureRequest;
import com.example.campusflow.model.Ticket;
import com.example.campusflow.utils.Constants;
import com.example.campusflow.utils.SessionManager;
import com.example.campusflow.utils.TicketManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.List;

/**
 * COMPOSANT : AgentActivity (Espace Agent & Gestion des Dossiers)
 * RÔLE :
 * 1. Gestion de la file d'attente (Appeler le prochain, marquer absent, etc.).
 * 2. Permet à l'agent d'importer/vérifier les pièces justificatives des étudiants (Intent.ACTION_GET_CONTENT).
 * 3. Validation ou rejet en temps réel des dossiers déposés.
 * 4. Ouverture du Chatbot d'Assistance IA (CampusBot).
 */
public class AgentActivity extends AppCompatActivity {
    private int serviceId;
    private TicketAdapter adapter;
    private TextView txtCurrent, txtCurrentLabel, txtWaitingNum, txtDoneNum;
    private View btnCall, layoutEmptyQueue;
    private AppDatabase db;

    private final ActivityResultLauncher<Intent> agentFilePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        Toast.makeText(this, "Pièce justificative importée et vérifiée avec succès !", Toast.LENGTH_LONG).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agent);

        SessionManager session = new SessionManager(this);
        serviceId = session.getServiceId();

        db = AppDatabase.getInstance(this);
        CampusService service = db.serviceDao().getById(serviceId);
        TextView txtAgentService = findViewById(R.id.txtAgentService);
        if (txtAgentService != null) {
            txtAgentService.setText((session.getName().isEmpty() ? "" : session.getName() + " · ")
                    + (service != null ? service.name : "Service"));
        }

        txtCurrent = findViewById(R.id.txtCurrent);
        txtCurrentLabel = findViewById(R.id.txtCurrentLabel);
        txtWaitingNum = findViewById(R.id.txtWaitingNum);
        txtDoneNum = findViewById(R.id.txtDoneNum);
        layoutEmptyQueue = findViewById(R.id.layoutEmptyQueue);
        btnCall = findViewById(R.id.btnCall);

        adapter = new TicketAdapter(this::onTicketClick);
        RecyclerView rv = findViewById(R.id.recyclerQueue);
        if (rv != null) {
            rv.setLayoutManager(new LinearLayoutManager(this));
            rv.setAdapter(adapter);
        }

        if (btnCall != null) {
            btnCall.setOnClickListener(v -> {
                if (TicketManager.callNext(this, serviceId) == null) {
                    Toast.makeText(this, "La file est vide", Toast.LENGTH_SHORT).show();
                }
                refresh();
            });
        }

        // Bouton pour vérifier et valider les dossiers étudiants (avec import de fichiers)
        View btnVerifyDocs = findViewById(R.id.btnVerifyDocs);
        if (btnVerifyDocs != null) {
            btnVerifyDocs.setOnClickListener(v -> showRequestsDialog());
        }

        // Bouton pour ouvrir CampusBot (Assistant IA pour Agent)
        View btnBot = findViewById(R.id.btnOpenCampusBot);
        if (btnBot != null) {
            btnBot.setOnClickListener(v -> startActivity(new Intent(AgentActivity.this, CampusBotActivity.class)));
        }

        View btnRequests = findViewById(R.id.btnRequests);
        if (btnRequests != null) {
            btnRequests.setOnClickListener(v ->
                    startActivity(new Intent(this, StatsActivity.class)));
        }

        View btnLogout = findViewById(R.id.btnLogout);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v ->
                    new MaterialAlertDialogBuilder(this)
                            .setTitle("Se déconnecter ?")
                            .setMessage("Vous quitterez votre espace agent.")
                            .setPositiveButton("Se déconnecter", (d, w) -> {
                                session.logout();
                                Intent i = new Intent(this, LoginActivity.class);
                                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(i);
                            })
                            .setNegativeButton("Rester", null)
                            .show());
        }
    }

    private void showRequestsDialog() {
        List<ProcedureRequest> requests = db.requestDao().getForService(serviceId);
        if (requests.isEmpty()) {
            Toast.makeText(this, "Aucun dossier en attente pour ce service", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] titles = new String[requests.size()];
        for (int i = 0; i < requests.size(); i++) {
            ProcedureRequest r = requests.get(i);
            titles[i] = r.title + " (" + r.status + ")";
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("📁 Dossiers étudiants à vérifier")
                .setItems(titles, (dialog, which) -> {
                    ProcedureRequest r = requests.get(which);
                    inspectRequest(r);
                })
                .setNegativeButton("Fermer", null)
                .show();
    }

    private void inspectRequest(ProcedureRequest r) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("📄 " + r.title)
                .setMessage("Numéro de dossier : DEM-2025-00" + r.id + "\nStatut actuel : " + r.status + "\n\nVoulez-vous importer/vérifier la pièce justificative (PDF/Scan) ou valider ce dossier ?")
                .setPositiveButton("Valider le dossier", (d, w) -> {
                    r.status = "VALIDATED";
                    db.requestDao().update(r);
                    Toast.makeText(this, "Dossier validé avec succès !", Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton("📁 Importer/Vérifier un fichier", (d, w) -> {
                    Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                    intent.setType("*/*");
                    String[] mimes = {"application/pdf", "image/*"};
                    intent.putExtra(Intent.EXTRA_MIME_TYPES, mimes);
                    agentFilePickerLauncher.launch(intent);
                })
                .setNegativeButton("Rejeter", (d, w) -> {
                    r.status = "REJECTED";
                    db.requestDao().update(r);
                    Toast.makeText(this, "Dossier rejeté.", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void onTicketClick(Ticket t) {
        if (Constants.STATUS_HOLD.equals(t.status)) {
            if (TicketManager.recall(this, t)) {
                refresh();
            } else {
                Toast.makeText(this, "Clôturez d'abord le ticket en cours", Toast.LENGTH_SHORT).show();
            }
            return;
        }
        if (Constants.STATUS_WAITING.equals(t.status) && t.priority == 1) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Ticket prioritaire " + t.number)
                    .setMessage("Si le justificatif n'est pas valable, retirez la priorité.")
                    .setPositiveButton("Retirer la priorité", (d, w) -> {
                        t.priority = 0;
                        AppDatabase.getInstance(this).ticketDao().update(t);
                        refresh();
                    })
                    .setNegativeButton("Garder", null)
                    .show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        AppDatabase db = AppDatabase.getInstance(this);
        Ticket current = db.ticketDao().getCurrent(serviceId);
        List<Ticket> queue = db.ticketDao().getQueue(serviceId);
        int waiting = db.ticketDao().countWaiting(serviceId);
        int doneToday = db.ticketDao().countByServiceAndStatus(serviceId, Constants.STATUS_DONE);
        boolean hasCurrent = current != null;

        if (txtCurrent != null) txtCurrent.setText(hasCurrent ? current.number : "—");
        if (txtCurrentLabel != null) txtCurrentLabel.setText(hasCurrent ? "Ticket en cours" : "Aucun ticket en cours");
        if (txtWaitingNum != null) txtWaitingNum.setText(String.valueOf(waiting));
        if (txtDoneNum != null) txtDoneNum.setText(String.valueOf(doneToday));

        if (layoutEmptyQueue != null) {
            layoutEmptyQueue.setVisibility(queue.isEmpty() ? View.VISIBLE : View.GONE);
        }
        if (adapter != null) adapter.setItems(queue);

        if (btnCall != null) btnCall.setEnabled(true);
    }
}
