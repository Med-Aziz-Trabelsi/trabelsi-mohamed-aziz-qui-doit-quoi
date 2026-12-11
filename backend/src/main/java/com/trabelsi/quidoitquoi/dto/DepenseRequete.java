package com.trabelsi.quidoitquoi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DepenseRequete(
        @Schema(description = "Intitulé de la dépense.", example = "Repas partagé",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Le titre de la dépense est obligatoire.")
        @Size(max = 150, message = "Le titre ne peut pas dépasser 150 caractères.")
        String titre,
        @Schema(description = "Montant positif, avec une précision maximale de trois décimales selon la devise.",
                example = "24.500",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Le montant de la dépense est obligatoire.")
        @DecimalMin(value = "0", inclusive = false, message = "Le montant doit être supérieur à zéro.")
        @Digits(integer = 10, fraction = 3, message = "Le montant doit comporter au maximum trois décimales.")
        BigDecimal montant,
        @Schema(description = "Date de la dépense au format ISO 8601.", example = "2026-01-15",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "La date de la dépense est obligatoire.")
        LocalDate date,
        @Schema(description = "Identifiant du membre ayant payé.", example = "2",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Le payeur est obligatoire.")
        @Positive(message = "L'identifiant du payeur doit être positif.")
        Long payeurId,
        @Schema(description = "Identifiant du groupe concerné.", example = "1",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Le groupe de la dépense est obligatoire.")
        @Positive(message = "L'identifiant du groupe doit être positif.")
        Long groupeId,
        @Schema(description = "Identifiants des membres entre lesquels répartir la dépense.",
                example = "[2,3]", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotEmpty(message = "La dépense doit avoir au moins un participant.")
        List<@NotNull @Positive(message = "L'identifiant de chaque participant doit être positif.") Long> participantsIds) {
}
