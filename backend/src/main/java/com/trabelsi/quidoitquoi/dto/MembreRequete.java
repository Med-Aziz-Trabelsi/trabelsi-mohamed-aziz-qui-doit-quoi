package com.trabelsi.quidoitquoi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MembreRequete(
        @Schema(description = "Nom du membre.", example = "Camille", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Le nom du membre est obligatoire.")
        @Size(max = 100, message = "Le nom du membre ne peut pas dépasser 100 caractères.")
        String nom,
        @Schema(description = "Adresse courriel du membre.", example = "camille@example.test",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "L'adresse courriel est obligatoire.")
        @Email(message = "L'adresse courriel n'est pas valide.")
        @Size(max = 254, message = "L'adresse courriel ne peut pas dépasser 254 caractères.")
        String email,
        @Schema(description = "Identifiant du groupe auquel rattacher le membre.", example = "1",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Le groupe du membre est obligatoire.")
        @Positive(message = "L'identifiant du groupe doit être positif.")
        Long groupeId) {
}
