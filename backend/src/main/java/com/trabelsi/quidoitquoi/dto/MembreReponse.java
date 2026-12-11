package com.trabelsi.quidoitquoi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record MembreReponse(
        @Schema(description = "Identifiant du membre.", example = "2")
        Long id,
        @Schema(description = "Nom du membre.", example = "Camille")
        String nom,
        @Schema(description = "Adresse courriel du membre.", example = "camille@example.test")
        String email,
        @Schema(description = "Identifiant du groupe auquel appartient le membre.", example = "1")
        Long groupeId,
        @Schema(description = "Indique si le membre est lié à un compte utilisateur.", example = "true")
        boolean compteLie) {
}
