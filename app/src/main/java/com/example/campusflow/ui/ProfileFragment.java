package com.example.campusflow.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.campusflow.DocumentAssistantActivity;
import com.example.campusflow.EditProfileActivity;
import com.example.campusflow.HelpActivity;
import com.example.campusflow.HistoryActivity;
import com.example.campusflow.LoginActivity;
import com.example.campusflow.R;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.User;
import com.example.campusflow.utils.Constants;
import com.example.campusflow.utils.SessionManager;

public class ProfileFragment extends Fragment {
    public ProfileFragment() { super(R.layout.fragment_profile); }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        v.setAlpha(0f);
        v.setTranslationY(30f);
        v.animate().alpha(1f).translationY(0f).setDuration(400).start();

        View btnSettings = v.findViewById(R.id.btnSettings);
        if (btnSettings != null) {
            btnSettings.setOnClickListener(x -> startActivity(new Intent(requireContext(), EditProfileActivity.class)));
        }

        View rowEdit = v.findViewById(R.id.rowEdit);
        if (rowEdit != null) {
            rowEdit.setOnClickListener(x -> startActivity(new Intent(requireContext(), EditProfileActivity.class)));
        }

        View rowHistory = v.findViewById(R.id.rowHistory);
        if (rowHistory != null) {
            rowHistory.setOnClickListener(x -> startActivity(new Intent(requireContext(), HistoryActivity.class)));
        }

        View rowAssistant = v.findViewById(R.id.rowAssistant);
        if (rowAssistant != null) {
            rowAssistant.setOnClickListener(x -> startActivity(new Intent(requireContext(), DocumentAssistantActivity.class)));
        }

        View rowSettings = v.findViewById(R.id.rowSettings);
        if (rowSettings != null) {
            rowSettings.setOnClickListener(x -> startActivity(new Intent(requireContext(), HelpActivity.class)));
        }

        View rowHelp = v.findViewById(R.id.rowHelp);
        if (rowHelp != null) {
            rowHelp.setOnClickListener(x -> startActivity(new Intent(requireContext(), HelpActivity.class)));
        }

        View btnLogout = v.findViewById(R.id.btnLogout);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(x -> logout());
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        View v = getView();
        if (v == null) return;

        SessionManager session = new SessionManager(requireContext());
        User u = AppDatabase.getInstance(requireContext()).userDao().findById(session.getUserId());
        if (u == null) {
            logout();
            return;
        }

        String initials = "?";
        if (u.fullName != null && !u.fullName.trim().isEmpty()) {
            String[] parts = u.fullName.trim().split("\\s+");
            if (parts.length >= 2) {
                initials = (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
            } else {
                initials = u.fullName.substring(0, Math.min(2, u.fullName.length())).toUpperCase();
            }
        }

        TextView txtAvatar = v.findViewById(R.id.txtAvatar);
        if (txtAvatar != null) txtAvatar.setText(initials);

        TextView txtName = v.findViewById(R.id.txtName);
        if (txtName != null) txtName.setText(u.fullName);

        TextView txtEmail = v.findViewById(R.id.txtEmail);
        if (txtEmail != null) txtEmail.setText(u.email);

        TextView txtRole = v.findViewById(R.id.txtRole);
        if (txtRole != null) {
            String label = Constants.ROLE_ADMIN.equals(u.role) ? "Administrateur"
                    : Constants.ROLE_AGENT.equals(u.role) ? "Agent Guichet" : "Étudiant";
            txtRole.setText(label);
        }
    }

    private void logout() {
        new SessionManager(requireContext()).logout();
        Intent i = new Intent(requireContext(), LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
    }
}
