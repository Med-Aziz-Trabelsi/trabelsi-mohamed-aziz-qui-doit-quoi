package com.trabelsi.quidoitquoi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InscriptionRequete(
        @Schema(description = "Adresse courriel du compte.", example = "camille@example.test",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "L'adresse courriel est obligatoire.")
        @Email(message = "L'adresse courriel n'est pas valide.")
        @Size(max = 254, message = "L'adresse courriel ne peut pas dépasser 254 caractères.")
        String email,
        @Schema(description = "Mot de passe d'au moins 12 caractères.", example = "MotDePasseExemple2026!",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Le mot de passe est obligatoire.")
        @Size(min = 12, max = 64, message = "Le mot de passe doit comporter entre 12 et 64 caractères.")
        String motDePasse) {
}
