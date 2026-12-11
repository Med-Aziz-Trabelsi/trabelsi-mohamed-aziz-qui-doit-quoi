package com.trabelsi.quidoitquoi.service;

import com.trabelsi.quidoitquoi.depot.JetonCompteDepot;
import com.trabelsi.quidoitquoi.exception.RequeteInvalideException;
import com.trabelsi.quidoitquoi.modele.JetonCompte;
import com.trabelsi.quidoitquoi.modele.TypeJetonCompte;
import com.trabelsi.quidoitquoi.modele.Utilisateur;
import com.trabelsi.quidoitquoi.utilitaire.JetonUtilitaire;
import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Service;

@Service
public class ServiceJetonCompte {

    private final JetonCompteDepot jetonCompteDepot;

    public ServiceJetonCompte(JetonCompteDepot jetonCompteDepot) {
        this.jetonCompteDepot = jetonCompteDepot;
    }

    public String creerJeton(Utilisateur utilisateur, TypeJetonCompte type, Duration duree) {
        Instant maintenant = Instant.now();
        jetonCompteDepot.deleteAllByUtilisateur_IdAndType(utilisateur.getId(), type);
        jetonCompteDepot.deleteAllByExpireLeBefore(maintenant);

        String jetonBrut = JetonUtilitaire.generer();
        jetonCompteDepot.save(new JetonCompte(
                JetonUtilitaire.empreinte(jetonBrut),
                type,
                utilisateur,
                maintenant,
                maintenant.plus(duree)));
        return jetonBrut;
    }

    public JetonCompte trouverJetonValide(String jetonBrut, TypeJetonCompte type) {
        if (jetonBrut == null || jetonBrut.isBlank()) {
            throw new RequeteInvalideException("Le lien est invalide ou a expiré.");
        }

        JetonCompte jeton = jetonCompteDepot.findByEmpreinteAndType(
                        JetonUtilitaire.empreinte(jetonBrut), type)
                .orElseThrow(() -> new RequeteInvalideException("Le lien est invalide ou a expiré."));
        if (jeton.getConsommeLe() != null || !jeton.getExpireLe().isAfter(Instant.now())) {
            throw new RequeteInvalideException("Le lien est invalide ou a expiré.");
        }
        return jeton;
    }

    public boolean demandeRecente(Utilisateur utilisateur, TypeJetonCompte type, Instant depuis) {
        return jetonCompteDepot.existsByUtilisateur_IdAndTypeAndCreeLeAfter(
                utilisateur.getId(), type, depuis);
    }

    public void invaliderJetonsUtilisateur(Long utilisateurId) {
        jetonCompteDepot.deleteAllByUtilisateur_Id(utilisateurId);
    }

}
