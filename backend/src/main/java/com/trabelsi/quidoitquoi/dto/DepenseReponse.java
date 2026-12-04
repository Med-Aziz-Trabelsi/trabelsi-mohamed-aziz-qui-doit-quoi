package com.trabelsi.quidoitquoi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DepenseReponse(
        @Schema(description = "Identifiant de la dépense.", example = "12")
        Long id,
        @Schema(description = "Intitulé de la dépense.", example = "Repas partagé")
        String titre,
        @Schema(description = "Montant de la dépense.", example = "24.50")
        BigDecimal montant,
        @Schema(description = "Date de la dépense.", example = "2026-01-15")
        LocalDate date,
        @Schema(description = "Identifiant du membre ayant payé.", example = "2")
        Long payeurId,
        @Schema(description = "Nom du membre ayant payé.", example = "Camille")
        String payeurNom,
        @Schema(description = "Identifiant du groupe concerné.", example = "1")
        Long groupeId,
        @Schema(description = "Identifiants des participants à la dépense.", example = "[2,3]")
        List<Long> participantsIds) {
}
