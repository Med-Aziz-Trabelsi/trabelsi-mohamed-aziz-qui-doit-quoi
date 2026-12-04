package com.trabelsi.quidoitquoi.dto;

import com.trabelsi.quidoitquoi.modele.RoleUtilisateur;
import io.swagger.v3.oas.annotations.media.Schema;

public record UtilisateurReponse(
        @Schema(description = "Adresse courriel du compte.", example = "camille@example.test")
        String email,
        @Schema(description = "Rôle attribué au compte.", example = "UTILISATEUR")
        RoleUtilisateur role) {
}
