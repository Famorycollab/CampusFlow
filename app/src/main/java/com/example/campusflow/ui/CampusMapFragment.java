package com.example.campusflow.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.campusflow.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * ====================================================================================
 * COMPOSANT : CampusMapFragment (Plan Interactif du Campus ISGS)
 * RÔLE :
 * 1. Affiche la carte 3D/isométrique du campus ISGS Sousse.
 * 2. Permet de cliquer sur les épingles (Bibliothèque, Scolarité, Administration, etc.)
 *    pour afficher instantanément les détails et l'itinéraire GPS dans la carte du bas.
 * ====================================================================================
 */
public class CampusMapFragment extends Fragment {

    private TextView txtBuildingName, txtBuildingSub;

    public CampusMapFragment() { super(R.layout.fragment_campus_map); }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        txtBuildingName = v.findViewById(R.id.txtBuildingName);
        txtBuildingSub = v.findViewById(R.id.txtBuildingSub);

        // Bouton retour
        v.findViewById(R.id.btnBack).setOnClickListener(x ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());

        // Clics sur les épingles de la carte
        v.findViewById(R.id.pinBiblio).setOnClickListener(x ->
                selectBuilding("Bibliothèque Universitaire", "Bâtiment D - 1er Étage", "250m · 4 min à pied"));

        v.findViewById(R.id.pinScolarite).setOnClickListener(x ->
                selectBuilding("Scolarité", "Bâtiment A - Rez-de-chaussée", "120m · 2 min à pied"));

        v.findViewById(R.id.pinAdmin).setOnClickListener(x ->
                selectBuilding("Administration", "Bâtiment Principal - 2ème Étage", "200m · 3 min à pied"));

        v.findViewById(R.id.pinResto).setOnClickListener(x ->
                selectBuilding("Restaurant Universitaire", "Zone Est - Près des résidences", "300m · 5 min à pied"));

        v.findViewById(R.id.pinAmphi).setOnClickListener(x ->
                selectBuilding("Amphithéâtre Ibn Khaldoun", "Bâtiment C - Rez-de-chaussée", "150m · 2 min à pied"));

        // Clic sur la carte du bas pour lancer l'itinéraire GPS
        v.findViewById(R.id.cardSelectedBuilding).setOnClickListener(x -> {
            String name = txtBuildingName.getText().toString();
            String sub = txtBuildingSub.getText().toString();
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("🚶 Itinéraire GPS Piéton")
                    .setMessage("Navigation vers : " + name + "\nLocalisation : " + sub + "\n\n• Suivez le chemin principal depuis l'entrée de l'ISGS.\n• Entrez par la porte principale.")
                    .setPositiveButton("C'est parti", (d, w) ->
                            Toast.makeText(requireContext(), "Itinéraire lancé vers " + name, Toast.LENGTH_SHORT).show())
                    .setNegativeButton("Fermer", null)
                    .show();
        });
    }

    private void selectBuilding(String name, String sub, String distance) {
        if (txtBuildingName != null) txtBuildingName.setText(name);
        if (txtBuildingSub != null) txtBuildingSub.setText(sub + " · " + distance);
    }
}
