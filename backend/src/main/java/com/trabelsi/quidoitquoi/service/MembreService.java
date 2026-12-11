package com.trabelsi.quidoitquoi.service;

import com.trabelsi.quidoitquoi.depot.DepenseDepot;
import com.trabelsi.quidoitquoi.depot.MembreDepot;
import com.trabelsi.quidoitquoi.dto.MembreReponse;
import com.trabelsi.quidoitquoi.dto.MembreRequete;
import com.trabelsi.quidoitquoi.exception.ConflitMetierException;
import com.trabelsi.quidoitquoi.exception.RessourceIntrouvableException;
import com.trabelsi.quidoitquoi.modele.Groupe;
import com.trabelsi.quidoitquoi.modele.Membre;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MembreService {

    private final MembreDepot membreDepot;
    private final DepenseDepot depenseDepot;
    private final AccesGroupeService accesGroupeService;

    public MembreService(
            MembreDepot membreDepot,
            DepenseDepot depenseDepot,
            AccesGroupeService accesGroupeService) {
        this.membreDepot = membreDepot;
        this.depenseDepot = depenseDepot;
        this.accesGroupeService = accesGroupeService;
    }

    @Transactional(readOnly = true)
    public List<MembreReponse> lister(Long groupeId) {
        List<Membre> membres;
        if (groupeId == null) {
            List<Long> groupesIds = accesGroupeService.listerGroupesAccessibles().stream()
                    .map(Groupe::getId)
                    .toList();
            membres = groupesIds.isEmpty()
                    ? List.of()
                    : membreDepot.findAllByGroupe_IdInOrderByIdAsc(groupesIds);
        } else {
            accesGroupeService.trouverGroupeAccessible(groupeId);
            membres = membreDepot.findByGroupe_IdOrderByIdAsc(groupeId);
        }
        return membres.stream().map(this::convertir).toList();
    }

    @Transactional(readOnly = true)
    public MembreReponse obtenir(Long id) {
        return convertir(trouverMembre(id));
    }

    public MembreReponse creer(MembreRequete requete) {
        Groupe groupe = accesGroupeService.trouverGroupeProprietaire(requete.groupeId());
        Membre membre = new Membre(requete.nom().trim(), requete.email().trim(), groupe);
        return convertir(membreDepot.save(membre));
    }

    public MembreReponse modifier(Long id, MembreRequete requete) {
        Membre membre = trouverMembre(id);
        Groupe nouveauGroupe = accesGroupeService.trouverGroupeProprietaire(requete.groupeId());
        accesGroupeService.trouverGroupeProprietaire(membre.getGroupe().getId());
        if (!membre.getGroupe().getId().equals(nouveauGroupe.getId())
                && (depenseDepot.existsByPayeur_Id(id) || depenseDepot.existsByParticipants_Id(id))) {
            throw new ConflitMetierException(
                    "Le groupe de ce membre ne peut pas être modifié, car il est associé à une dépense.");
        }
        if (membre.getUtilisateur() != null
                && !membre.getUtilisateur().getEmail().equalsIgnoreCase(requete.email().trim())) {
            throw new ConflitMetierException(
                    "Le courriel d'un membre lié à un compte ne peut pas être modifié ici.");
        }
        membre.setNom(requete.nom().trim());
        membre.setEmail(requete.email().trim());
        membre.setGroupe(nouveauGroupe);
        return convertir(membreDepot.save(membre));
    }

    public void supprimer(Long id) {
        Membre membre = trouverMembre(id);
        accesGroupeService.trouverGroupeProprietaire(membre.getGroupe().getId());
        if (depenseDepot.existsByPayeur_Id(id) || depenseDepot.existsByParticipants_Id(id)) {
            throw new ConflitMetierException(
                    "Ce membre ne peut pas être supprimé, car il est associé à une dépense.");
        }
        membreDepot.delete(membre);
    }

    private Membre trouverMembre(Long id) {
        Membre membre = membreDepot.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Le membre demandé n'existe pas."));
        accesGroupeService.trouverGroupeAccessible(membre.getGroupe().getId());
        return membre;
    }

    private MembreReponse convertir(Membre membre) {
        return new MembreReponse(
                membre.getId(),
                membre.getNom(),
                membre.getEmail(),
                membre.getGroupe().getId(),
                membre.getUtilisateur() != null);
    }
}
