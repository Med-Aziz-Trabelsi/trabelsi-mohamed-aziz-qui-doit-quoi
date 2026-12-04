package com.trabelsi.quidoitquoi.service;

import com.trabelsi.quidoitquoi.depot.UtilisateurDepot;
import com.trabelsi.quidoitquoi.dto.AuthentificationReponse;
import com.trabelsi.quidoitquoi.dto.ConnexionRequete;
import com.trabelsi.quidoitquoi.dto.InscriptionRequete;
import com.trabelsi.quidoitquoi.dto.UtilisateurReponse;
import com.trabelsi.quidoitquoi.exception.ConflitMetierException;
import com.trabelsi.quidoitquoi.exception.IdentifiantsInvalidesException;
import com.trabelsi.quidoitquoi.exception.RequeteInvalideException;
import com.trabelsi.quidoitquoi.modele.RoleUtilisateur;
import com.trabelsi.quidoitquoi.modele.Utilisateur;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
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
    private final long expirationSecondes;

    public AuthentificationService(
            UtilisateurDepot utilisateurDepot,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder,
            @Value("${app.jwt.expiration-seconds}") long expirationSecondes) {
        this.utilisateurDepot = utilisateurDepot;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        if (expirationSecondes <= 0) {
            throw new IllegalStateException("APP_JWT_EXPIRATION_SECONDS doit être strictement positif.");
        }
        this.expirationSecondes = expirationSecondes;
    }

    @Transactional
    public AuthentificationReponse inscrire(InscriptionRequete requete) {
        String email = normaliserEmail(requete.email());
        if (utilisateurDepot.existsByEmailIgnoreCase(email)) {
            throw new ConflitMetierException("Un compte utilise déjà cette adresse courriel.");
        }
        verifierLongueurOctets(requete.motDePasse());

        Utilisateur utilisateur = utilisateurDepot.save(new Utilisateur(
                email,
                passwordEncoder.encode(requete.motDePasse()),
                RoleUtilisateur.UTILISATEUR));
        return creerJeton(utilisateur);
    }

    @Transactional(readOnly = true)
    public AuthentificationReponse connecter(ConnexionRequete requete) {
        verifierLongueurOctets(requete.motDePasse());
        Utilisateur utilisateur = utilisateurDepot.findByEmailIgnoreCase(normaliserEmail(requete.email()))
                .orElseThrow(IdentifiantsInvalidesException::new);
        if (!passwordEncoder.matches(requete.motDePasse(), utilisateur.getMotDePasse())) {
            throw new IdentifiantsInvalidesException();
        }
        return creerJeton(utilisateur);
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
                new UtilisateurReponse(utilisateur.getEmail(), utilisateur.getRole()));
    }

    private String normaliserEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void verifierLongueurOctets(String motDePasse) {
        if (motDePasse.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new RequeteInvalideException(
                    "Le mot de passe ne peut pas dépasser 72 octets en UTF-8.");
        }
    }
}
