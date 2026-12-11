package com.trabelsi.quidoitquoi.service;

import com.trabelsi.quidoitquoi.depot.DepenseDepot;
import com.trabelsi.quidoitquoi.depot.MembreDepot;
import com.trabelsi.quidoitquoi.dto.DepenseReponse;
import com.trabelsi.quidoitquoi.dto.DepenseRequete;
import com.trabelsi.quidoitquoi.exception.RequeteInvalideException;
import com.trabelsi.quidoitquoi.exception.RessourceIntrouvableException;
import com.trabelsi.quidoitquoi.modele.Depense;
import com.trabelsi.quidoitquoi.modele.Groupe;
import com.trabelsi.quidoitquoi.modele.Membre;
import com.trabelsi.quidoitquoi.utilitaire.DeviseUtilitaire;
import java.util.HashSet;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DepenseService {

    private final DepenseDepot depenseDepot;
    private final MembreDepot membreDepot;
    private final AccesGroupeService accesGroupeService;

    public DepenseService(
            DepenseDepot depenseDepot,
            MembreDepot membreDepot,
            AccesGroupeService accesGroupeService) {
        this.depenseDepot = depenseDepot;
        this.membreDepot = membreDepot;
        this.accesGroupeService = accesGroupeService;
    }

    @Transactional(readOnly = true)
    public List<DepenseReponse> lister(Long groupeId) {
        List<Depense> depenses;
        if (groupeId == null) {
            List<Long> groupesIds = accesGroupeService.listerGroupesAccessibles().stream()
                    .map(Groupe::getId)
                    .toList();
            depenses = groupesIds.isEmpty()
                    ? List.of()
                    : depenseDepot.findAllByGroupe_IdInOrderByDateDescIdDesc(groupesIds);
        } else {
            accesGroupeService.trouverGroupeAccessible(groupeId);
            depenses = depenseDepot.findByGroupe_IdOrderByDateDescIdDesc(groupeId);
        }
        return depenses.stream().map(this::convertir).toList();
    }

    @Transactional(readOnly = true)
    public DepenseReponse obtenir(Long id) {
        return convertir(trouverDepense(id));
    }

    public DepenseReponse creer(DepenseRequete requete) {
        Groupe groupe = accesGroupeService.trouverGroupeAccessible(requete.groupeId());
        verifierPrecisionMontant(requete, groupe);
        Membre payeur = trouverMembre(requete.payeurId());
        List<Membre> participants = trouverParticipants(requete.participantsIds());
        verifierAppartenance(groupe, payeur, participants);

        Depense depense = new Depense(
                requete.titre().trim(),
                requete.montant(),
                requete.date(),
                payeur,
                groupe,
                participants);
        return convertir(depenseDepot.save(depense));
    }

    public DepenseReponse modifier(Long id, DepenseRequete requete) {
        Depense depense = trouverDepense(id);
        Groupe groupe = accesGroupeService.trouverGroupeAccessible(requete.groupeId());
        verifierPrecisionMontant(requete, groupe);
        Membre payeur = trouverMembre(requete.payeurId());
        List<Membre> participants = trouverParticipants(requete.participantsIds());
        verifierAppartenance(groupe, payeur, participants);

        depense.setTitre(requete.titre().trim());
        depense.setMontant(requete.montant());
        depense.setDate(requete.date());
        depense.setGroupe(groupe);
        depense.setPayeur(payeur);
        depense.setParticipants(participants);
        return convertir(depenseDepot.save(depense));
    }

    public void supprimer(Long id) {
        Depense depense = trouverDepense(id);
        accesGroupeService.trouverGroupeProprietaire(depense.getGroupe().getId());
        depenseDepot.delete(depense);
    }

    private Depense trouverDepense(Long id) {
        Depense depense = depenseDepot.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "La dépense demandée n'existe pas."));
        accesGroupeService.trouverGroupeAccessible(depense.getGroupe().getId());
        return depense;
    }

    private Membre trouverMembre(Long id) {
        Membre membre = membreDepot.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Le membre demandé n'existe pas."));
        accesGroupeService.trouverGroupeAccessible(membre.getGroupe().getId());
        return membre;
    }

    private List<Membre> trouverParticipants(List<Long> participantsIds) {
        if (participantsIds == null || participantsIds.isEmpty()) {
            throw new RequeteInvalideException(
                    "La dépense doit avoir au moins un participant.");
        }
        if (new HashSet<>(participantsIds).size() != participantsIds.size()) {
            throw new RequeteInvalideException(
                    "Un membre ne peut apparaître qu'une seule fois parmi les participants.");
        }
        List<Membre> participants = membreDepot.findAllById(participantsIds);
        if (participants.size() != participantsIds.size()) {
            throw new RessourceIntrouvableException(
                    "Un ou plusieurs participants demandés n'existent pas.");
        }
        participants.forEach(membre ->
                accesGroupeService.trouverGroupeAccessible(membre.getGroupe().getId()));
        return participants;
    }

    private void verifierAppartenance(Groupe groupe, Membre payeur, List<Membre> participants) {
        if (!groupe.getId().equals(payeur.getGroupe().getId())) {
            throw new RequeteInvalideException(
                    "Le payeur doit appartenir au groupe de la dépense.");
        }
        boolean participantHorsGroupe = participants.stream()
                .anyMatch(membre -> !groupe.getId().equals(membre.getGroupe().getId()));
        if (participantHorsGroupe) {
            throw new RequeteInvalideException(
                    "Tous les participants doivent appartenir au groupe de la dépense.");
        }
    }

    private void verifierPrecisionMontant(DepenseRequete requete, Groupe groupe) {
        int precision = DeviseUtilitaire.nombreDecimales(groupe.getDevise());
        if (requete.montant().stripTrailingZeros().scale() > precision) {
            throw new RequeteInvalideException(
                    "Le montant ne peut pas comporter plus de " + precision
                            + " décimales pour la devise " + groupe.getDevise() + ".");
        }
    }

    private DepenseReponse convertir(Depense depense) {
        return new DepenseReponse(
                depense.getId(),
                depense.getTitre(),
                depense.getMontant(),
                depense.getDate(),
                depense.getPayeur().getId(),
                depense.getPayeur().getNom(),
                depense.getGroupe().getId(),
                depense.getParticipants().stream().map(Membre::getId).sorted().toList());
    }
}
