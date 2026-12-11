package com.trabelsi.quidoitquoi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record NomUtilisateurRequete(
        @Schema(description = "Nom d'utilisateur unique.", example = "camille_2026",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Le nom d'utilisateur est obligatoire.")
        @Size(min = 3, max = 30, message = "Le nom d'utilisateur doit comporter entre 3 et 30 caractères.")
        @Pattern(regexp = "^[a-zA-Z0-9][a-zA-Z0-9._-]*$",
                message = "Le nom d'utilisateur doit commencer par une lettre ou un chiffre et ne contenir que des lettres, chiffres, points, tirets ou soulignements.")
        String nomUtilisateur) {
}
