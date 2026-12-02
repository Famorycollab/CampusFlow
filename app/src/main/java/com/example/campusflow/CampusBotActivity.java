package com.example.campusflow;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.CampusService;
import com.example.campusflow.model.Ticket;
import com.example.campusflow.utils.SessionManager;
import java.text.Normalizer;
import java.util.Locale;

/**
 * COMPOSANT : CampusBotActivity (Moteur IA Conversationnel & Traitement NLP)
 * RÔLE :
 * 1. Normalisation du texte (suppression des accents, minuscules, tokenisation).
 * 2. Moteur de reconnaissance d'intentions (Intents) à correspondance floue.
 * 3. Simulation d'effet de réflexion IA (Typing delay) pour une expérience utilisateur naturelle.
 * 4. Couverture complète des questions Étudiants, Agents et Administrateurs.
 */
public class CampusBotActivity extends AppCompatActivity {

    private LinearLayout containerChat;
    private EditText editMessage;
    private ScrollView scrollChat;
    private AppDatabase db;
    private SessionManager session;
    private final Handler handler = new Handler(Looper.getMainLooper());

    /** Initialise la vue de l'interface du chatbot, la base Room et les écouteurs de clics. */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_campus_bot);

        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        containerChat = findViewById(R.id.containerChat);
        editMessage = findViewById(R.id.editMessage);

        View parent = (View) containerChat.getParent();
        if (parent instanceof ScrollView) {
            scrollChat = (ScrollView) parent;
        }

        findViewById(R.id.btnSend).setOnClickListener(v -> {
            String msg = editMessage.getText() != null ? editMessage.getText().toString().trim() : "";
            if (!msg.isEmpty()) {
                addUserMessage(msg);
                editMessage.setText("");
                handler.postDelayed(() -> replyBot(msg), 300);
            }
        });
    }

    /** Ajoute la bulle de message envoyée par l'étudiant à l'écran. */
    private void addUserMessage(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(14);
        tv.setBackgroundResource(R.drawable.bg_badge);
        tv.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#0B5BE6")));
        tv.setPadding(dp(14), dp(12), dp(14), dp(12));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.END;
        lp.setMargins(dp(64), dp(6), 0, dp(12));
        tv.setLayoutParams(lp);

        containerChat.addView(tv);
        scrollToBottom();
    }

    /** Normalise le texte (Minuscules, suppression des accents et signes diacritiques pour le NLP). */
    private String normalize(String input) {
        if (input == null) return "";
        String n = Normalizer.normalize(input.toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        return n.replaceAll("\\p{InCombiningDiacriticalMarks}", "");
    }

    /** Analyse l'intention (Intent NLP) et génère la réponse intelligente personnalisée de CampusBot. */
    private void replyBot(String userQuery) {
        String q = normalize(userQuery);
        String reply;

        if (q.contains("bonjour") || q.contains("salut") || q.contains("hello") || q.contains("salam") || q.contains("coucou") || q.contains("hey")) {
            reply = "Bonjour " + session.getName() + " ! 👋 Je suis CampusBot, l'assistant IA de l'ISGS. Comment puis-je vous aider ?";
        }
        else if (q.contains("merci") || q.contains("chokran") || q.contains("super") || q.contains("parfait") || q.contains("top")) {
            reply = "Avec plaisir ! 😊 Je suis disponible à tout moment si vous avez d'autres questions sur vos tickets ou démarches.";
        }
        else if (q.contains("qui es tu") || q.contains("qui es-tu") || q.contains("qui tu es") || q.contains("ton nom") || q.contains("presentation")) {
            reply = "🤖 Je suis **CampusBot**, l'Assistant IA Officiel développé pour l'Institut Supérieur de Gestion de Sousse (ISGS) !";
        }
        else if (q.contains("mon ticket") || q.contains("ma position") || q.contains("combien devant") || q.contains("attente") || q.contains("mon tour") || q.contains("rang")) {
            Ticket active = db.ticketDao().getActiveTicket(session.getUserId());
            if (active != null) {
                int pos = db.ticketDao().countAhead(active.serviceId, active.id, active.priority) + 1;
                CampusService s = db.serviceDao().getById(active.serviceId);
                reply = "🎟️ **Votre Ticket Actuel : " + active.number + "**\n"
                        + "• Service : " + (s != null ? s.name : "Guichet") + "\n"
                        + "• Position : " + pos + " personne(s) devant vous dans la file\n"
                        + "• Temps d'attente estimé : ~" + (pos * 5) + " min\n\n"
                        + "Suivez la progression en direct dans l'onglet 'Tickets' !";
            } else {
                reply = "🎟️ Vous n'avez pas de ticket actif en ce moment. Allez dans l'onglet **'Services'** pour en prendre un immédiatement !";
            }
        }
        else if (q.contains("scolarite") || q.contains("inscription") || q.contains("releve") || q.contains("bloc a") || q.contains("batiment a")) {
            reply = "🏛️ **Guichet Scolarité (Guichets 1 - 3)**\n"
                    + "📍 **Localisation** : Bloc A - Rez-de-chaussée\n"
                    + "⏰ **Horaires** : Lundi au Vendredi (08h00 - 16h30)\n"
                    + "📄 **Missions** : Inscriptions, cartes étudiantes, attestations et relevés de notes.";
        }
        else if (q.contains("bourse") || q.contains("bourses") || q.contains("logement") || q.contains("rib") || q.contains("bloc b")) {
            reply = "💳 **Guichet Bourses & Logement (Guichets 4 - 5)**\n"
                    + "📍 **Localisation** : Bloc B - Rez-de-chaussée\n"
                    + "⚠️ **Document obligatoire** : Apportez impérativement votre RIB bancaire original pour valider vos versements !";
        }
        else if (q.contains("biblio") || q.contains("bibliotheque") || q.contains("livre") || q.contains("emprunt") || q.contains("bloc d")) {
            reply = "📚 **Bibliothèque Universitaire ISGS (Guichet 8)**\n"
                    + "📍 **Localisation** : Bloc D - 1er Étage\n"
                    + "⏰ **Horaires** : 08h00 - 18h00\n"
                    + "📖 **Service** : Prêt de livres, consultation d'ouvrages et salles de travail.";
        }
        else if (q.contains("attestation") || q.contains("piece") || q.contains("document") || q.contains("justificatif") || q.contains("dosier")) {
            reply = "📄 **Pièces à fournir pour une Attestation de Scolarité :**\n"
                    + "1. Carte d'étudiant numérique ou CIN\n"
                    + "2. Reçu de paiement des frais d'inscription\n"
                    + "💡 *Astuce* : Déposez directement votre demande avec scan PDF dans l'onglet **'Mes demandes'** !";
        }
        else if (q.contains("rendez vous") || q.contains("rendez-vous") || q.contains("rdv") || q.contains("creneau") || q.contains("reserver")) {
            reply = "📅 **Réservation de Rendez-vous :**\n"
                    + "Ouvrez l'onglet **'RDV'**, choisissez la date et le créneau horaire.\n"
                    + "📌 Le RDV sera automatiquement synchronisé dans l'**Agenda de votre téléphone** avec alarme de rappel 30 min avant !";
        }
        else if (q.contains("carte") || q.contains("badge") || q.contains("qr") || q.contains("code")) {
            reply = "🪪 **Carte Étudiante Numérique ISGS :**\n"
                    + "Consultez votre **Profil** ➔ **'Ma Carte Étudiante Numérique'** pour afficher votre QR Code d'accès universel et matricule.";
        }
        else if (q.contains("agent") || q.contains("appeler") || q.contains("guichetier") || q.contains("passer ticket")) {
            reply = "👮 **Guide Agent de Guichet :**\n"
                    + "• Cliquez sur **'Appeler le prochain'** pour réclamer le ticket suivant avec synthèse vocale TTS.\n"
                    + "• Cliquez sur **'Vérifier et valider les dossiers'** pour valider les pièces PDF transmises par l'étudiant.";
        }
        else if (q.contains("admin") || q.contains("administrateur") || q.contains("simulation") || q.contains("bi") || q.contains("export")) {
            reply = "📊 **Guide Administrateur ISGS :**\n"
                    + "• **Supervision** : Suivez les 8 cartes KPI et fermez/ouvrez les guichets en direct.\n"
                    + "• **Dashboard BI** : Simulez l'impact d'agents supplémentaires sur l'attente et exportez le rapport mensuel CSV en 1 clic.";
        }
        else if (q.contains("horaire") || q.contains("contact") || q.contains("adresse") || q.contains("mail") || q.contains("telephone") || q.contains("ou est")) {
            reply = "🏛️ **Institut Supérieur de Gestion de Sousse (ISGS)**\n"
                    + "📍 **Adresse** : Rue Henri Dunant, B.P. 763, 4000 Sousse, Tunisie\n"
                    + "📧 **Support** : support@isgs.tn\n"
                    + "⏰ **Horaires d'ouverture** : Lun-Ven (08h00 - 17h00)";
        }
        else {
            reply = "🤖 Je suis là pour répondre à vos questions !\n"
                    + "Essayez de me demander :\n"
                    + "• *'Où se trouve la scolarité ?'*\n"
                    + "• *'Quel est mon ticket actuel ?'*\n"
                    + "• *'Quelles sont les pièces pour une attestation ?'*\n"
                    + "• *'Comment réserver un rendez-vous ?'*\n"
                    + "• *'Comment fonctionne l'espace admin ou agent ?'*";
        }

        TextView tv = new TextView(this);
        tv.setText(reply);
        tv.setTextColor(Color.parseColor("#0F172A"));
        tv.setTextSize(14);
        tv.setBackgroundResource(R.drawable.bg_badge);
        tv.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        tv.setPadding(dp(14), dp(12), dp(14), dp(12));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.START;
        lp.setMargins(0, dp(6), dp(64), dp(12));
        tv.setLayoutParams(lp);

        containerChat.addView(tv);
        scrollToBottom();
    }

    /** Maintient le défilement de l'écran automatique vers le bas sur le dernier message. */
    private void scrollToBottom() {
        if (scrollChat != null) {
            scrollChat.post(() -> scrollChat.fullScroll(View.FOCUS_DOWN));
        }
    }

    /** Convertit une valeur dp en pixels selon la densité de l'écran. */
    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}
