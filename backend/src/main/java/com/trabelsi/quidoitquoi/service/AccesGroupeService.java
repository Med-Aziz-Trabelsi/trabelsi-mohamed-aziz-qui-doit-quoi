package com.trabelsi.quidoitquoi.service;

import com.trabelsi.quidoitquoi.depot.GroupeDepot;
import com.trabelsi.quidoitquoi.depot.UtilisateurDepot;
import com.trabelsi.quidoitquoi.exception.RessourceIntrouvableException;
import com.trabelsi.quidoitquoi.modele.Groupe;
import com.trabelsi.quidoitquoi.modele.Utilisateur;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AccesGroupeService {

    private final GroupeDepot groupeDepot;
    private final UtilisateurDepot utilisateurDepot;

    public AccesGroupeService(GroupeDepot groupeDepot, UtilisateurDepot utilisateurDepot) {
        this.groupeDepot = groupeDepot;
        this.utilisateurDepot = utilisateurDepot;
    }

    public List<Groupe> listerGroupesAccessibles() {
        if (estAdministrateur()) {
            return groupeDepot.findAll(Sort.by(Sort.Direction.ASC, "id"));
        }
        Utilisateur utilisateur = utilisateurCourant();
        return groupeDepot.findAllByProprietaire_EmailIgnoreCaseOrderByIdAsc(utilisateur.getEmail());
    }

    public Groupe trouverGroupeAccessible(Long groupeId) {
        Groupe groupe = groupeDepot.findById(groupeId)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Le groupe demandé n'existe pas."));
        if (estAdministrateur()) {
            return groupe;
        }

        Utilisateur utilisateur = utilisateurCourant();
        if (groupe.getProprietaire() == null
                || !groupe.getProprietaire().getId().equals(utilisateur.getId())) {
            throw new RessourceIntrouvableException("Le groupe demandé n'existe pas.");
        }
        return groupe;
    }

    public Utilisateur utilisateurCourant() {
        String email = emailCourant();
        return utilisateurDepot.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new AccessDeniedException(
                        "Le compte authentifié n'existe plus."));
    }

    public String emailCourant() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new AccessDeniedException("Une authentification est requise.");
        }
        return authentication.getName();
    }

    public boolean estAdministrateur() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authorite -> "ROLE_ADMIN".equals(authorite.getAuthority()));
    }
}
