package com.trabelsi.quidoitquoi.controleur;

import com.trabelsi.quidoitquoi.dto.GroupeReponse;
import com.trabelsi.quidoitquoi.dto.GroupeRequete;
import com.trabelsi.quidoitquoi.dto.SoldeReponse;
import com.trabelsi.quidoitquoi.service.GroupeService;
import com.trabelsi.quidoitquoi.service.SoldeService;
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
public class GroupeControleur {

    private final GroupeService groupeService;
    private final SoldeService soldeService;

    public GroupeControleur(GroupeService groupeService, SoldeService soldeService) {
        this.groupeService = groupeService;
        this.soldeService = soldeService;
    }

    @GetMapping
    public List<GroupeReponse> lister() {
        return groupeService.lister();
    }

    @GetMapping("/{id}")
    public GroupeReponse obtenir(@PathVariable Long id) {
        return groupeService.obtenir(id);
    }

    @GetMapping("/{id}/soldes")
    public List<SoldeReponse> calculerSoldes(@PathVariable Long id) {
        return soldeService.calculerSoldes(id);
    }

    @PostMapping
    public ResponseEntity<GroupeReponse> creer(@Valid @RequestBody GroupeRequete requete) {
        GroupeReponse groupe = groupeService.creer(requete);
        URI emplacement = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(groupe.id())
                .toUri();
        return ResponseEntity.created(emplacement).body(groupe);
    }

    @PutMapping("/{id}")
    public GroupeReponse modifier(@PathVariable Long id, @Valid @RequestBody GroupeRequete requete) {
        return groupeService.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        groupeService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
