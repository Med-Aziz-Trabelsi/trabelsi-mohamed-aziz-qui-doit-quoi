package com.trabelsi.quidoitquoi.controleur;

import com.trabelsi.quidoitquoi.dto.AcceptationInvitationReponse;
import com.trabelsi.quidoitquoi.dto.AcceptationInvitationRequete;
import com.trabelsi.quidoitquoi.dto.InvitationGroupeRequete;
import com.trabelsi.quidoitquoi.dto.MessageReponse;
import com.trabelsi.quidoitquoi.exception.ErreurReponse;
import com.trabelsi.quidoitquoi.service.InvitationGroupeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@Tag(name = "Invitations de groupe", description = "Invitation de comptes existants et acceptation sécurisée.")
@SecurityRequirement(name = "bearerAuth")
public class InvitationGroupeControleur {

    private final InvitationGroupeService invitationGroupeService;

    public InvitationGroupeControleur(InvitationGroupeService invitationGroupeService) {
        this.invitationGroupeService = invitationGroupeService;
    }

    @PostMapping("/groupes/{groupeId}/invitations")
    @Operation(summary = "Inviter un compte dans un groupe",
            description = "Envoie un lien à usage unique au courriel vérifié d'un compte existant.")
    @ApiResponses({
        @ApiResponse(responseCode = "202", description = "Invitation envoyée.",
                content = @Content(schema = @Schema(implementation = MessageReponse.class))),
        @ApiResponse(responseCode = "400", description = "Le nom d'utilisateur est invalide.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "404", description = "Le groupe ou le compte vérifié est introuvable.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "409", description = "Le compte a déjà accès ou les participants sont ambigus.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "503", description = "Le courriel d'invitation n'a pas pu être envoyé.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public ResponseEntity<MessageReponse> inviter(
            @Parameter(description = "Identifiant du groupe à rejoindre.", required = true)
            @PathVariable Long groupeId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Nom d'utilisateur du compte existant à inviter.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = InvitationGroupeRequete.class)))
            @Valid @RequestBody InvitationGroupeRequete requete) {
        return ResponseEntity.accepted().body(invitationGroupeService.inviter(groupeId, requete));
    }

    @PostMapping("/invitations/acceptation")
    @Operation(summary = "Accepter une invitation",
            description = "Lie le compte authentifié au groupe après validation du jeton à usage unique.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Invitation acceptée.",
                content = @Content(schema = @Schema(implementation = AcceptationInvitationReponse.class))),
        @ApiResponse(responseCode = "400", description = "L'invitation est invalide, expirée ou destinée à un autre compte.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "409", description = "Plusieurs participants correspondent au compte.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public AcceptationInvitationReponse accepter(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Jeton d'invitation reçu par courriel.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = AcceptationInvitationRequete.class)))
            @Valid @RequestBody AcceptationInvitationRequete requete,
            @AuthenticationPrincipal Jwt jwt) {
        return invitationGroupeService.accepter(jwt.getSubject(), requete.jeton());
    }
}
