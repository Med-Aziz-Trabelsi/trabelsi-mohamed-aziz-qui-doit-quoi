package com.trabelsi.quidoitquoi.service;

import com.trabelsi.quidoitquoi.depot.GroupeDepot;
import com.trabelsi.quidoitquoi.dto.GroupeReponse;
import com.trabelsi.quidoitquoi.dto.GroupeRequete;
import com.trabelsi.quidoitquoi.modele.Groupe;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class GroupeService {

    private final GroupeDepot groupeDepot;
    private final AccesGroupeService accesGroupeService;

    public GroupeService(
            GroupeDepot groupeDepot,
            AccesGroupeService accesGroupeService) {
        this.groupeDepot = groupeDepot;
        this.accesGroupeService = accesGroupeService;
    }

    @Transactional(readOnly = true)
    public List<GroupeReponse> lister() {
        return accesGroupeService.listerGroupesAccessibles().stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional(readOnly = true)
    public GroupeReponse obtenir(Long id) {
        return convertir(accesGroupeService.trouverGroupeAccessible(id));
    }

    public GroupeReponse creer(GroupeRequete requete) {
        String devise = requete.devise() == null ? "EUR" : requete.devise();
        Groupe groupe = new Groupe(
                requete.nom().trim(),
                requete.description(),
                devise,
                accesGroupeService.utilisateurCourant());
        return convertir(groupeDepot.save(groupe));
    }

    public GroupeReponse modifier(Long id, GroupeRequete requete) {
        Groupe groupe = accesGroupeService.trouverGroupeAccessible(id);
        groupe.setNom(requete.nom().trim());
        groupe.setDescription(requete.description());
        if (requete.devise() != null) {
            groupe.setDevise(requete.devise());
        }
        return convertir(groupeDepot.save(groupe));
    }

    public void supprimer(Long id) {
        groupeDepot.delete(accesGroupeService.trouverGroupeAccessible(id));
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
