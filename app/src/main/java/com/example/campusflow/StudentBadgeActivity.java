package com.example.campusflow;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.campusflow.database.AppDatabase;
import com.example.campusflow.model.User;
import com.example.campusflow.utils.SessionManager;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;

/**
 * ====================================================================================
 * COMPOSANT : StudentBadgeActivity (Carte Étudiante Numérique & QR Code)
 * RÔLE :
 * 1. Affiche la carte d'étudiant numérique avec le nom, prénom et email de l'étudiant.
 * 2. Génère un QR Code unique d'identification grâce à la bibliothèque ZXing.
 * 3. Permet de partager les coordonnées de l'étudiant via un Intent implicite.
 * ====================================================================================
 */
public class StudentBadgeActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_badge);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // --- ÉTAPE 1 : Chargement des données de l'étudiant en base ---
        SessionManager session = new SessionManager(this);
        User user = AppDatabase.getInstance(this).userDao().findById(session.getUserId());
        if (user == null) {
            finish();
            return;
        }

        ((TextView) findViewById(R.id.txtPassName)).setText(user.fullName);
        ((TextView) findViewById(R.id.txtPassEmail)).setText(user.email);

        // --- ÉTAPE 2 : Génération dynamique du QR Code via ZXing BarcodeEncoder ---
        ImageView qrView = findViewById(R.id.imgPassQr);
        try {
            // Encode la chaîne d'identification unique de l'étudiant au format matriciel 2D QR Code
            Bitmap bmp = new BarcodeEncoder().encodeBitmap("STUDENT_ID_" + user.id + "_" + user.email, BarcodeFormat.QR_CODE, 400, 400);
            qrView.setImageBitmap(bmp);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // --- ÉTAPE 3 : Partage de la carte par Intent Implicite ---
        findViewById(R.id.btnSharePass).setOnClickListener(v -> {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Carte Étudiante Numérique ISGS");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Carte Étudiante ISGS - Sousse\nNom : " + user.fullName + "\nEmail : " + user.email + "\nSpécialité : Licence 3 Informatique de Gestion");
            startActivity(Intent.createChooser(shareIntent, "Partager ma carte"));
        });
    }
}
