package com.trabelsi.quidoitquoi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record AcceptationInvitationRequete(
        @Schema(description = "Jeton à usage unique reçu dans le courriel d'invitation.",
                example = "valeur-aleatoire", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Le jeton d'invitation est obligatoire.")
        String jeton) {
}
