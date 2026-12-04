package com.trabelsi.quidoitquoi.controleur;

import com.trabelsi.quidoitquoi.dto.GroupeReponse;
import com.trabelsi.quidoitquoi.dto.GroupeRequete;
import com.trabelsi.quidoitquoi.dto.SoldeReponse;
import com.trabelsi.quidoitquoi.exception.ErreurReponse;
import com.trabelsi.quidoitquoi.service.GroupeService;
import com.trabelsi.quidoitquoi.service.SoldeService;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/groupes")
@Tag(name = "Groupes", description = "Consultation et gestion des groupes de dépenses.")
@SecurityRequirement(name = "bearerAuth")
public class GroupeControleur {

    private final GroupeService groupeService;
    private final SoldeService soldeService;

    public GroupeControleur(GroupeService groupeService, SoldeService soldeService) {
        this.groupeService = groupeService;
        this.soldeService = soldeService;
    }

    @GetMapping
    @Operation(summary = "Lister les groupes", description = "Retourne les groupes enregistrés, triés par identifiant.")
    @ApiResponse(responseCode = "200", description = "Liste des groupes.",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = GroupeReponse.class))))
    public List<GroupeReponse> lister() {
        return groupeService.lister();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un groupe", description = "Retourne les détails du groupe demandé.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Groupe trouvé.",
                content = @Content(schema = @Schema(implementation = GroupeReponse.class))),
        @ApiResponse(responseCode = "400", description = "L'identifiant du groupe est invalide.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "404", description = "Le groupe n'existe pas.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public GroupeReponse obtenir(
            @Parameter(name = "id", description = "Identifiant du groupe.", example = "1", required = true)
            @PathVariable Long id) {
        return groupeService.obtenir(id);
    }

    @GetMapping("/{id}/soldes")
    @Operation(summary = "Calculer les soldes d'un groupe",
            description = "Retourne le solde de chaque membre : total payé moins parts dues.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Soldes calculés.",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = SoldeReponse.class)))),
        @ApiResponse(responseCode = "400", description = "L'identifiant du groupe est invalide.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "404", description = "Le groupe n'existe pas.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public List<SoldeReponse> calculerSoldes(
            @Parameter(name = "id", description = "Identifiant du groupe.", example = "1", required = true)
            @PathVariable Long id) {
        return soldeService.calculerSoldes(id);
    }

    @PostMapping
    @Operation(summary = "Créer un groupe", description = "Crée un groupe avec sa devise et sa description facultative.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Groupe créé.",
                content = @Content(schema = @Schema(implementation = GroupeReponse.class))),
        @ApiResponse(responseCode = "400", description = "Les données du groupe sont invalides.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public ResponseEntity<GroupeReponse> creer(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Nom, devise et description facultative du groupe.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = GroupeRequete.class)))
            @Valid @RequestBody GroupeRequete requete) {
        GroupeReponse groupe = groupeService.creer(requete);
        URI emplacement = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(groupe.id())
                .toUri();
        return ResponseEntity.created(emplacement).body(groupe);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un groupe", description = "Remplace les informations modifiables du groupe.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Groupe modifié.",
                content = @Content(schema = @Schema(implementation = GroupeReponse.class))),
        @ApiResponse(responseCode = "400", description = "L'identifiant ou les données du groupe sont invalides.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "404", description = "Le groupe n'existe pas.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public GroupeReponse modifier(
            @Parameter(name = "id", description = "Identifiant du groupe à modifier.", example = "1", required = true)
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Nouvelles informations du groupe.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = GroupeRequete.class)))
            @Valid @RequestBody GroupeRequete requete) {
        return groupeService.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un groupe",
            description = "Supprime le groupe ainsi que les membres et dépenses qui lui appartiennent.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Groupe supprimé."),
        @ApiResponse(responseCode = "400", description = "L'identifiant du groupe est invalide.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "404", description = "Le groupe n'existe pas.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public ResponseEntity<Void> supprimer(
            @Parameter(name = "id", description = "Identifiant du groupe à supprimer.", example = "1", required = true)
            @PathVariable Long id) {
        groupeService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
