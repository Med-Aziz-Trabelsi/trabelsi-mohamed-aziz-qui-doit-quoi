package com.trabelsi.quidoitquoi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record GroupeRequete(
        @NotBlank(message = "Le nom du groupe est obligatoire.")
        @Size(max = 100, message = "Le nom du groupe ne peut pas dépasser 100 caractères.")
        String nom,
        @Size(max = 500, message = "La description ne peut pas dépasser 500 caractères.")
        String description,
        @Pattern(regexp = "^[A-Z]{3}$", message = "La devise doit être un code ISO de trois lettres majuscules.")
        String devise) {
}
