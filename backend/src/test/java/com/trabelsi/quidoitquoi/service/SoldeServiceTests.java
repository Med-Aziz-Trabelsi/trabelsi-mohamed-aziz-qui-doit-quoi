package com.trabelsi.quidoitquoi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.trabelsi.quidoitquoi.depot.DepenseDepot;
import com.trabelsi.quidoitquoi.depot.MembreDepot;
import com.trabelsi.quidoitquoi.dto.SoldeReponse;
import com.trabelsi.quidoitquoi.exception.RessourceIntrouvableException;
import com.trabelsi.quidoitquoi.modele.Depense;
import com.trabelsi.quidoitquoi.modele.Groupe;
import com.trabelsi.quidoitquoi.modele.Membre;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class SoldeServiceTests {

    private final DepenseDepot depenseDepot = mock(DepenseDepot.class);
    private final MembreDepot membreDepot = mock(MembreDepot.class);
    private final AccesGroupeService accesGroupeService = mock(AccesGroupeService.class);
    private final SoldeService soldeService =
            new SoldeService(depenseDepot, membreDepot, accesGroupeService);

    @Test
    void repartitLesCentimesRestantsSelonLesIdentifiantsEtEquilibreLesSoldes() {
        Long groupeId = 12L;
        Membre payeur = membre(1L, "Alex");
        Membre participantDeux = membre(2L, "Camille");
        Membre participantTrois = membre(3L, "Noah");
        Membre participantQuatre = membre(4L, "Sam");
        Depense depense = mock(Depense.class);

        when(accesGroupeService.trouverGroupeAccessible(groupeId)).thenReturn(groupe("USD"));
        when(membreDepot.findByGroupe_IdOrderByIdAsc(groupeId))
                .thenReturn(List.of(payeur, participantDeux, participantTrois, participantQuatre));
        when(depenseDepot.findByGroupe_IdOrderByDateDescIdDesc(groupeId)).thenReturn(List.of(depense));
        when(depense.getMontant()).thenReturn(new BigDecimal("10.00"));
        when(depense.getPayeur()).thenReturn(payeur);
        when(depense.getParticipants()).thenReturn(List.of(participantQuatre, participantDeux, participantTrois));

        List<SoldeReponse> soldes = soldeService.calculerSoldes(groupeId);

        assertEquals(List.of(
                new SoldeReponse(1L, "Alex", new BigDecimal("10.00")),
                new SoldeReponse(2L, "Camille", new BigDecimal("-3.34")),
                new SoldeReponse(3L, "Noah", new BigDecimal("-3.33")),
                new SoldeReponse(4L, "Sam", new BigDecimal("-3.33"))), soldes);
        assertEquals(new BigDecimal("0.00"), soldes.stream()
                .map(SoldeReponse::solde)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    @Test
    void retourneDesSoldesNulsPourUnGroupeSansDepense() {
        Long groupeId = 13L;
        Membre premierMembre = membre(5L, "Lina");
        Membre secondMembre = membre(6L, "Yanis");

        when(accesGroupeService.trouverGroupeAccessible(groupeId)).thenReturn(groupe("USD"));
        when(membreDepot.findByGroupe_IdOrderByIdAsc(groupeId))
                .thenReturn(List.of(premierMembre, secondMembre));
        when(depenseDepot.findByGroupe_IdOrderByDateDescIdDesc(groupeId)).thenReturn(List.of());

        assertEquals(List.of(
                new SoldeReponse(5L, "Lina", new BigDecimal("0.00")),
                new SoldeReponse(6L, "Yanis", new BigDecimal("0.00"))),
                soldeService.calculerSoldes(groupeId));
    }

    @Test
    void refuseUnGroupeInexistant() {
        when(accesGroupeService.trouverGroupeAccessible(99L))
                .thenThrow(new RessourceIntrouvableException("Le groupe demandé n'existe pas."));

        assertThrows(RessourceIntrouvableException.class, () -> soldeService.calculerSoldes(99L));
    }

    @Test
    void repartitLesMillimesRestantsPourUnGroupeEnDinarsTunisiens() {
        Long groupeId = 14L;
        Membre payeur = membre(1L, "Alex");
        Membre participantDeux = membre(2L, "Camille");
        Membre participantTrois = membre(3L, "Noah");
        Membre participantQuatre = membre(4L, "Sam");
        Depense depense = mock(Depense.class);

        when(accesGroupeService.trouverGroupeAccessible(groupeId)).thenReturn(groupe("TND"));
        when(membreDepot.findByGroupe_IdOrderByIdAsc(groupeId))
                .thenReturn(List.of(payeur, participantDeux, participantTrois, participantQuatre));
        when(depenseDepot.findByGroupe_IdOrderByDateDescIdDesc(groupeId)).thenReturn(List.of(depense));
        when(depense.getMontant()).thenReturn(new BigDecimal("10.001"));
        when(depense.getPayeur()).thenReturn(payeur);
        when(depense.getParticipants()).thenReturn(List.of(participantQuatre, participantDeux, participantTrois));

        List<SoldeReponse> soldes = soldeService.calculerSoldes(groupeId);

        assertEquals(List.of(
                new SoldeReponse(1L, "Alex", new BigDecimal("10.001")),
                new SoldeReponse(2L, "Camille", new BigDecimal("-3.334")),
                new SoldeReponse(3L, "Noah", new BigDecimal("-3.334")),
                new SoldeReponse(4L, "Sam", new BigDecimal("-3.333"))), soldes);
        assertEquals(BigDecimal.ZERO.setScale(3), soldes.stream()
                .map(SoldeReponse::solde)
                .reduce(BigDecimal.ZERO.setScale(3), BigDecimal::add));
    }

    private Groupe groupe(String devise) {
        return new Groupe("Groupe test", null, devise);
    }

    private Membre membre(Long id, String nom) {
        Membre membre = mock(Membre.class);
        when(membre.getId()).thenReturn(id);
        when(membre.getNom()).thenReturn(nom);
        return membre;
    }
}
