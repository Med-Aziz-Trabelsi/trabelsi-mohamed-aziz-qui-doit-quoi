package com.trabelsi.quidoitquoi.service;

import com.trabelsi.quidoitquoi.depot.GroupeDepot;
import com.trabelsi.quidoitquoi.dto.GroupeReponse;
import com.trabelsi.quidoitquoi.dto.GroupeRequete;
import com.trabelsi.quidoitquoi.exception.RessourceIntrouvableException;
import com.trabelsi.quidoitquoi.modele.Groupe;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class GroupeService {

    private final GroupeDepot groupeDepot;

    public GroupeService(GroupeDepot groupeDepot) {
        this.groupeDepot = groupeDepot;
    }

    @Transactional(readOnly = true)
    public List<GroupeReponse> lister() {
        return groupeDepot.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional(readOnly = true)
    public GroupeReponse obtenir(Long id) {
        return convertir(trouverGroupe(id));
    }

    public GroupeReponse creer(GroupeRequete requete) {
        String devise = requete.devise() == null ? "EUR" : requete.devise();
        Groupe groupe = new Groupe(requete.nom().trim(), requete.description(), devise);
        return convertir(groupeDepot.save(groupe));
    }

    public GroupeReponse modifier(Long id, GroupeRequete requete) {
        Groupe groupe = trouverGroupe(id);
        groupe.setNom(requete.nom().trim());
        groupe.setDescription(requete.description());
        if (requete.devise() != null) {
            groupe.setDevise(requete.devise());
        }
        return convertir(groupeDepot.save(groupe));
    }

    public void supprimer(Long id) {
        groupeDepot.delete(trouverGroupe(id));
    }

    private Groupe trouverGroupe(Long id) {
        return groupeDepot.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Le groupe demandé n'existe pas."));
    }

    private GroupeReponse convertir(Groupe groupe) {
        return new GroupeReponse(
                groupe.getId(),
                groupe.getNom(),
                groupe.getDescription(),
                groupe.getDevise(),
                groupe.getDateCreation());
    }
}
