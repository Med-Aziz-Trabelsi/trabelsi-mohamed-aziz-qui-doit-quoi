package com.trabelsi.quidoitquoi.controleur;

import com.trabelsi.quidoitquoi.dto.AuthentificationReponse;
import com.trabelsi.quidoitquoi.dto.ConnexionRequete;
import com.trabelsi.quidoitquoi.dto.InscriptionRequete;
import com.trabelsi.quidoitquoi.exception.ErreurReponse;
import com.trabelsi.quidoitquoi.service.AuthentificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification", description = "Inscription et ouverture de session par jeton JWT.")
public class AuthentificationControleur {

    private final AuthentificationService authentificationService;

    public AuthentificationControleur(AuthentificationService authentificationService) {
        this.authentificationService = authentificationService;
    }

    @PostMapping("/inscription")
    @Operation(summary = "Inscrire un compte", description = "Crée un compte utilisateur et retourne un jeton JWT.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Compte créé et authentifié.",
                content = @Content(schema = @Schema(implementation = AuthentificationReponse.class))),
        @ApiResponse(responseCode = "400", description = "Les données d'inscription sont invalides.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "409", description = "L'adresse courriel est déjà utilisée.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public ResponseEntity<AuthentificationReponse> inscrire(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Adresse courriel et mot de passe du nouveau compte.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = InscriptionRequete.class)))
            @Valid @RequestBody InscriptionRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authentificationService.inscrire(requete));
    }

    @PostMapping("/connexion")
    @Operation(summary = "Ouvrir une session", description = "Vérifie les identifiants et retourne un jeton JWT.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Authentification réussie.",
                content = @Content(schema = @Schema(implementation = AuthentificationReponse.class))),
        @ApiResponse(responseCode = "400", description = "Les identifiants sont invalides.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "401", description = "L'adresse courriel ou le mot de passe est incorrect.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public AuthentificationReponse connecter(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Adresse courriel et mot de passe du compte.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = ConnexionRequete.class)))
            @Valid @RequestBody ConnexionRequete requete) {
        return authentificationService.connecter(requete);
    }
}
