package com.trabelsi.quidoitquoi.controleur;

import com.trabelsi.quidoitquoi.dto.DepenseReponse;
import com.trabelsi.quidoitquoi.dto.DepenseRequete;
import com.trabelsi.quidoitquoi.service.DepenseService;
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
public class DepenseControleur {

    private final DepenseService depenseService;

    public DepenseControleur(DepenseService depenseService) {
        this.depenseService = depenseService;
    }

    @GetMapping
    public List<DepenseReponse> lister(@RequestParam(required = false) Long groupeId) {
        return depenseService.lister(groupeId);
    }

    @GetMapping("/{id}")
    public DepenseReponse obtenir(@PathVariable Long id) {
        return depenseService.obtenir(id);
    }

    @PostMapping
    public ResponseEntity<DepenseReponse> creer(@Valid @RequestBody DepenseRequete requete) {
        DepenseReponse depense = depenseService.creer(requete);
        URI emplacement = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(depense.id())
                .toUri();
        return ResponseEntity.created(emplacement).body(depense);
    }

    @PutMapping("/{id}")
    public DepenseReponse modifier(@PathVariable Long id, @Valid @RequestBody DepenseRequete requete) {
        return depenseService.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        depenseService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
