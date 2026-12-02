package com.example.campusflow.utils;

// Importations des classes Android nécessaires pour les notifications et permissions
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
 * CLASSE : NotificationHelper (Gestionnaire des Notifications Push & Système)
 * VOCABULAIRE TECHNIQUE EXPLIQUÉ POUR LE PROFESSEUR :
 * - NotificationManager : Service système Android qui gère l'affichage des notifications.
 * - NotificationChannel : Canal obligatoire depuis Android 8.0 (API 26) pour grouper les alertes.
 * - PendingIntent : Jeton d'intention différée permettant à la notification d'ouvrir l'application au clic.
 */
public class NotificationHelper {

    // Constante identifiant le canal de notification unique pour la file d'attente
    private static final String CHANNEL_ID = "campusflow_queue";

    /**
     * Enregistre la notification dans la base de données Room et déclenche l'alerte système.
     * @param c Contexte d'exécution
     * @param userId ID de l'étudiant destinataire
     * @param title Titre de la notification
     * @param message Message détaillé
     */
    public static void send(Context c, int userId, String title, String message) {
        // Instruction 1 : Vérifie si l'ID utilisateur est valide (supérieur à 0)
        if (userId <= 0) return; // Quitte la méthode si l'ID est invalide
        
        // Instruction 2 : Insère la notification dans la table 'notifications' de la base SQLite Room
        AppDatabase.getInstance(c).notificationDao()
                .insert(new AppNotification(userId, title, message, System.currentTimeMillis()));
                
        // Instruction 3 : Appelle la méthode d'affichage de la notification dans la barre système Android
        showSystem(c, title, message);
    }

    /**
     * Crée, configure et affiche la notification système via le NotificationManager Android.
     */
    private static void showSystem(Context c, String title, String message) {
        // Instruction 1 : Vérifie si la version Android est 13+ (API 33) et si la permission est accordée
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(c,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return; // Quitte la méthode si l'utilisateur a refusé la permission de notification
        }

        // Instruction 2 : Récupère le service système NotificationManager du téléphone
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);

        // Instruction 3 : Crée le canal de notification haute priorité si la version Android est 8.0+ (API 26+)
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(
                    CHANNEL_ID, "File d'attente", NotificationManager.IMPORTANCE_HIGH));
        }

        // Instruction 4 : Crée un PendingIntent pour ouvrir l'application (SplashActivity) lorsque l'étudiant clique sur la notification
        PendingIntent pi = PendingIntent.getActivity(c, 0, new Intent(c, SplashActivity.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        // Instruction 5 : Construit la notification avec icône, titre, message et priorité haute
        NotificationCompat.Builder b = new NotificationCompat.Builder(c, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_ticket) // Icône de la notification dans la barre d'état
                .setContentTitle(title)              // Titre de la notification
                .setContentText(message)             // Texte/message de la notification
                .setAutoCancel(true)                 // Supprime la notification au clic de l'utilisateur
                .setContentIntent(pi)                // Associe l'action de clic (PendingIntent)
                .setPriority(NotificationCompat.PRIORITY_HIGH); // Priorité haute pour affichage en bannière pop-up

        // Instruction 6 : Affiche la notification finale dans le système Android avec un ID unique basé sur l'heure
        nm.notify((int) (System.currentTimeMillis() % Integer.MAX_VALUE), b.build());
    }
}
