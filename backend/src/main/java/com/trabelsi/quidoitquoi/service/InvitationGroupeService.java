package com.trabelsi.quidoitquoi.service;

import com.trabelsi.quidoitquoi.depot.InvitationGroupeDepot;
import com.trabelsi.quidoitquoi.depot.MembreDepot;
import com.trabelsi.quidoitquoi.depot.UtilisateurDepot;
import com.trabelsi.quidoitquoi.dto.AcceptationInvitationReponse;
import com.trabelsi.quidoitquoi.dto.InvitationGroupeRequete;
import com.trabelsi.quidoitquoi.dto.MessageReponse;
import com.trabelsi.quidoitquoi.exception.ConflitMetierException;
import com.trabelsi.quidoitquoi.exception.RequeteInvalideException;
import com.trabelsi.quidoitquoi.exception.RessourceIntrouvableException;
import com.trabelsi.quidoitquoi.modele.Groupe;
import com.trabelsi.quidoitquoi.modele.InvitationGroupe;
import com.trabelsi.quidoitquoi.modele.Membre;
import com.trabelsi.quidoitquoi.modele.Utilisateur;
import com.trabelsi.quidoitquoi.utilitaire.JetonUtilitaire;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InvitationGroupeService {

    private static final Duration DUREE_INVITATION = Duration.ofDays(7);

    private final InvitationGroupeDepot invitationGroupeDepot;
    private final MembreDepot membreDepot;
    private final UtilisateurDepot utilisateurDepot;
    private final AccesGroupeService accesGroupeService;
    private final ServiceCourriel serviceCourriel;

    public InvitationGroupeService(
            InvitationGroupeDepot invitationGroupeDepot,
            MembreDepot membreDepot,
            UtilisateurDepot utilisateurDepot,
            AccesGroupeService accesGroupeService,
            ServiceCourriel serviceCourriel) {
        this.invitationGroupeDepot = invitationGroupeDepot;
        this.membreDepot = membreDepot;
        this.utilisateurDepot = utilisateurDepot;
        this.accesGroupeService = accesGroupeService;
        this.serviceCourriel = serviceCourriel;
    }

    public MessageReponse inviter(Long groupeId, InvitationGroupeRequete requete) {
        Groupe groupe = accesGroupeService.trouverGroupeProprietaire(groupeId);
        String nomUtilisateur = normaliserNomUtilisateur(requete.nomUtilisateur());
        Utilisateur utilisateurInvite = utilisateurDepot.findByNomUtilisateurIgnoreCase(nomUtilisateur)
                .filter(Utilisateur::isCourrielVerifie)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Le compte vérifié demandé n'existe pas."));

        if (groupe.getProprietaire() != null
                && groupe.getProprietaire().getId().equals(utilisateurInvite.getId())) {
            throw new ConflitMetierException("Ce compte est déjà propriétaire du groupe.");
        }
        if (membreDepot.existsByGroupe_IdAndUtilisateur_Id(groupeId, utilisateurInvite.getId())) {
            throw new ConflitMetierException("Ce compte a déjà accès au groupe.");
        }
        verifierCorrespondanceMembreUnique(groupeId, utilisateurInvite.getEmail());

        serviceCourriel.verifierConfiguration();
        Instant maintenant = Instant.now();
        invitationGroupeDepot.deleteAllByGroupe_IdAndUtilisateurInvite_IdAndAccepteeLeIsNull(
                groupeId, utilisateurInvite.getId());

        String jeton = JetonUtilitaire.generer();
        InvitationGroupe invitation = new InvitationGroupe(
                JetonUtilitaire.empreinte(jeton),
                groupe,
                utilisateurInvite,
                accesGroupeService.utilisateurCourant(),
                maintenant,
                maintenant.plus(DUREE_INVITATION));
        groupe.getInvitations().add(invitation);
        invitationGroupeDepot.save(invitation);
        serviceCourriel.envoyerInvitationGroupe(
                utilisateurInvite.getEmail(),
                utilisateurInvite.getNomUtilisateur(),
                groupe.getNom(),
                jeton);
        return new MessageReponse("Une invitation a été envoyée à ce compte.");
    }

    public AcceptationInvitationReponse accepter(String email, String jetonBrut) {
        Utilisateur utilisateur = utilisateurDepot.findByEmailIgnoreCase(normaliserEmail(email))
                .orElseThrow(() -> new RequeteInvalideException(
                        "Cette invitation est invalide, expirée ou destinée à un autre compte."));
        InvitationGroupe invitation = invitationGroupeDepot
                .trouverPourMiseAJour(JetonUtilitaire.empreinte(jetonBrut))
                .orElseThrow(() -> new RequeteInvalideException(
                        "Cette invitation est invalide, expirée ou destinée à un autre compte."));
        Instant maintenant = Instant.now();
        if (!invitation.getUtilisateurInvite().getId().equals(utilisateur.getId())
                || !utilisateur.isCourrielVerifie()
                || invitation.getAccepteeLe() != null
                || !invitation.getExpireLe().isAfter(maintenant)) {
            throw new RequeteInvalideException(
                    "Cette invitation est invalide, expirée ou destinée à un autre compte.");
        }

        Groupe groupe = invitation.getGroupe();
        List<Membre> membresCorrespondants =
                membreDepot.findByGroupe_IdAndEmailIgnoreCaseOrderByIdAsc(
                        groupe.getId(), utilisateur.getEmail());
        if (membresCorrespondants.size() > 1) {
            throw new ConflitMetierException(
                    "Plusieurs participants correspondent à ce compte; le propriétaire doit résoudre le doublon.");
        }

        Membre membre;
        if (membresCorrespondants.isEmpty()) {
            membre = new Membre(
                    utilisateur.getNomUtilisateur(),
                    utilisateur.getEmail(),
                    groupe,
                    utilisateur);
        } else {
            membre = membresCorrespondants.get(0);
            if (membre.getUtilisateur() != null
                    && !membre.getUtilisateur().getId().equals(utilisateur.getId())) {
                throw new ConflitMetierException(
                        "Le participant correspondant est déjà lié à un autre compte.");
            }
            membre.setUtilisateur(utilisateur);
        }

        membreDepot.save(membre);
        invitation.accepter(maintenant);
        return new AcceptationInvitationReponse(groupe.getId(), groupe.getNom());
    }

    private void verifierCorrespondanceMembreUnique(Long groupeId, String email) {
        if (membreDepot.findByGroupe_IdAndEmailIgnoreCaseOrderByIdAsc(groupeId, email).size() > 1) {
            throw new ConflitMetierException(
                    "Plusieurs participants correspondent à ce compte; le propriétaire doit résoudre le doublon.");
        }
    }

    private String normaliserNomUtilisateur(String nomUtilisateur) {
        return nomUtilisateur.trim().toLowerCase(Locale.ROOT);
    }

    private String normaliserEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
