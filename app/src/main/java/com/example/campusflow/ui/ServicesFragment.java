package com.example.campusflow.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.campusflow.MainActivity;
import com.example.campusflow.R;
import com.example.campusflow.TakeTicketActivity;
import com.example.campusflow.adapter.ServiceAdapter;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.CampusService;
import com.google.android.material.chip.ChipGroup;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * ====================================================================================
 * COMPOSANT : ServicesFragment (Onglet Liste des Services & Guichets)
 * RÔLE :
 * 1. Affiche la liste des services universitaires de l'ISGS dans un RecyclerView.
 * 2. Filtre les services en temps réel à la saisie de texte via TextWatcher.
 * 3. Permet le filtrage par puces d'états (ChipGroup : Tous, Ouverts, Attente courte).
 * 4. Déclenche la prise de ticket (TakeTicketActivity) lors de la sélection d'un service.
 * ====================================================================================
 */
public class ServicesFragment extends Fragment {

    private RecyclerView rv;
    private EditText editSearch;
    private ChipGroup chipGroup;
    private View layoutEmpty;

    // Lanceur d'activité avec attente de résultat (ActivityResultLauncher)
    private final ActivityResultLauncher<Intent> takeTicketLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    // Si le ticket a été pris avec succès, redirige vers l'onglet 'Mon Ticket'
                    ((MainActivity) requireActivity()).goTo(R.id.nav_ticket);
                }
            });

    public ServicesFragment() { super(R.layout.fragment_services); }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        rv = v.findViewById(R.id.recyclerServices);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        layoutEmpty = v.findViewById(R.id.layoutEmpty);
        chipGroup = v.findViewById(R.id.chipGroup);
        editSearch = v.findViewById(R.id.editSearch);

        // Bouton de retour
        v.findViewById(R.id.btnBack).setOnClickListener(x ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());

        // --- ÉTAPE 1 : Filtrage dynamique par texte saisie (TextWatcher) ---
        editSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) { show(); }
        });

        // --- ÉTAPE 2 : Filtrage par puces (Chips Material Design) ---
        chipGroup.setOnCheckedStateChangeListener((group, ids) -> show());
    }

    @Override
    public void onResume() {
        super.onResume();
        show();
    }

    /**
     * Interroge la base Room et filtre la liste des services selon le texte et les puces.
     */
    private void show() {
        AppDatabase db = AppDatabase.getInstance(requireContext());
        String needle = editSearch.getText().toString().trim().toLowerCase(Locale.ROOT);
        int checked = chipGroup.getCheckedChipId();

        List<CampusService> out = new ArrayList<>();
        for (CampusService s : db.serviceDao().getAll()) {
            // Filtre 1 : Correspondance du texte de recherche
            if (!s.name.toLowerCase(Locale.ROOT).contains(needle)) continue;
            // Filtre 2 : Uniquement les guichets ouverts
            if (checked == R.id.chipOpen && !s.isOpen) continue;
            // Filtre 3 : Uniquement les files d'attente courtes (<= 5 personnes)
            if (checked == R.id.chipShort
                    && (!s.isOpen || db.ticketDao().countWaiting(s.id) > 5)) continue;
            out.add(s);
        }

        layoutEmpty.setVisibility(out.isEmpty() ? View.VISIBLE : View.GONE);

        // Mise à jour de l'adaptateur RecyclerView avec la liste filtrée
        rv.setAdapter(new ServiceAdapter(requireContext(), out, s -> {
            // Ouvre l'écran de confirmation de prise de ticket pour ce service
            Intent i = new Intent(requireContext(), TakeTicketActivity.class);
            i.putExtra(TakeTicketActivity.EXTRA_SERVICE_ID, s.id);
            takeTicketLauncher.launch(i);
        }));
    }
}
