package com.trabelsi.quidoitquoi.exception;

import java.time.OffsetDateTime;

public record ErreurReponse(
        OffsetDateTime horodatage,
        int statut,
        String message,
        String chemin) {
}
