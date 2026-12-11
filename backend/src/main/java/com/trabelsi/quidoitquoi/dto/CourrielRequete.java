package com.trabelsi.quidoitquoi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CourrielRequete(
        @Schema(description = "Adresse courriel associée au compte.", example = "camille@example.test",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "L'adresse courriel est obligatoire.")
        @Email(message = "L'adresse courriel n'est pas valide.")
        @Size(max = 254, message = "L'adresse courriel ne peut pas dépasser 254 caractères.")
        String email) {
}
