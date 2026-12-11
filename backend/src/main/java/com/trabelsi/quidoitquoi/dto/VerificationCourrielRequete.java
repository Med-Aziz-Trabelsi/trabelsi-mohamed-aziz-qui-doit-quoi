package com.trabelsi.quidoitquoi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VerificationCourrielRequete(
        @Schema(description = "Jeton à usage unique reçu par courriel.", example = "jeton-de-verification",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Le jeton de vérification est obligatoire.")
        @Size(max = 128, message = "Le jeton de vérification est invalide.")
        String jeton) {
}
