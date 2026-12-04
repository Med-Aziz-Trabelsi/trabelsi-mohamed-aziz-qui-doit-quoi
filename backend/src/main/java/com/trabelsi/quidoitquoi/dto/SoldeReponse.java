package com.trabelsi.quidoitquoi.dto;

import java.math.BigDecimal;

public record SoldeReponse(
        Long membreId,
        String nom,
        BigDecimal solde) {
}
