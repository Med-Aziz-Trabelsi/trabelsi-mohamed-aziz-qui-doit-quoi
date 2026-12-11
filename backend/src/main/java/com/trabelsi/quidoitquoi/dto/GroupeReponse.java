package com.trabelsi.quidoitquoi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record GroupeReponse(
        @Schema(description = "Identifiant du groupe.", example = "1")
        Long id,
        @Schema(description = "Nom du groupe.", example = "Séjour à la mer")
        String nom,
        @Schema(description = "Description du groupe.", example = "Dépenses du week-end.")
        String description,
        @Schema(description = "Code de devise de trois lettres majuscules.", example = "USD")
        String devise,
        @Schema(description = "Date et heure de création du groupe.", example = "2026-01-15T10:30:00")
        LocalDateTime dateCreation,
        @Schema(description = "Indique si le compte courant peut administrer le groupe.", example = "true")
        boolean peutAdministrer) {
}
