package com.trabelsi.quidoitquoi.controleur;

import com.trabelsi.quidoitquoi.dto.DepenseReponse;
import com.trabelsi.quidoitquoi.dto.DepenseRequete;
import com.trabelsi.quidoitquoi.exception.ErreurReponse;
import com.trabelsi.quidoitquoi.service.DepenseService;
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
@RequestMapping("/api/depenses")
@Tag(name = "Dépenses", description = "Consultation et gestion des dépenses partagées.")
@SecurityRequirement(name = "bearerAuth")
public class DepenseControleur {

    private final DepenseService depenseService;

    public DepenseControleur(DepenseService depenseService) {
        this.depenseService = depenseService;
    }

    @GetMapping
    @Operation(summary = "Lister les dépenses", description = "Retourne les dépenses, avec un filtre facultatif par groupe.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Liste des dépenses.",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = DepenseReponse.class)))),
        @ApiResponse(responseCode = "400", description = "L'identifiant du groupe est invalide.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public List<DepenseReponse> lister(
            @Parameter(name = "groupeId", description = "Filtre facultatif par identifiant de groupe.", example = "1")
            @RequestParam(required = false) Long groupeId) {
        return depenseService.lister(groupeId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter une dépense", description = "Retourne les détails de la dépense demandée.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Dépense trouvée.",
                content = @Content(schema = @Schema(implementation = DepenseReponse.class))),
        @ApiResponse(responseCode = "400", description = "L'identifiant de la dépense est invalide.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "404", description = "La dépense n'existe pas.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public DepenseReponse obtenir(
            @Parameter(name = "id", description = "Identifiant de la dépense.", example = "12", required = true)
            @PathVariable Long id) {
        return depenseService.obtenir(id);
    }

    @PostMapping
    @Operation(summary = "Créer une dépense",
            description = "Enregistre une dépense et ses participants dans le groupe indiqué.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Dépense créée.",
                content = @Content(schema = @Schema(implementation = DepenseReponse.class))),
        @ApiResponse(responseCode = "400", description = "Les identifiants, les données ou l'appartenance des membres sont invalides.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "404", description = "Le groupe, le payeur ou un participant n'existe pas.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public ResponseEntity<DepenseReponse> creer(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Montant, date, payeur, groupe et participants de la dépense.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = DepenseRequete.class)))
            @Valid @RequestBody DepenseRequete requete) {
        DepenseReponse depense = depenseService.creer(requete);
        URI emplacement = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(depense.id())
                .toUri();
        return ResponseEntity.created(emplacement).body(depense);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une dépense",
            description = "Remplace les informations de la dépense et vérifie le groupe de ses membres.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Dépense modifiée.",
                content = @Content(schema = @Schema(implementation = DepenseReponse.class))),
        @ApiResponse(responseCode = "400", description = "L'identifiant de la dépense, les données ou l'appartenance des membres sont invalides.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "404", description = "La dépense, le groupe, le payeur ou un participant n'existe pas.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public DepenseReponse modifier(
            @Parameter(name = "id", description = "Identifiant de la dépense à modifier.", example = "12",
                    required = true)
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Nouvelles informations de la dépense.",
                    required = true,
                    content = @Content(schema = @Schema(implementation = DepenseRequete.class)))
            @Valid @RequestBody DepenseRequete requete) {
        return depenseService.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une dépense", description = "Supprime la dépense demandée.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Dépense supprimée."),
        @ApiResponse(responseCode = "400", description = "L'identifiant de la dépense est invalide.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class))),
        @ApiResponse(responseCode = "404", description = "La dépense n'existe pas.",
                content = @Content(schema = @Schema(implementation = ErreurReponse.class)))
    })
    public ResponseEntity<Void> supprimer(
            @Parameter(name = "id", description = "Identifiant de la dépense à supprimer.", example = "12",
                    required = true)
            @PathVariable Long id) {
        depenseService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
