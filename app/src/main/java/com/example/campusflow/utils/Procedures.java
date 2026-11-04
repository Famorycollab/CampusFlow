package com.example.campusflow.utils;

import java.util.Arrays;
import java.util.List;

public class Procedures {

    public static class Procedure {
        public final String key, title, serviceName;
        public final String[] documents, steps;

        Procedure(String key, String title, String serviceName, String[] documents, String[] steps) {
            this.key = key;
            this.title = title;
            this.serviceName = serviceName;
            this.documents = documents;
            this.steps = steps;
        }
    }

    private static final String[] STEPS = {
            "Cochez les documents que vous avez préparés",
            "Déposez la demande depuis l'application",
            "Suivez son état : Déposée, En cours, puis Validée ou Rejetée",
            "Une fois validée, prenez un ticket et retirez votre document au guichet"
    };

    public static final List<Procedure> ALL = Arrays.asList(
            new Procedure("attestation", "Attestation de scolarité", "Scolarité",
                    new String[]{"Carte d'étudiant", "Copie de la CIN"}, STEPS),
            new Procedure("releve", "Relevé de notes", "Scolarité",
                    new String[]{"Carte d'étudiant", "Copie de la CIN"}, STEPS),
            new Procedure("inscription", "Inscription / réinscription", "Scolarité",
                    new String[]{"Copie de la CIN", "Photos d'identité", "Relevé de notes précédent",
                            "Reçu de paiement des frais"}, STEPS),
            new Procedure("carte", "Duplicata de la carte d'étudiant", "Scolarité",
                    new String[]{"Copie de la CIN", "Photo d'identité", "Déclaration de perte"}, STEPS),
            new Procedure("bourse", "Dossier de bourse", "Bourses",
                    new String[]{"Copie de la CIN", "Attestation de scolarité",
                            "Justificatif de revenus des parents", "RIB bancaire"}, STEPS)
    );
}
