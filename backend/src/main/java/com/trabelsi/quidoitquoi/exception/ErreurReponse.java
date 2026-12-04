package com.trabelsi.quidoitquoi.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

public record ErreurReponse(
        @Schema(description = "Date et heure de l'erreur.", example = "2026-01-15T10:30:00Z")
        OffsetDateTime horodatage,
        @Schema(description = "Code HTTP retourné.", example = "404")
        int statut,
        @Schema(description = "Explication de l'erreur en français.", example = "Le groupe demandé n'existe pas.")
        String message,
        @Schema(description = "Chemin de la requête concernée.", example = "/api/groupes/99")
        String chemin) {
}
