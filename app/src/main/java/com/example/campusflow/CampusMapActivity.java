package com.example.campusflow;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class CampusMapActivity extends AppCompatActivity {
    private TextView txtGpsInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_campus_map);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        txtGpsInfo = findViewById(R.id.txtGpsInfo);

        findViewById(R.id.btnGoBlocA).setOnClickListener(v -> startRoute("Bloc A (Scolarité & Secrétariat)", "120m · 2 min à pied"));
        findViewById(R.id.btnGoBlocB).setOnClickListener(v -> startRoute("Bloc B (Guichet Bourses)", "180m · 3 min à pied"));
        findViewById(R.id.btnGoBiblio).setOnClickListener(v -> startRoute("Bibliothèque Universitaire", "250m · 4 min à pied"));

        findViewById(R.id.pinBlocA).setOnClickListener(v -> startRoute("Bloc A (Scolarité)", "120m · 2 min"));
        findViewById(R.id.pinBlocB).setOnClickListener(v -> startRoute("Bloc B (Bourses)", "180m · 3 min"));
        findViewById(R.id.pinBiblio).setOnClickListener(v -> startRoute("Bibliothèque", "250m · 4 min"));
        findViewById(R.id.pinBlocC).setOnClickListener(v -> startRoute("Bloc C (Informatique)", "300m · 5 min"));
    }

    private void startRoute(String destination, String distance) {
        if (txtGpsInfo != null) {
            txtGpsInfo.setText("🚶 Guichet cible : " + destination + " (" + distance + ")");
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle("🚶 Navigation GPS Piéton Campus ISGS")
                .setMessage("Itinéraire démarré vers : " + destination + "\n\nDistance : " + distance + "\n\n• Suivez le chemin dallé depuis l'entrée principale\n• Prenez le hall central du bâtiment")
                .setPositiveButton("Arrivé au guichet", (d, w) ->
                        Toast.makeText(this, "Vous êtes arrivé au " + destination, Toast.LENGTH_SHORT).show())
                .setNegativeButton("Fermer", null)
                .show();
    }
}
