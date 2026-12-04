package com.trabelsi.quidoitquoi.controleur;

import com.trabelsi.quidoitquoi.dto.MembreReponse;
import com.trabelsi.quidoitquoi.dto.MembreRequete;
import com.trabelsi.quidoitquoi.service.MembreService;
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
public class MembreControleur {

    private final MembreService membreService;

    public MembreControleur(MembreService membreService) {
        this.membreService = membreService;
    }

    @GetMapping
    public List<MembreReponse> lister(@RequestParam(required = false) Long groupeId) {
        return membreService.lister(groupeId);
    }

    @GetMapping("/{id}")
    public MembreReponse obtenir(@PathVariable Long id) {
        return membreService.obtenir(id);
    }

    @PostMapping
    public ResponseEntity<MembreReponse> creer(@Valid @RequestBody MembreRequete requete) {
        MembreReponse membre = membreService.creer(requete);
        URI emplacement = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(membre.id())
                .toUri();
        return ResponseEntity.created(emplacement).body(membre);
    }

    @PutMapping("/{id}")
    public MembreReponse modifier(@PathVariable Long id, @Valid @RequestBody MembreRequete requete) {
        return membreService.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        membreService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
