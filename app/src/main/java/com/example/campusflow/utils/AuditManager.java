package com.example.campusflow.utils;

import android.content.Context;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.AuditLog;
import com.example.campusflow.model.User;

/**
 * ====================================================================================
 * COMPOSANT : AuditManager (Journal d'Activité Admin & Blocage de Comptes)
 * RÔLE :
 * 1. Enregistre les actions d'administration (création d'agent, fermeture de guichet, réinitialisation mot de passe).
 * 2. Gère le blocage et déblocage d'accès des comptes utilisateurs.
 * ====================================================================================
 */
public class AuditManager {

    public static void logAction(Context context, String actorName, String action, String target) {
        try {
            AppDatabase db = AppDatabase.getInstance(context);
            db.auditDao().insert(new AuditLog(actorName, action + " : " + target, System.currentTimeMillis()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void setAccountBlocked(Context context, User user, boolean blocked) {
        try {
            AppDatabase db = AppDatabase.getInstance(context);
            user.isBlocked = blocked;
            db.userDao().update(user);
            logAction(context, "Admin", blocked ? "ACCOUNT_BLOCKED" : "ACCOUNT_UNBLOCKED", user.email);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
