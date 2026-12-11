package com.trabelsi.quidoitquoi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangementMotDePasseRequete(
        @Schema(description = "Mot de passe actuel du compte.", example = "MotDePasseActuel2026!",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Le mot de passe actuel est obligatoire.")
        @Size(max = 64, message = "Le mot de passe actuel ne peut pas dépasser 64 caractères.")
        String motDePasseActuel,
        @Schema(description = "Nouveau mot de passe d'au moins 12 caractères.", example = "NouveauMotDePasse2026!",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Le nouveau mot de passe est obligatoire.")
        @Size(min = 12, max = 64,
                message = "Le nouveau mot de passe doit comporter entre 12 et 64 caractères.")
        String nouveauMotDePasse) {
}
