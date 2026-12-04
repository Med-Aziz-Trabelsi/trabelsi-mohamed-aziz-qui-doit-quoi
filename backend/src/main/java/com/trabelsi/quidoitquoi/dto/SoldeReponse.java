package com.trabelsi.quidoitquoi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

public record SoldeReponse(
        @Schema(description = "Identifiant du membre.", example = "2")
        Long membreId,
        @Schema(description = "Nom du membre.", example = "Camille")
        String nom,
        @Schema(description = "Solde du membre : total payé moins les parts dues.", example = "-3.33")
        BigDecimal solde) {
}
