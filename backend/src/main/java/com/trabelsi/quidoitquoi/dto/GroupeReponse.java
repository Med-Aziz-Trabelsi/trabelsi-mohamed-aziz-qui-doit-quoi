package com.trabelsi.quidoitquoi.dto;

import java.time.LocalDateTime;

public record GroupeReponse(
        Long id,
        String nom,
        String description,
        String devise,
        LocalDateTime dateCreation) {
}
