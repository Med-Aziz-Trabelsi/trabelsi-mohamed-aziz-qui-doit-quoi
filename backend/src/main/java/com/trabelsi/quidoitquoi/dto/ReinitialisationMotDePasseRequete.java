package com.trabelsi.quidoitquoi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReinitialisationMotDePasseRequete(
        @Schema(description = "Jeton à usage unique reçu par courriel.", example = "jeton-de-reinitialisation",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Le jeton de réinitialisation est obligatoire.")
        @Size(max = 128, message = "Le jeton de réinitialisation est invalide.")
        String jeton,
        @Schema(description = "Nouveau mot de passe d'au moins 12 caractères.", example = "NouveauMotDePasse2026!",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Le nouveau mot de passe est obligatoire.")
        @Size(min = 12, max = 64,
                message = "Le nouveau mot de passe doit comporter entre 12 et 64 caractères.")
        String nouveauMotDePasse) {
}
