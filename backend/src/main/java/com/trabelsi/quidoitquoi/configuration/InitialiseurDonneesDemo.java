package com.trabelsi.quidoitquoi.configuration;

import com.trabelsi.quidoitquoi.depot.DepenseDepot;
import com.trabelsi.quidoitquoi.depot.GroupeDepot;
import com.trabelsi.quidoitquoi.depot.MembreDepot;
import com.trabelsi.quidoitquoi.depot.UtilisateurDepot;
import com.trabelsi.quidoitquoi.modele.Depense;
import com.trabelsi.quidoitquoi.modele.Groupe;
import com.trabelsi.quidoitquoi.modele.Membre;
import com.trabelsi.quidoitquoi.modele.RoleUtilisateur;
import com.trabelsi.quidoitquoi.modele.Utilisateur;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class InitialiseurDonneesDemo implements ApplicationRunner {

    private final GroupeDepot groupeDepot;
    private final MembreDepot membreDepot;
    private final DepenseDepot depenseDepot;
    private final UtilisateurDepot utilisateurDepot;
    private final PasswordEncoder passwordEncoder;
    private final String emailAdministrateur;
    private final String motDePasseAdministrateur;

    public InitialiseurDonneesDemo(
            GroupeDepot groupeDepot,
            MembreDepot membreDepot,
            DepenseDepot depenseDepot,
            UtilisateurDepot utilisateurDepot,
            PasswordEncoder passwordEncoder,
            @Value("${app.auth.admin.email}") String emailAdministrateur,
            @Value("${app.auth.admin.password}") String motDePasseAdministrateur) {
        this.groupeDepot = groupeDepot;
        this.membreDepot = membreDepot;
        this.depenseDepot = depenseDepot;
        this.utilisateurDepot = utilisateurDepot;
        this.passwordEncoder = passwordEncoder;
        this.emailAdministrateur = emailAdministrateur;
        this.motDePasseAdministrateur = motDePasseAdministrateur;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        Utilisateur administrateur = provisionnerAdministrateur();
        List<Groupe> groupesSansProprietaire =
                groupeDepot.findAllByProprietaireIsNull(Sort.unsorted());
        groupesSansProprietaire.forEach(groupe -> groupe.setProprietaire(administrateur));
        groupeDepot.saveAll(groupesSansProprietaire);

        if (groupeDepot.count() > 0) {
            return;
        }

        Groupe groupe = groupeDepot.save(new Groupe(
                "Week-end à la mer",
                "Dépenses partagées du week-end",
                "EUR",
                administrateur));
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

    private Utilisateur provisionnerAdministrateur() {
        String emailNormalise = emailAdministrateur.trim().toLowerCase(Locale.ROOT);
        if (emailNormalise.isBlank()) {
            throw new IllegalStateException("APP_ADMIN_EMAIL doit être renseignée.");
        }
        if (motDePasseAdministrateur.length() < 12) {
            throw new IllegalStateException("APP_ADMIN_PASSWORD doit comporter au moins 12 caractères.");
        }
        if (motDePasseAdministrateur.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException(
                    "APP_ADMIN_PASSWORD ne peut pas dépasser 72 octets UTF-8.");
        }
        Utilisateur administrateur = utilisateurDepot.findByEmailIgnoreCase(emailNormalise)
                .orElseGet(() -> utilisateurDepot.save(new Utilisateur(
                        emailNormalise,
                        passwordEncoder.encode(motDePasseAdministrateur),
                        RoleUtilisateur.ADMIN)));
        if (administrateur.getRole() != RoleUtilisateur.ADMIN) {
            throw new IllegalStateException(
                    "L'adresse APP_ADMIN_EMAIL est déjà associée à un compte non administrateur.");
        }
        return administrateur;
    }
}
