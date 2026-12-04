package com.trabelsi.quidoitquoi.dto;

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
        @NotBlank(message = "Le titre de la dépense est obligatoire.")
        @Size(max = 150, message = "Le titre ne peut pas dépasser 150 caractères.")
        String titre,
        @NotNull(message = "Le montant de la dépense est obligatoire.")
        @DecimalMin(value = "0.01", message = "Le montant doit être supérieur à zéro.")
        @Digits(integer = 10, fraction = 2, message = "Le montant doit comporter au maximum deux décimales.")
        BigDecimal montant,
        @NotNull(message = "La date de la dépense est obligatoire.")
        LocalDate date,
        @NotNull(message = "Le payeur est obligatoire.")
        @Positive(message = "L'identifiant du payeur doit être positif.")
        Long payeurId,
        @NotNull(message = "Le groupe de la dépense est obligatoire.")
        @Positive(message = "L'identifiant du groupe doit être positif.")
        Long groupeId,
        @NotEmpty(message = "La dépense doit avoir au moins un participant.")
        List<@NotNull @Positive(message = "L'identifiant de chaque participant doit être positif.") Long> participantsIds) {
}
