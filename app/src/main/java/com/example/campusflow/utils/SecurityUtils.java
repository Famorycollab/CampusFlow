package com.example.campusflow.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utilitaire cryptographique pour la sécurité des mots de passe
 * et des réponses de sécurité (hachage SHA-256).
 */
public class SecurityUtils {

    /**
     * Hache une chaîne de caractères en utilisant l'algorithme SHA-256.
     * @param input Chaîne en clair (mot de passe)
     * @return Empreinte hachée hexadécimale
     */
    public static String hash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Normalise et hache la réponse à la question de sécurité
     * en ignorant les espaces superflus et la casse (majuscules/minuscules).
     * @param answer Réponse en clair fournie par l'utilisateur
     * @return Empreinte hachée de la réponse
     */
    public static String hashAnswer(String answer) {
        return hash(answer.trim().toLowerCase(java.util.Locale.ROOT));
    }
}
