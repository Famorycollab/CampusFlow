package com.example.campusflow;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.CampusService;
import com.example.campusflow.model.ProcedureRequest;
import com.example.campusflow.utils.CelebrationDialog;
import com.example.campusflow.utils.Procedures;
import com.example.campusflow.utils.Procedures.Procedure;
import com.example.campusflow.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import java.util.List;
import java.util.Locale;

/**
 * COMPOSANT : DocumentAssistantActivity (Mes demandes - Meta Product Design System)
 * RÔLE :
 * 1. Interface Meta-style (Threads / Instagram / Facebook Design Language) pour le suivi de demandes.
 * 2. Onglets Segment Pills souples, cartes épurées avec bordures #E5E7EB, et badges pastels.
 * 3. Importation réelle de fichiers justificatifs (Intent.ACTION_GET_CONTENT) et soumission Room.
 * 4. Déclenchement de l'animation festive CelebrationDialog lors de la soumission.
 */
public class DocumentAssistantActivity extends AppCompatActivity {

    private LinearLayout containerRequests;
    private TextView tabPending, tabDone;
    private AppDatabase db;
    private SessionManager session;
    private int currentTab = 0; // 0: En cours, 1: Terminées, 2: Nouvelle Demande
    private TextView attachedFileLabel;

    private final ActivityResultLauncher<Intent> filePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null && attachedFileLabel != null) {
                        String name = uri.getLastPathSegment();
                        attachedFileLabel.setText("📎 Fichier joint : " + (name != null ? name : "document.pdf"));
                        Toast.makeText(this, "Fichier importé avec succès !", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_document_assistant);

        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        containerRequests = findViewById(R.id.containerRequests);
        tabPending = findViewById(R.id.tabPending);
        tabDone = findViewById(R.id.tabDone);

        // Amorçage des demandes de démo si la liste est vide
        if (db.requestDao().getForUser(session.getUserId()).isEmpty()) {
            db.requestDao().insert(new ProcedureRequest(session.getUserId(), "attestation", "Attestation de scolarité", 1, "IN_PROGRESS", System.currentTimeMillis() - 86400000L * 2));
            db.requestDao().insert(new ProcedureRequest(session.getUserId(), "inscription", "Inscription universitaire", 1, "VALIDATED", System.currentTimeMillis() - 86400000L * 6));
            db.requestDao().insert(new ProcedureRequest(session.getUserId(), "paiement", "Paiement des frais", 2, "REJECTED", System.currentTimeMillis() - 86400000L * 11));
            db.requestDao().insert(new ProcedureRequest(session.getUserId(), "carte", "Carte étudiant", 1, "IN_PROGRESS", System.currentTimeMillis() - 86400000L * 14));
        }

        tabPending.setOnClickListener(v -> {
            currentTab = 0;
            updateTabs();
            loadRequests();
        });

        tabDone.setOnClickListener(v -> {
            currentTab = 1;
            updateTabs();
            loadRequests();
        });

        updateTabs();
        loadRequests();
    }

    private void updateTabs() {
        int metaBlue = Color.parseColor("#0064E0");
        int white = Color.WHITE;
        int muted = Color.parseColor("#6B7280");
        int transparent = Color.TRANSPARENT;

        if (currentTab == 0) {
            tabPending.setBackgroundColor(metaBlue);
            tabPending.setTextColor(white);
            tabDone.setBackgroundColor(transparent);
            tabDone.setTextColor(muted);
        } else {
            tabDone.setBackgroundColor(metaBlue);
            tabDone.setTextColor(white);
            tabPending.setBackgroundColor(transparent);
            tabPending.setTextColor(muted);
        }
    }

    private void loadRequests() {
        containerRequests.removeAllViews();

        if (currentTab == 2) {
            renderNewRequestForm();
            return;
        }

        List<ProcedureRequest> requests = db.requestDao().getForUser(session.getUserId());

        MaterialButton btnNew = new MaterialButton(this);
        btnNew.setText("➕ Nouvelle demande");
        ViewCompat.setBackgroundTintList(btnNew, ColorStateList.valueOf(Color.parseColor("#0064E0")));
        btnNew.setTextColor(Color.WHITE);
        btnNew.setCornerRadius(dpToPx(24));
        btnNew.setOnClickListener(v -> {
            currentTab = 2;
            loadRequests();
        });
        containerRequests.addView(btnNew, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(48)));

        TextView spacer = new TextView(this);
        spacer.setHeight(dpToPx(14));
        containerRequests.addView(spacer);

        int count = 0;
        for (ProcedureRequest r : requests) {
            boolean isDone = "VALIDATED".equals(r.status) || "REJECTED".equals(r.status);
            if (currentTab == 0 && isDone) continue;
            if (currentTab == 1 && !isDone) continue;

            count++;
            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 12);
            card.setLayoutParams(lp);
            card.setRadius(dpToPx(20));
            card.setCardElevation(dpToPx(1));
            card.setStrokeColor(ContextCompat.getColor(this, R.color.stroke_soft));
            card.setStrokeWidth(dpToPx(1));
            card.setCardBackgroundColor(Color.WHITE);

            LinearLayout layout = new LinearLayout(this);
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));

            LinearLayout header = new LinearLayout(this);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);

            TextView icon = new TextView(this);
            icon.setText("📄");
            icon.setTextSize(18);
            icon.setGravity(Gravity.CENTER);
            icon.setBackgroundResource(R.drawable.bg_circle);
            ViewCompat.setBackgroundTintList(icon, ColorStateList.valueOf(Color.parseColor("#EBF5FF")));
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dpToPx(44), dpToPx(44));
            icon.setLayoutParams(iconLp);

            LinearLayout textCol = new LinearLayout(this);
            textCol.setOrientation(LinearLayout.VERTICAL);
            textCol.setPadding(dpToPx(12), 0, 0, 0);
            LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            textCol.setLayoutParams(textLp);

            TextView title = new TextView(this);
            title.setText(r.title);
            title.setTextColor(Color.parseColor("#111827"));
            title.setTextSize(15);
            title.setTypeface(null, Typeface.BOLD);

            TextView reqId = new TextView(this);
            reqId.setText("N° DEM-2025-00" + (r.id > 0 ? r.id : 1));
            reqId.setTextColor(Color.parseColor("#6B7280"));
            reqId.setTextSize(12);
            reqId.setPadding(0, dpToPx(2), 0, 0);

            TextView date = new TextView(this);
            date.setText(android.text.format.DateFormat.format("dd MMM yyyy", r.createdAt));
            date.setTextColor(Color.parseColor("#9CA3AF"));
            date.setTextSize(12);

            textCol.addView(title);
            textCol.addView(reqId);
            textCol.addView(date);

            TextView badge = new TextView(this);
            badge.setPadding(dpToPx(10), dpToPx(4), dpToPx(10), dpToPx(4));
            badge.setTextSize(12);
            badge.setTypeface(null, Typeface.BOLD);
            badge.setBackgroundResource(R.drawable.bg_badge);

            if ("VALIDATED".equals(r.status)) {
                badge.setText("Validée");
                badge.setTextColor(Color.parseColor("#15803D"));
                ViewCompat.setBackgroundTintList(badge, ColorStateList.valueOf(Color.parseColor("#DCFCE7")));
            } else if ("REJECTED".equals(r.status)) {
                badge.setText("Rejetée");
                badge.setTextColor(Color.parseColor("#B91C1C"));
                ViewCompat.setBackgroundTintList(badge, ColorStateList.valueOf(Color.parseColor("#FEE2E2")));
            } else {
                badge.setText("En cours");
                badge.setTextColor(Color.parseColor("#B45309"));
                ViewCompat.setBackgroundTintList(badge, ColorStateList.valueOf(Color.parseColor("#FEF3C7")));
            }

            header.addView(icon);
            header.addView(textCol);
            header.addView(badge);
            layout.addView(header);

            card.addView(layout);
            containerRequests.addView(card);
        }

        if (count == 0) {
            TextView empty = new TextView(this);
            empty.setText("Aucune demande " + (currentTab == 0 ? "en cours" : "terminée") + ".");
            empty.setTextColor(Color.parseColor("#9CA3AF"));
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dpToPx(32), 0, dpToPx(32));
            containerRequests.addView(empty);
        }
    }

    private void renderNewRequestForm() {
        MaterialButton btnBackToList = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        btnBackToList.setText("← Retour à mes demandes");
        btnBackToList.setCornerRadius(dpToPx(20));
        btnBackToList.setOnClickListener(v -> {
            currentTab = 0;
            updateTabs();
            loadRequests();
        });
        containerRequests.addView(btnBackToList);

        TextView head = new TextView(this);
        head.setText("📋 Choisissez une démarche à déposer :");
        head.setTextColor(Color.parseColor("#111827"));
        head.setTextSize(16);
        head.setTypeface(null, Typeface.BOLD);
        head.setPadding(0, dpToPx(16), 0, dpToPx(12));
        containerRequests.addView(head);

        for (Procedure p : Procedures.ALL) {
            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 16);
            card.setLayoutParams(lp);
            card.setRadius(dpToPx(20));
            card.setCardElevation(dpToPx(1));
            card.setStrokeColor(ContextCompat.getColor(this, R.color.stroke_soft));
            card.setStrokeWidth(dpToPx(1));
            card.setCardBackgroundColor(Color.WHITE);

            LinearLayout layout = new LinearLayout(this);
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));

            TextView title = new TextView(this);
            title.setText("📄 " + p.title);
            title.setTextColor(Color.parseColor("#111827"));
            title.setTextSize(15);
            title.setTypeface(null, Typeface.BOLD);
            layout.addView(title);

            TextView sub = new TextView(this);
            sub.setText("Pièces justificatives requises :");
            sub.setTextColor(Color.parseColor("#6B7280"));
            sub.setTextSize(12);
            sub.setPadding(0, dpToPx(6), 0, dpToPx(4));
            layout.addView(sub);

            for (String doc : p.documents) {
                CheckBox cb = new CheckBox(this);
                cb.setText(doc);
                cb.setChecked(true);
                cb.setTextColor(Color.parseColor("#374151"));
                cb.setTextSize(13);
                layout.addView(cb);
            }

            attachedFileLabel = new TextView(this);
            attachedFileLabel.setText("📎 Aucun fichier joint");
            attachedFileLabel.setTextColor(Color.parseColor("#6B7280"));
            attachedFileLabel.setTextSize(12);
            attachedFileLabel.setPadding(0, dpToPx(6), 0, dpToPx(6));
            layout.addView(attachedFileLabel);

            MaterialButton btnAttach = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
            btnAttach.setText("📁 Importer un fichier / PDF / Image");
            btnAttach.setCornerRadius(dpToPx(12));
            btnAttach.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.setType("*/*");
                String[] mimes = {"application/pdf", "image/*"};
                intent.putExtra(Intent.EXTRA_MIME_TYPES, mimes);
                filePickerLauncher.launch(intent);
            });
            layout.addView(btnAttach);

            MaterialButton btnSubmit = new MaterialButton(this);
            btnSubmit.setText("🚀 Soumettre le dossier en ligne");
            ViewCompat.setBackgroundTintList(btnSubmit, ColorStateList.valueOf(Color.parseColor("#0064E0")));
            btnSubmit.setTextColor(Color.WHITE);
            btnSubmit.setCornerRadius(dpToPx(12));
            btnSubmit.setOnClickListener(v -> {
                int serviceId = 1;
                for (CampusService s : db.serviceDao().getAll()) {
                    if (s.name.toLowerCase(Locale.ROOT).contains(p.serviceName.toLowerCase(Locale.ROOT))) {
                        serviceId = s.id;
                        break;
                    }
                }

                ProcedureRequest req = new ProcedureRequest(
                        session.getUserId(),
                        p.key,
                        p.title,
                        serviceId,
                        "IN_PROGRESS",
                        System.currentTimeMillis()
                );
                db.requestDao().insert(req);
                CelebrationDialog.show(this, "📄", "Dossier Transmis !", "Votre demande '" + p.title + "' a été soumise avec succès au guichet.");
                Toast.makeText(this, "Dossier soumis avec succès !", Toast.LENGTH_LONG).show();
                currentTab = 0;
                updateTabs();
                loadRequests();
            });
            layout.addView(btnSubmit);

            card.addView(layout);
            containerRequests.addView(card);
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
