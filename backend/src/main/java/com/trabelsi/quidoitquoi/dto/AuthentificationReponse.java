package com.trabelsi.quidoitquoi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record AuthentificationReponse(
        @Schema(description = "Jeton d'accès JWT à présenter comme Bearer.", example = "eyJhbGciOiJIUzI1NiJ9...")
        String jeton,
        @Schema(description = "Type du jeton d'accès.", example = "Bearer")
        String type,
        @Schema(description = "Durée de validité du jeton en secondes.", example = "3600")
        long expireDans,
        @Schema(description = "Informations publiques du compte authentifié.")
        UtilisateurReponse utilisateur) {
}
