package com.trabelsi.quidoitquoi.service;

import com.trabelsi.quidoitquoi.depot.DepenseDepot;
import com.trabelsi.quidoitquoi.depot.MembreDepot;
import com.trabelsi.quidoitquoi.dto.SoldeReponse;
import com.trabelsi.quidoitquoi.modele.Depense;
import com.trabelsi.quidoitquoi.modele.Groupe;
import com.trabelsi.quidoitquoi.modele.Membre;
import com.trabelsi.quidoitquoi.utilitaire.DeviseUtilitaire;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SoldeService {

    private final DepenseDepot depenseDepot;
    private final MembreDepot membreDepot;
    private final AccesGroupeService accesGroupeService;

    public SoldeService(
            DepenseDepot depenseDepot,
            MembreDepot membreDepot,
            AccesGroupeService accesGroupeService) {
        this.depenseDepot = depenseDepot;
        this.membreDepot = membreDepot;
        this.accesGroupeService = accesGroupeService;
    }

    public List<SoldeReponse> calculerSoldes(Long groupeId) {
        Groupe groupe = accesGroupeService.trouverGroupeAccessible(groupeId);
        int precisionDevise = DeviseUtilitaire.nombreDecimales(groupe.getDevise());

        List<Membre> membres = membreDepot.findByGroupe_IdOrderByIdAsc(groupeId);
        Map<Long, Long> soldesUnitesMineures = new HashMap<>();
        membres.forEach(membre -> soldesUnitesMineures.put(membre.getId(), 0L));

        List<Depense> depenses = depenseDepot.findByGroupe_IdOrderByDateDescIdDesc(groupeId);
        for (Depense depense : depenses) {
            long montantUnitesMineures = depense.getMontant()
                    .movePointRight(precisionDevise)
                    .longValueExact();
            List<Membre> participants = depense.getParticipants().stream()
                    .sorted(Comparator.comparing(Membre::getId))
                    .toList();
            long partBase = montantUnitesMineures / participants.size();
            long reste = montantUnitesMineures % participants.size();

            Long payeurId = depense.getPayeur().getId();
            soldesUnitesMineures.compute(
                    payeurId, (id, solde) -> Math.addExact(solde, montantUnitesMineures));

            for (int index = 0; index < participants.size(); index++) {
                Membre participant = participants.get(index);
                long part = partBase + (index < reste ? 1 : 0);
                soldesUnitesMineures.compute(
                        participant.getId(),
                        (id, solde) -> Math.subtractExact(solde, part));
            }
        }

        return membres.stream()
                .map(membre -> new SoldeReponse(
                        membre.getId(),
                        membre.getNom(),
                        BigDecimal.valueOf(soldesUnitesMineures.get(membre.getId()), precisionDevise)))
                .toList();
    }
}
