package com.trabelsi.quidoitquoi.configuration;

import com.trabelsi.quidoitquoi.depot.DepenseDepot;
import com.trabelsi.quidoitquoi.depot.GroupeDepot;
import com.trabelsi.quidoitquoi.depot.MembreDepot;
import com.trabelsi.quidoitquoi.modele.Depense;
import com.trabelsi.quidoitquoi.modele.Groupe;
import com.trabelsi.quidoitquoi.modele.Membre;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class InitialiseurDonneesDemo implements ApplicationRunner {

    private final GroupeDepot groupeDepot;
    private final MembreDepot membreDepot;
    private final DepenseDepot depenseDepot;

    public InitialiseurDonneesDemo(
            GroupeDepot groupeDepot, MembreDepot membreDepot, DepenseDepot depenseDepot) {
        this.groupeDepot = groupeDepot;
        this.membreDepot = membreDepot;
        this.depenseDepot = depenseDepot;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        if (groupeDepot.count() > 0) {
            return;
        }

        Groupe groupe = groupeDepot.save(new Groupe(
                "Week-end à la mer",
                "Dépenses partagées du week-end",
                "EUR"));
        Membre amine = new Membre("Amine", "amine@exemple.test", groupe);
        Membre lina = new Membre("Lina", "lina@exemple.test", groupe);
        Membre sami = new Membre("Sami", "sami@exemple.test", groupe);
        List<Membre> membres = membreDepot.saveAll(List.of(amine, lina, sami));

        depenseDepot.saveAll(List.of(
                new Depense(
                        "Courses",
                        new BigDecimal("45.00"),
                        LocalDate.now().minusDays(2),
                        membres.get(0),
                        groupe,
                        membres),
                new Depense(
                        "Essence",
                        new BigDecimal("36.60"),
                        LocalDate.now().minusDays(1),
                        membres.get(1),
                        groupe,
                        List.of(membres.get(0), membres.get(1), membres.get(2)))));
    }
}
