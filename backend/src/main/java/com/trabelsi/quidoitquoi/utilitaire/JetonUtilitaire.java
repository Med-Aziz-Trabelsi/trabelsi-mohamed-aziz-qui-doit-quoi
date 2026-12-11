package com.trabelsi.quidoitquoi.utilitaire;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

public final class JetonUtilitaire {

    private static final SecureRandom GENERATEUR = new SecureRandom();

    private JetonUtilitaire() {
    }

    public static String generer() {
        byte[] alea = new byte[32];
        GENERATEUR.nextBytes(alea);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(alea);
    }

    public static String empreinte(String valeur) {
        try {
            byte[] empreinte = MessageDigest.getInstance("SHA-256")
                    .digest(valeur.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(empreinte);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("L'algorithme SHA-256 est indisponible.", exception);
        }
    }
}
