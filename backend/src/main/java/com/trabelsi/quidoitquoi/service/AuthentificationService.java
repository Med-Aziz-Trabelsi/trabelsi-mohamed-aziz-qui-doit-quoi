package com.trabelsi.quidoitquoi.service;

import com.trabelsi.quidoitquoi.depot.UtilisateurDepot;
import com.trabelsi.quidoitquoi.dto.AuthentificationReponse;
import com.trabelsi.quidoitquoi.dto.ChangementMotDePasseRequete;
import com.trabelsi.quidoitquoi.dto.ConnexionRequete;
import com.trabelsi.quidoitquoi.dto.CourrielRequete;
import com.trabelsi.quidoitquoi.dto.InscriptionRequete;
import com.trabelsi.quidoitquoi.dto.MessageReponse;
import com.trabelsi.quidoitquoi.dto.NomUtilisateurRequete;
import com.trabelsi.quidoitquoi.dto.ReinitialisationMotDePasseRequete;
import com.trabelsi.quidoitquoi.dto.UtilisateurReponse;
import com.trabelsi.quidoitquoi.dto.VerificationCourrielRequete;
import com.trabelsi.quidoitquoi.exception.ConflitMetierException;
import com.trabelsi.quidoitquoi.exception.IdentifiantsInvalidesException;
import com.trabelsi.quidoitquoi.exception.RequeteInvalideException;
import com.trabelsi.quidoitquoi.modele.JetonCompte;
import com.trabelsi.quidoitquoi.modele.RoleUtilisateur;
import com.trabelsi.quidoitquoi.modele.TypeJetonCompte;
import com.trabelsi.quidoitquoi.modele.Utilisateur;
import com.trabelsi.quidoitquoi.utilitaire.ValidateurMotDePasse;
import java.time.Instant;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthentificationService {

    private final UtilisateurDepot utilisateurDepot;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final ServiceCourriel serviceCourriel;
    private final ServiceJetonCompte serviceJetonCompte;
    private final long expirationSecondes;

    public AuthentificationService(
            UtilisateurDepot utilisateurDepot,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder,
            ServiceCourriel serviceCourriel,
            ServiceJetonCompte serviceJetonCompte,
            @Value("${app.jwt.expiration-seconds}") long expirationSecondes) {
        this.utilisateurDepot = utilisateurDepot;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.serviceCourriel = serviceCourriel;
        this.serviceJetonCompte = serviceJetonCompte;
        if (expirationSecondes <= 0) {
            throw new IllegalStateException("APP_JWT_EXPIRATION_SECONDS doit être strictement positif.");
        }
        this.expirationSecondes = expirationSecondes;
    }

    @Transactional
    public MessageReponse inscrire(InscriptionRequete requete) {
        String email = normaliserEmail(requete.email());
        String nomUtilisateur = normaliserNomUtilisateur(requete.nomUtilisateur());
        if (utilisateurDepot.existsByEmailIgnoreCase(email)) {
            throw new ConflitMetierException("Un compte utilise déjà cette adresse courriel.");
        }
        verifierNomUtilisateurDisponible(nomUtilisateur);
        ValidateurMotDePasse.verifierLongueurOctets(requete.motDePasse());

        Utilisateur utilisateur;
        try {
            utilisateur = utilisateurDepot.saveAndFlush(new Utilisateur(
                    email,
                    nomUtilisateur,
                    passwordEncoder.encode(requete.motDePasse()),
                    RoleUtilisateur.UTILISATEUR,
                    false));
        } catch (DataIntegrityViolationException exception) {
            throw new ConflitMetierException(
                    "Cette adresse courriel ou ce nom d'utilisateur est déjà utilisé.");
        }
        String jeton = serviceJetonCompte.creerJeton(
                utilisateur, TypeJetonCompte.VERIFICATION_COURRIEL, Duration.ofHours(24));
        serviceCourriel.envoyerVerification(email, jeton);
        return new MessageReponse("Un lien de vérification a été envoyé à cette adresse courriel.");
    }

    @Transactional
    public UtilisateurReponse mettreAJourNomUtilisateur(String email, NomUtilisateurRequete requete) {
        Utilisateur utilisateur = utilisateurDepot.findByEmailIgnoreCase(normaliserEmail(email))
                .orElseThrow(() -> new AccessDeniedException("Le compte authentifié n'existe plus."));
        String nomUtilisateur = normaliserNomUtilisateur(requete.nomUtilisateur());
        if (!Objects.equals(utilisateur.getNomUtilisateur(), nomUtilisateur)) {
            verifierNomUtilisateurDisponible(nomUtilisateur);
            utilisateur.setNomUtilisateur(nomUtilisateur);
            try {
                utilisateurDepot.saveAndFlush(utilisateur);
            } catch (DataIntegrityViolationException exception) {
                throw new ConflitMetierException("Ce nom d'utilisateur est déjà utilisé.");
            }
        }
        return convertir(utilisateur);
    }

    @Transactional(readOnly = true)
    public AuthentificationReponse connecter(ConnexionRequete requete) {
        ValidateurMotDePasse.verifierLongueurOctets(requete.motDePasse());
        Utilisateur utilisateur = utilisateurDepot.findByEmailIgnoreCase(normaliserEmail(requete.email()))
                .orElseThrow(IdentifiantsInvalidesException::new);
        if (!utilisateur.isCourrielVerifie()
                || !passwordEncoder.matches(requete.motDePasse(), utilisateur.getMotDePasse())) {
            throw new IdentifiantsInvalidesException();
        }
        return creerJeton(utilisateur);
    }

    @Transactional
    public void changerMotDePasse(String email, ChangementMotDePasseRequete requete) {
        ValidateurMotDePasse.verifierLongueurOctets(requete.motDePasseActuel());
        ValidateurMotDePasse.verifierLongueurOctets(requete.nouveauMotDePasse());

        Utilisateur utilisateur = utilisateurDepot.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new AccessDeniedException("Le compte authentifié n'existe plus."));
        if (!passwordEncoder.matches(requete.motDePasseActuel(), utilisateur.getMotDePasse())) {
            throw new RequeteInvalideException("Le mot de passe actuel est incorrect.");
        }

        utilisateur.mettreAJourMotDePasseHache(passwordEncoder.encode(requete.nouveauMotDePasse()));
        utilisateurDepot.save(utilisateur);
    }

    @Transactional
    public void verifierCourriel(VerificationCourrielRequete requete) {
        JetonCompte jeton = serviceJetonCompte.trouverJetonValide(
                requete.jeton(), TypeJetonCompte.VERIFICATION_COURRIEL);
        jeton.getUtilisateur().verifierCourriel();
        jeton.consommer(Instant.now());
    }

    @Transactional
    public MessageReponse renvoyerVerification(CourrielRequete requete) {
        serviceCourriel.verifierConfiguration();
        String email = normaliserEmail(requete.email());
        Utilisateur utilisateur = utilisateurDepot.findByEmailIgnoreCase(email).orElse(null);
        if (utilisateur != null && !utilisateur.isCourrielVerifie()) {
            Instant depuis = Instant.now().minus(Duration.ofMinutes(1));
            if (!serviceJetonCompte.demandeRecente(
                    utilisateur, TypeJetonCompte.VERIFICATION_COURRIEL, depuis)) {
                String jeton = serviceJetonCompte.creerJeton(
                        utilisateur, TypeJetonCompte.VERIFICATION_COURRIEL, Duration.ofHours(24));
                serviceCourriel.envoyerVerification(email, jeton);
            }
        }
        return new MessageReponse(
                "Si le compte peut être vérifié, un courriel contenant un lien sera envoyé.");
    }

    @Transactional
    public MessageReponse demanderReinitialisation(CourrielRequete requete) {
        serviceCourriel.verifierConfiguration();
        String email = normaliserEmail(requete.email());
        Utilisateur utilisateur = utilisateurDepot.findByEmailIgnoreCase(email).orElse(null);
        if (utilisateur != null && utilisateur.isCourrielVerifie()) {
            Instant depuis = Instant.now().minus(Duration.ofMinutes(1));
            if (!serviceJetonCompte.demandeRecente(
                    utilisateur, TypeJetonCompte.REINITIALISATION_MOT_DE_PASSE, depuis)) {
                String jeton = serviceJetonCompte.creerJeton(
                        utilisateur, TypeJetonCompte.REINITIALISATION_MOT_DE_PASSE, Duration.ofMinutes(30));
                serviceCourriel.envoyerReinitialisation(email, jeton);
            }
        }
        return new MessageReponse(
                "Si un compte existe pour cette adresse, un courriel de réinitialisation sera envoyé.");
    }

    @Transactional
    public void reinitialiserMotDePasse(ReinitialisationMotDePasseRequete requete) {
        ValidateurMotDePasse.verifierLongueurOctets(requete.nouveauMotDePasse());
        JetonCompte jeton = serviceJetonCompte.trouverJetonValide(
                requete.jeton(), TypeJetonCompte.REINITIALISATION_MOT_DE_PASSE);
        Utilisateur utilisateur = jeton.getUtilisateur();
        utilisateur.mettreAJourMotDePasseHache(passwordEncoder.encode(requete.nouveauMotDePasse()));
        jeton.consommer(Instant.now());
        serviceJetonCompte.invaliderJetonsUtilisateur(utilisateur.getId());
    }

    private AuthentificationReponse creerJeton(Utilisateur utilisateur) {
        Instant maintenant = Instant.now();
        Instant expiration = maintenant.plusSeconds(expirationSecondes);
        JwtClaimsSet revendications = JwtClaimsSet.builder()
                .issuer("qui-doit-quoi")
                .issuedAt(maintenant)
                .expiresAt(expiration)
                .subject(utilisateur.getEmail())
                .claim("roles", List.of(utilisateur.getRole().name()))
                .build();
        JwsHeader entete = JwsHeader.with(MacAlgorithm.HS256).build();
        String jeton = jwtEncoder.encode(JwtEncoderParameters.from(entete, revendications)).getTokenValue();
        return new AuthentificationReponse(
                jeton,
                "Bearer",
                expirationSecondes,
                convertir(utilisateur));
    }

    private UtilisateurReponse convertir(Utilisateur utilisateur) {
        return new UtilisateurReponse(
                utilisateur.getEmail(),
                utilisateur.getNomUtilisateur(),
                utilisateur.getRole());
    }

    private void verifierNomUtilisateurDisponible(String nomUtilisateur) {
        if (utilisateurDepot.existsByNomUtilisateurIgnoreCase(nomUtilisateur)) {
            throw new ConflitMetierException("Ce nom d'utilisateur est déjà utilisé.");
        }
    }

    private String normaliserEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normaliserNomUtilisateur(String nomUtilisateur) {
        return nomUtilisateur.trim().toLowerCase(Locale.ROOT);
    }

}
