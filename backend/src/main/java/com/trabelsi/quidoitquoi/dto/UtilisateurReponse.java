package com.trabelsi.quidoitquoi.dto;

import com.trabelsi.quidoitquoi.modele.RoleUtilisateur;
import io.swagger.v3.oas.annotations.media.Schema;

public record UtilisateurReponse(
        @Schema(description = "Adresse courriel du compte.", example = "camille@example.test")
        String email,
        @Schema(description = "Nom d'utilisateur unique; nul pour les comptes historiques qui ne l'ont pas encore défini.",
                example = "camille_2026", nullable = true)
        String nomUtilisateur,
        @Schema(description = "Rôle attribué au compte.", example = "UTILISATEUR")
        RoleUtilisateur role) {
}
