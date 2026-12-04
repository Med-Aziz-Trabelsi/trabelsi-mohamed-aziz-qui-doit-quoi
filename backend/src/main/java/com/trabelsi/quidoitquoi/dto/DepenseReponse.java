package com.trabelsi.quidoitquoi.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DepenseReponse(
        Long id,
        String titre,
        BigDecimal montant,
        LocalDate date,
        Long payeurId,
        String payeurNom,
        Long groupeId,
        List<Long> participantsIds) {
}
