package com.example.campusflow.utils;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import com.example.campusflow.R;
import com.example.campusflow.SplashActivity;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.AppNotification;

/**
 * ====================================================================================
 * COMPOSANT : NotificationHelper (Gestionnaire des Notifications Push & Système)
 * RÔLE :
 * 1. Enregistre la notification dans la table SQLite `AppNotification` (pour l'historique interne).
 * 2. Déclenche une notification système Android haute priorité (NotificationChannel)
 *    pour avertir l'étudiant même si l'application est fermée ou en arrière-plan.
 * ====================================================================================
 */
public class NotificationHelper {
    private static final String CHANNEL_ID = "campusflow_queue";

    /**
     * Persiste et affiche une notification push.
     */
    public static void send(Context c, int userId, String title, String message) {
        if (userId <= 0) return;
        AppDatabase.getInstance(c).notificationDao()
                .insert(new AppNotification(userId, title, message, System.currentTimeMillis()));
        showSystem(c, title, message);
    }

    /**
     * Crée et affiche la notification système via le NotificationManager Android.
     */
    private static void showSystem(Context c, String title, String message) {
        // Vérifie la permission Android 13+ (POST_NOTIFICATIONS)
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(c,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);

        // Crée le canal de notification haute priorité requis pour Android 8.0+ (API 26+)
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(
                    CHANNEL_ID, "File d'attente", NotificationManager.IMPORTANCE_HIGH));
        }

        PendingIntent pi = PendingIntent.getActivity(c, 0, new Intent(c, SplashActivity.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Builder b = new NotificationCompat.Builder(c, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_ticket)
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        nm.notify((int) (System.currentTimeMillis() % Integer.MAX_VALUE), b.build());
    }
}
