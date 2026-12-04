package com.trabelsi.quidoitquoi.service;

import com.trabelsi.quidoitquoi.depot.DepenseDepot;
import com.trabelsi.quidoitquoi.depot.GroupeDepot;
import com.trabelsi.quidoitquoi.depot.MembreDepot;
import com.trabelsi.quidoitquoi.dto.MembreReponse;
import com.trabelsi.quidoitquoi.dto.MembreRequete;
import com.trabelsi.quidoitquoi.exception.ConflitMetierException;
import com.trabelsi.quidoitquoi.exception.RessourceIntrouvableException;
import com.trabelsi.quidoitquoi.modele.Groupe;
import com.trabelsi.quidoitquoi.modele.Membre;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MembreService {

    private final MembreDepot membreDepot;
    private final GroupeDepot groupeDepot;
    private final DepenseDepot depenseDepot;

    public MembreService(MembreDepot membreDepot, GroupeDepot groupeDepot, DepenseDepot depenseDepot) {
        this.membreDepot = membreDepot;
        this.groupeDepot = groupeDepot;
        this.depenseDepot = depenseDepot;
    }

    @Transactional(readOnly = true)
    public List<MembreReponse> lister(Long groupeId) {
        List<Membre> membres = groupeId == null
                ? membreDepot.findAll(Sort.by(Sort.Direction.ASC, "id"))
                : membreDepot.findByGroupe_IdOrderByIdAsc(groupeId);
        return membres.stream().map(this::convertir).toList();
    }

    @Transactional(readOnly = true)
    public MembreReponse obtenir(Long id) {
        return convertir(trouverMembre(id));
    }

    public MembreReponse creer(MembreRequete requete) {
        Groupe groupe = trouverGroupe(requete.groupeId());
        Membre membre = new Membre(requete.nom().trim(), requete.email().trim(), groupe);
        return convertir(membreDepot.save(membre));
    }

    public MembreReponse modifier(Long id, MembreRequete requete) {
        Membre membre = trouverMembre(id);
        Groupe nouveauGroupe = trouverGroupe(requete.groupeId());
        if (!membre.getGroupe().getId().equals(nouveauGroupe.getId())
                && (depenseDepot.existsByPayeur_Id(id) || depenseDepot.existsByParticipants_Id(id))) {
            throw new ConflitMetierException(
                    "Le groupe de ce membre ne peut pas être modifié, car il est associé à une dépense.");
        }
        membre.setNom(requete.nom().trim());
        membre.setEmail(requete.email().trim());
        membre.setGroupe(nouveauGroupe);
        return convertir(membreDepot.save(membre));
    }

    public void supprimer(Long id) {
        Membre membre = trouverMembre(id);
        if (depenseDepot.existsByPayeur_Id(id) || depenseDepot.existsByParticipants_Id(id)) {
            throw new ConflitMetierException(
                    "Ce membre ne peut pas être supprimé, car il est associé à une dépense.");
        }
        membreDepot.delete(membre);
    }

    private Membre trouverMembre(Long id) {
        return membreDepot.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Le membre demandé n'existe pas."));
    }

    private Groupe trouverGroupe(Long id) {
        return groupeDepot.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Le groupe demandé n'existe pas."));
    }

    private MembreReponse convertir(Membre membre) {
        return new MembreReponse(
                membre.getId(), membre.getNom(), membre.getEmail(), membre.getGroupe().getId());
    }
}
