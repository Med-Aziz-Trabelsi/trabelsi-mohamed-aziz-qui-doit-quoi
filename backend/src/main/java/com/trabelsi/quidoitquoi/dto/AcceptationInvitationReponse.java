package com.trabelsi.quidoitquoi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record AcceptationInvitationReponse(
        @Schema(description = "Identifiant du groupe rejoint.", example = "1")
        Long groupeId,
        @Schema(description = "Nom du groupe rejoint.", example = "Séjour à la mer")
        String groupeNom) {
}
