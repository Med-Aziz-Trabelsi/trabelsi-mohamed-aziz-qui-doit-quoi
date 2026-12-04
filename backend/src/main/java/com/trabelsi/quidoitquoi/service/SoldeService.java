package com.trabelsi.quidoitquoi.service;

import com.trabelsi.quidoitquoi.depot.DepenseDepot;
import com.trabelsi.quidoitquoi.depot.GroupeDepot;
import com.trabelsi.quidoitquoi.depot.MembreDepot;
import com.trabelsi.quidoitquoi.dto.SoldeReponse;
import com.trabelsi.quidoitquoi.exception.RessourceIntrouvableException;
import com.trabelsi.quidoitquoi.modele.Depense;
import com.trabelsi.quidoitquoi.modele.Membre;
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
    private final GroupeDepot groupeDepot;
    private final MembreDepot membreDepot;

    public SoldeService(DepenseDepot depenseDepot, GroupeDepot groupeDepot, MembreDepot membreDepot) {
        this.depenseDepot = depenseDepot;
        this.groupeDepot = groupeDepot;
        this.membreDepot = membreDepot;
    }

    public List<SoldeReponse> calculerSoldes(Long groupeId) {
        if (!groupeDepot.existsById(groupeId)) {
            throw new RessourceIntrouvableException("Le groupe demandé n'existe pas.");
        }

        List<Membre> membres = membreDepot.findByGroupe_IdOrderByIdAsc(groupeId);
        Map<Long, Long> soldesCentimes = new HashMap<>();
        membres.forEach(membre -> soldesCentimes.put(membre.getId(), 0L));

        List<Depense> depenses = depenseDepot.findByGroupe_IdOrderByDateDescIdDesc(groupeId);
        for (Depense depense : depenses) {
            long montantCentimes = depense.getMontant().movePointRight(2).longValueExact();
            List<Membre> participants = depense.getParticipants().stream()
                    .sorted(Comparator.comparing(Membre::getId))
                    .toList();
            long partBaseCentimes = montantCentimes / participants.size();
            long resteCentimes = montantCentimes % participants.size();

            Long payeurId = depense.getPayeur().getId();
            soldesCentimes.compute(payeurId, (id, solde) -> Math.addExact(solde, montantCentimes));

            for (int index = 0; index < participants.size(); index++) {
                Membre participant = participants.get(index);
                long partCentimes = partBaseCentimes + (index < resteCentimes ? 1 : 0);
                soldesCentimes.compute(
                        participant.getId(),
                        (id, solde) -> Math.subtractExact(solde, partCentimes));
            }
        }

        return membres.stream()
                .map(membre -> new SoldeReponse(
                        membre.getId(),
                        membre.getNom(),
                        BigDecimal.valueOf(soldesCentimes.get(membre.getId()), 2)))
                .toList();
    }
}
