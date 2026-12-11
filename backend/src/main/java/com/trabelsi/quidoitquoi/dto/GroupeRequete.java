package com.trabelsi.quidoitquoi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record GroupeRequete(
        @Schema(description = "Nom du groupe.", example = "Séjour à la mer", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Le nom du groupe est obligatoire.")
        @Size(max = 100, message = "Le nom du groupe ne peut pas dépasser 100 caractères.")
        String nom,
        @Schema(description = "Description facultative du groupe.", example = "Dépenses du week-end.")
        @Size(max = 500, message = "La description ne peut pas dépasser 500 caractères.")
        String description,
        @Schema(description = "Code de devise de trois lettres majuscules.", example = "USD")
        @Pattern(regexp = "^[A-Z]{3}$", message = "La devise doit être un code de trois lettres majuscules.")
        String devise) {
}
