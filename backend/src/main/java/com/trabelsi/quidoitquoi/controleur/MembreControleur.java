package com.trabelsi.quidoitquoi.controleur;

import com.trabelsi.quidoitquoi.dto.MembreReponse;
import com.trabelsi.quidoitquoi.dto.MembreRequete;
import com.trabelsi.quidoitquoi.exception.ErreurReponse;
import com.trabelsi.quidoitquoi.service.MembreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/membres")
@Tag(name = "Membres", description = "Consultation et gestion des membres des groupes.")
@SecurityRequirement(name = "bearerAuth")
public class MembreControleur {

    private final MembreService membreService;

    public MembreControleur(MembreService membreService) {
        this.membreService = membreService;
    }

    @GetMapping
    @Operation(summary = "Lister les membres", description = "Retourne les membres, avec un filtre facultatif par groupe.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Liste des membres.",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = MembreReponse.class)))),
        @ApiResponse(responseCode = "400", description = "L'identifiant du groupe est invalide.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public List<MembreReponse> lister(
            @Parameter(name = "groupeId", description = "Filtre facultatif par identifiant de groupe.", example = "1")
            @RequestParam(required = false) Long groupeId) {
        return membreService.lister(groupeId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un membre", description = "Retourne les détails du membre demandé.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Membre trouvé.",
                content = @Content(schema = @Schema(implementation = MembreReponse.class))),
        @ApiResponse(responseCode = "400", description = "L'identifiant du membre est invalide.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "404", description = "Le membre n'existe pas.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public MembreReponse obtenir(
            @Parameter(name = "id", description = "Identifiant du membre.", example = "2", required = true)
            @PathVariable Long id) {
        return membreService.obtenir(id);
    }

    @PostMapping
    @Operation(summary = "Ajouter un membre", description = "Ajoute un membre au groupe indiqué.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Membre créé.",
                content = @Content(schema = @Schema(implementation = MembreReponse.class))),
        @ApiResponse(responseCode = "400", description = "L'identifiant du groupe ou les données du membre sont invalides.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "404", description = "Le groupe n'existe pas.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public ResponseEntity<MembreReponse> creer(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Nom, adresse courriel et identifiant du groupe.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = MembreRequete.class)))
            @Valid @RequestBody MembreRequete requete) {
        MembreReponse membre = membreService.creer(requete);
        URI emplacement = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(membre.id())
                .toUri();
        return ResponseEntity.created(emplacement).body(membre);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un membre",
            description = "Met à jour les informations du membre et son groupe si aucune dépense ne le référence.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Membre modifié.",
                content = @Content(schema = @Schema(implementation = MembreReponse.class))),
        @ApiResponse(responseCode = "400", description = "L'identifiant du membre, l'identifiant du groupe ou les données du membre sont invalides.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "404", description = "Le membre ou le groupe n'existe pas.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "409", description = "Le membre est associé à une dépense et ne peut pas changer de groupe.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public MembreReponse modifier(
            @Parameter(name = "id", description = "Identifiant du membre à modifier.", example = "2", required = true)
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Nouvelles informations du membre.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = MembreRequete.class)))
            @Valid @RequestBody MembreRequete requete) {
        return membreService.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un membre", description = "Supprime un membre non référencé par une dépense.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Membre supprimé."),
        @ApiResponse(responseCode = "400", description = "L'identifiant du membre est invalide.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "404", description = "Le membre n'existe pas.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "409", description = "Le membre est référencé par une dépense.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public ResponseEntity<Void> supprimer(
            @Parameter(name = "id", description = "Identifiant du membre à supprimer.", example = "2", required = true)
            @PathVariable Long id) {
        membreService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
