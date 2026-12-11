package com.trabelsi.quidoitquoi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record MessageReponse(
        @Schema(description = "Message informatif destiné à l'utilisateur.",
                example = "Si le compte est admissible, un courriel sera envoyé.")
        String message) {
}
