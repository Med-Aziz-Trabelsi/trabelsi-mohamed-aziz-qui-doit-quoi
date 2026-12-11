package com.trabelsi.quidoitquoi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record InscriptionRequete(
        @Schema(description = "Adresse courriel du compte.", example = "camille@example.test",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "L'adresse courriel est obligatoire.")
        @Email(message = "L'adresse courriel n'est pas valide.")
        @Size(max = 254, message = "L'adresse courriel ne peut pas dépasser 254 caractères.")
        String email,
        @Schema(description = "Nom d'utilisateur unique, composé de lettres, chiffres, points, tirets ou soulignements.",
                example = "camille_2026", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Le nom d'utilisateur est obligatoire.")
        @Size(min = 3, max = 30, message = "Le nom d'utilisateur doit comporter entre 3 et 30 caractères.")
        @Pattern(regexp = "^[a-zA-Z0-9][a-zA-Z0-9._-]*$",
                message = "Le nom d'utilisateur doit commencer par une lettre ou un chiffre et ne contenir que des lettres, chiffres, points, tirets ou soulignements.")
        String nomUtilisateur,
        @Schema(description = "Mot de passe d'au moins 12 caractères.", example = "MotDePasseExemple2026!",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Le mot de passe est obligatoire.")
        @Size(min = 12, max = 64, message = "Le mot de passe doit comporter entre 12 et 64 caractères.")
        String motDePasse) {
}
