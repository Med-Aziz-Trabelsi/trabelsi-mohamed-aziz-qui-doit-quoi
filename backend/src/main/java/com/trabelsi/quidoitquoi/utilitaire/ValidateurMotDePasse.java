package com.trabelsi.quidoitquoi.utilitaire;

import com.trabelsi.quidoitquoi.exception.RequeteInvalideException;
import java.nio.charset.StandardCharsets;

public final class ValidateurMotDePasse {

    private ValidateurMotDePasse() {
    }

    public static void verifierLongueurOctets(String motDePasse) {
        if (motDePasse.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new RequeteInvalideException(
                    "Le mot de passe ne peut pas dépasser 72 octets en UTF-8.");
        }
    }
}
