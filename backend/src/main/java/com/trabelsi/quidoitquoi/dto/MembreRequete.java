package com.trabelsi.quidoitquoi.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MembreRequete(
        @NotBlank(message = "Le nom du membre est obligatoire.")
        @Size(max = 100, message = "Le nom du membre ne peut pas dépasser 100 caractères.")
        String nom,
        @NotBlank(message = "L'adresse courriel est obligatoire.")
        @Email(message = "L'adresse courriel n'est pas valide.")
        @Size(max = 254, message = "L'adresse courriel ne peut pas dépasser 254 caractères.")
        String email,
        @NotNull(message = "Le groupe du membre est obligatoire.")
        @Positive(message = "L'identifiant du groupe doit être positif.")
        Long groupeId) {
}
