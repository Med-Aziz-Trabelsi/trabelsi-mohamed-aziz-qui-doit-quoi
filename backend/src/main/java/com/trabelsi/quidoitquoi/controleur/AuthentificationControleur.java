package com.trabelsi.quidoitquoi.controleur;

import com.trabelsi.quidoitquoi.dto.AuthentificationReponse;
import com.trabelsi.quidoitquoi.dto.ChangementMotDePasseRequete;
import com.trabelsi.quidoitquoi.dto.ConnexionRequete;
import com.trabelsi.quidoitquoi.dto.CourrielRequete;
import com.trabelsi.quidoitquoi.dto.InscriptionRequete;
import com.trabelsi.quidoitquoi.dto.MessageReponse;
import com.trabelsi.quidoitquoi.dto.NomUtilisateurRequete;
import com.trabelsi.quidoitquoi.dto.ReinitialisationMotDePasseRequete;
import com.trabelsi.quidoitquoi.dto.UtilisateurReponse;
import com.trabelsi.quidoitquoi.dto.VerificationCourrielRequete;
import com.trabelsi.quidoitquoi.exception.ErreurReponse;
import com.trabelsi.quidoitquoi.service.AuthentificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification", description = "Inscription, ouverture de session et gestion du mot de passe.")
public class AuthentificationControleur {

    private final AuthentificationService authentificationService;

    public AuthentificationControleur(AuthentificationService authentificationService) {
        this.authentificationService = authentificationService;
    }

    @PostMapping("/inscription")
    @Operation(summary = "Inscrire un compte", description = "Crée un compte en attente de vérification et envoie un lien de confirmation.")
    @ApiResponses({
        @ApiResponse(responseCode = "202", description = "Compte créé; un lien de vérification a été envoyé.",
                content = @Content(schema = @Schema(implementation = MessageReponse.class))),
        @ApiResponse(responseCode = "400", description = "Les données d'inscription sont invalides.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "409", description = "L'adresse courriel est déjà utilisée.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "503", description = "Le service d'envoi de courriels n'est pas disponible.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public ResponseEntity<MessageReponse> inscrire(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Adresse courriel et mot de passe du nouveau compte.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = InscriptionRequete.class)))
            @Valid @RequestBody InscriptionRequete requete) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(authentificationService.inscrire(requete));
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

    @PutMapping("/mot-de-passe")
    @Operation(
            summary = "Changer le mot de passe",
            description = "Vérifie le mot de passe actuel avant de le remplacer. Les jetons JWT déjà émis restent valides jusqu'à leur expiration.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Mot de passe modifié."),
        @ApiResponse(responseCode = "400", description = "Le mot de passe actuel ou le nouveau mot de passe est invalide.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "401", description = "Une authentification est requise ou le jeton est invalide.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public ResponseEntity<Void> changerMotDePasse(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Mot de passe actuel et nouveau mot de passe du compte.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = ChangementMotDePasseRequete.class)))
            @Valid @RequestBody ChangementMotDePasseRequete requete,
            @AuthenticationPrincipal Jwt jeton) {
        authentificationService.changerMotDePasse(jeton.getSubject(), requete);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/profil")
    @Operation(
            summary = "Modifier le nom d'utilisateur",
            description = "Définit ou modifie le nom d'utilisateur unique du compte.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Profil mis à jour.",
                content = @Content(schema = @Schema(implementation = UtilisateurReponse.class))),
        @ApiResponse(responseCode = "400", description = "Le nom d'utilisateur est invalide.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "409", description = "Le nom d'utilisateur est déjà utilisé.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "401", description = "Une authentification est requise.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public UtilisateurReponse mettreAJourProfil(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Nouveau nom d'utilisateur.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = NomUtilisateurRequete.class)))
            @Valid @RequestBody NomUtilisateurRequete requete,
            @AuthenticationPrincipal Jwt jeton) {
        return authentificationService.mettreAJourNomUtilisateur(jeton.getSubject(), requete);
    }

    @PostMapping("/verification-courriel")
    @Operation(summary = "Vérifier une adresse courriel", description = "Valide le jeton à usage unique reçu par courriel.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Adresse courriel vérifiée.",
                content = @Content(schema = @Schema(implementation = MessageReponse.class))),
        @ApiResponse(responseCode = "400", description = "Le lien est invalide, expiré ou déjà utilisé.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public MessageReponse verifierCourriel(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Jeton de vérification reçu dans le courriel.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = VerificationCourrielRequete.class)))
            @Valid @RequestBody VerificationCourrielRequete requete) {
        authentificationService.verifierCourriel(requete);
        return new MessageReponse("Votre adresse courriel est vérifiée. Vous pouvez vous connecter.");
    }

    @PostMapping("/renvoyer-verification")
    @Operation(summary = "Renvoyer le lien de vérification", description = "Demande l'envoi d'un lien si le compte peut être vérifié.")
    @ApiResponses({
        @ApiResponse(responseCode = "202", description = "La demande a été prise en compte.",
                content = @Content(schema = @Schema(implementation = MessageReponse.class))),
        @ApiResponse(responseCode = "400", description = "L'adresse courriel est invalide.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "503", description = "Le service d'envoi de courriels n'est pas disponible.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public ResponseEntity<MessageReponse> renvoyerVerification(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Adresse courriel du compte à vérifier.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = CourrielRequete.class)))
            @Valid @RequestBody CourrielRequete requete) {
        return ResponseEntity.accepted().body(authentificationService.renvoyerVerification(requete));
    }

    @PostMapping("/reinitialisation")
    @Operation(summary = "Demander une réinitialisation", description = "Demande un lien de réinitialisation sans révéler si le compte existe.")
    @ApiResponses({
        @ApiResponse(responseCode = "202", description = "La demande a été prise en compte.",
                content = @Content(schema = @Schema(implementation = MessageReponse.class))),
        @ApiResponse(responseCode = "400", description = "L'adresse courriel est invalide.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "503", description = "Le service d'envoi de courriels n'est pas disponible.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public ResponseEntity<MessageReponse> demanderReinitialisation(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Adresse courriel du compte.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = CourrielRequete.class)))
            @Valid @RequestBody CourrielRequete requete) {
        return ResponseEntity.accepted().body(authentificationService.demanderReinitialisation(requete));
    }

    @PutMapping("/reinitialisation")
    @Operation(summary = "Réinitialiser le mot de passe", description = "Remplace le mot de passe après validation d'un jeton à usage unique.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Mot de passe réinitialisé."),
        @ApiResponse(responseCode = "400", description = "Le lien ou le nouveau mot de passe est invalide.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public ResponseEntity<Void> reinitialiserMotDePasse(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Jeton reçu par courriel et nouveau mot de passe.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = ReinitialisationMotDePasseRequete.class)))
            @Valid @RequestBody ReinitialisationMotDePasseRequete requete) {
        authentificationService.reinitialiserMotDePasse(requete);
        return ResponseEntity.noContent().build();
    }
}
