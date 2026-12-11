package com.trabelsi.quidoitquoi.controleur;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.trabelsi.quidoitquoi.depot.JetonCompteDepot;
import com.trabelsi.quidoitquoi.depot.UtilisateurDepot;
import com.trabelsi.quidoitquoi.modele.JetonCompte;
import com.trabelsi.quidoitquoi.modele.TypeJetonCompte;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;
import java.util.HexFormat;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@AutoConfigureMockMvc
class AuthentificationApiTests {

    private static final String MOT_DE_PASSE = "MotDePasseExemple2026!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UtilisateurDepot utilisateurDepot;

    @Autowired
    private JetonCompteDepot jetonCompteDepot;

    @MockitoBean
    private JavaMailSender expediteurCourriel;

    @Test
    void protegeLesRoutesPriveesEtLaisseLaSanteEtLaDocumentationPubliques() throws Exception {
        mockMvc.perform(get("/api/groupes"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.statut").value(401))
                .andExpect(jsonPath("$.chemin").value("/api/groupes"));
        mockMvc.perform(put("/api/auth/mot-de-passe"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.statut").value(401));
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());
    }

    @Test
    void inscritEtConnecteUnUtilisateurSansAutoriserLeChoixDuRole() throws Exception {
        String email = nouvelEmail();
        String nomUtilisateur = nouvelNomUtilisateur();
        mockMvc.perform(post("/api/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "email", email,
                                "nomUtilisateur", nomUtilisateur,
                                "motDePasse", MOT_DE_PASSE,
                                "role", "ADMIN"))))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").value(
                        "Un lien de vérification a été envoyé à cette adresse courriel."));

        mockMvc.perform(post("/api/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "motDePasse", MOT_DE_PASSE))))
                .andExpect(status().isUnauthorized());

        String jetonCourriel = extraireJetonCourriel(email, "/verification-courriel");
        assertTrue(jetonCompteDepot.findByEmpreinteAndType(
                jetonCourriel, TypeJetonCompte.VERIFICATION_COURRIEL).isEmpty());
        mockMvc.perform(post("/api/auth/verification-courriel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("jeton", jetonCourriel))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(
                        "Votre adresse courriel est vérifiée. Vous pouvez vous connecter."));

        MvcResult connexion = mockMvc.perform(post("/api/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "motDePasse", MOT_DE_PASSE))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.utilisateur.email").value(email))
                .andExpect(jsonPath("$.utilisateur.nomUtilisateur")
                        .value(nomUtilisateur))
                .andExpect(jsonPath("$.utilisateur.role").value("UTILISATEUR"))
                .andReturn();
        String jeton = lireObjet(connexion).path("jeton").asText();
        mockMvc.perform(get("/api/groupes")
                        .header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(post("/api/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "motDePasse", "MauvaisMotDePasse2026!"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(
                        "L'adresse courriel ou le mot de passe est incorrect."));

        mockMvc.perform(post("/api/auth/verification-courriel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("jeton", jetonCourriel))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reinitialiseUnMotDePasseAvecUnJetonUniqueEtNeRevelePasLesComptesAbsents() throws Exception {
        String email = nouvelEmail();
        inscrireEtObtenirJeton(email);

        String messageAttendu = "Si un compte existe pour cette adresse, un courriel de réinitialisation sera envoyé.";
        mockMvc.perform(post("/api/auth/reinitialisation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email))))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").value(messageAttendu));
        mockMvc.perform(post("/api/auth/reinitialisation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", nouvelEmail()))))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").value(messageAttendu));

        String jeton = extraireJetonCourriel(email, "/reinitialiser-mot-de-passe");
        mockMvc.perform(put("/api/auth/reinitialisation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "jeton", jeton,
                                "nouveauMotDePasse", "NouveauMotDePasse2026!"))))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/api/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "motDePasse", MOT_DE_PASSE))))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "motDePasse", "NouveauMotDePasse2026!"))))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/auth/reinitialisation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "jeton", jeton,
                                "nouveauMotDePasse", "AutreNouveauMotDePasse2026!"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void renvoieUnLienDeVerificationSansRevelerSiLeComptePeutEtreVerifie() throws Exception {
        String email = nouvelEmail();
        mockMvc.perform(post("/api/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "email", email,
                                "nomUtilisateur", nouvelNomUtilisateur(),
                                "motDePasse", MOT_DE_PASSE))))
                .andExpect(status().isAccepted());

        String messageAttendu =
                "Si le compte peut être vérifié, un courriel contenant un lien sera envoyé.";
        mockMvc.perform(post("/api/auth/renvoyer-verification")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email))))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").value(messageAttendu));
        mockMvc.perform(post("/api/auth/renvoyer-verification")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", nouvelEmail()))))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").value(messageAttendu));
    }

    @Test
    void refuseUnJetonDeVerificationExpire() throws Exception {
        String email = nouvelEmail();
        mockMvc.perform(post("/api/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "email", email,
                                "nomUtilisateur", nouvelNomUtilisateur(),
                                "motDePasse", MOT_DE_PASSE))))
                .andExpect(status().isAccepted());
        var utilisateur = utilisateurDepot.findByEmailIgnoreCase(email).orElseThrow();
        String jetonExpire = "jeton-verification-expire";
        Instant expiration = Instant.now().minus(1, ChronoUnit.HOURS);
        jetonCompteDepot.save(new JetonCompte(
                empreinte(jetonExpire),
                TypeJetonCompte.VERIFICATION_COURRIEL,
                utilisateur,
                expiration.minus(24, ChronoUnit.HOURS),
                expiration));

        mockMvc.perform(post("/api/auth/verification-courriel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("jeton", jetonExpire))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Le lien est invalide ou a expiré."));
    }

    @Test
    void annuleLaCreationDuCompteSiLeCourrielNePeutPasEtreEnvoye() throws Exception {
        String email = nouvelEmail();
        org.mockito.Mockito.doThrow(new MailSendException("SMTP indisponible"))
                .when(expediteurCourriel)
                .send(any(SimpleMailMessage.class));

        mockMvc.perform(post("/api/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "email", email,
                                "nomUtilisateur", nouvelNomUtilisateur(),
                                "motDePasse", MOT_DE_PASSE))))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value(
                        "Le courriel n'a pas pu être envoyé. Réessayez plus tard."));

        assertTrue(utilisateurDepot.findByEmailIgnoreCase(email).isEmpty());
    }

    @Test
    void changeLeMotDePasseSeulementApresVerificationEtConserveLaSessionCourante() throws Exception {
        String email = nouvelEmail();
        String jeton = inscrireEtObtenirJeton(email);

        mockMvc.perform(put("/api/auth/mot-de-passe")
                        .header("Authorization", "Bearer " + jeton)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "motDePasseActuel", "MotDePasseIncorrect2026!",
                                "nouveauMotDePasse", "NouveauMotDePasse2026!"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Le mot de passe actuel est incorrect."));

        mockMvc.perform(put("/api/auth/mot-de-passe")
                        .header("Authorization", "Bearer " + jeton)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "motDePasseActuel", MOT_DE_PASSE,
                                "nouveauMotDePasse", "TropCourt"))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/auth/mot-de-passe")
                        .header("Authorization", "Bearer " + jeton)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "motDePasseActuel", MOT_DE_PASSE,
                                "nouveauMotDePasse", "é".repeat(37)))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Le mot de passe ne peut pas dépasser 72 octets en UTF-8."));

        mockMvc.perform(put("/api/auth/mot-de-passe")
                        .header("Authorization", "Bearer " + jeton)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "motDePasseActuel", MOT_DE_PASSE,
                                "nouveauMotDePasse", "NouveauMotDePasse2026!"))))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/groupes")
                        .header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "motDePasse", MOT_DE_PASSE))))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "motDePasse", "NouveauMotDePasse2026!"))))
                .andExpect(status().isOk());
    }

    @Test
    void refuseLesCourrielsDejaUtilisesEtLesInscriptionInvalides() throws Exception {
        String email = nouvelEmail();
        String requete = json(Map.of(
                "email", email,
                "nomUtilisateur", nouvelNomUtilisateur(),
                "motDePasse", MOT_DE_PASSE));
        mockMvc.perform(post("/api/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requete))
                .andExpect(status().isAccepted());
        mockMvc.perform(post("/api/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requete))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statut").value(409));
        mockMvc.perform(post("/api/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "email", "courriel-invalide",
                                "nomUtilisateur", "invalide",
                                "motDePasse", "tropCourt"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void normaliseEtRendLesNomsUtilisateurUniquesSansCasse() throws Exception {
        String email = nouvelEmail();
        String jeton = inscrireEtObtenirJeton(email);
        String nomUtilisateur = "Nom-" + UUID.randomUUID().toString().substring(0, 8);

        mockMvc.perform(put("/api/auth/profil")
                        .header("Authorization", "Bearer " + jeton)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nomUtilisateur", nomUtilisateur.toUpperCase()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomUtilisateur")
                        .value(nomUtilisateur.toLowerCase(java.util.Locale.ROOT)));

        mockMvc.perform(post("/api/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "email", nouvelEmail(),
                                "nomUtilisateur", nomUtilisateur.toUpperCase(),
                                "motDePasse", MOT_DE_PASSE))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Ce nom d'utilisateur est déjà utilisé."));

        mockMvc.perform(put("/api/auth/profil")
                        .header("Authorization", "Bearer " + jeton)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nomUtilisateur", "invalide!"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void authentifieLAdministrateurProvisionneEtLuiAccordeLaPorteeGlobale() throws Exception {
        String jetonUtilisateur = inscrireEtObtenirJeton(nouvelEmail());
        long groupeAutreCompte = creerGroupe(jetonUtilisateur);
        MvcResult connexion = mockMvc.perform(post("/api/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "email", "admin@example.test",
                                "motDePasse", "MotDePasseAdminTest2026"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.utilisateur.role").value("ADMIN"))
                .andReturn();
        String jeton = lireObjet(connexion).path("jeton").asText();

        MvcResult groupes = mockMvc.perform(get("/api/groupes")
                        .header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode resultat = lireObjet(groupes);
        assertTrue(resultat.size() >= 1);
        assertTrue(resultat.toString().contains("Week-end à la mer"));
        mockMvc.perform(get("/api/groupes/{id}", groupeAutreCompte)
                        .header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(groupeAutreCompte));
    }

    @Test
    void isoleLesGroupesMembresEtDepensesEntreUtilisateurs() throws Exception {
        String jetonProprietaire = inscrireEtObtenirJeton(nouvelEmail());
        String jetonAutreUtilisateur = inscrireEtObtenirJeton(nouvelEmail());
        long groupeId = creerGroupe(jetonProprietaire);
        long membreId = creerMembre(jetonProprietaire, groupeId);
        long depenseId = creerDepense(jetonProprietaire, groupeId, membreId);

        mockMvc.perform(get("/api/membres")
                        .header("Authorization", "Bearer " + jetonProprietaire))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/depenses")
                        .header("Authorization", "Bearer " + jetonProprietaire))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/groupes")
                        .header("Authorization", "Bearer " + jetonAutreUtilisateur))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/api/groupes/{id}", groupeId)
                        .header("Authorization", "Bearer " + jetonAutreUtilisateur))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/membres/{id}", membreId)
                        .header("Authorization", "Bearer " + jetonAutreUtilisateur))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/depenses/{id}", depenseId)
                        .header("Authorization", "Bearer " + jetonAutreUtilisateur))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/membres")
                        .header("Authorization", "Bearer " + jetonAutreUtilisateur))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/api/depenses")
                        .header("Authorization", "Bearer " + jetonAutreUtilisateur))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    private String inscrireEtObtenirJeton(String email) throws Exception {
        MvcResult resultat = mockMvc.perform(post("/api/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "email", email,
                                "nomUtilisateur", nomUtilisateurPour(email),
                                "motDePasse", MOT_DE_PASSE))))
                .andExpect(status().isAccepted())
                .andReturn();
        String jetonCourriel = extraireJetonCourriel(email, "/verification-courriel");
        mockMvc.perform(post("/api/auth/verification-courriel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("jeton", jetonCourriel))))
                .andExpect(status().isOk());
        MvcResult connexion = mockMvc.perform(post("/api/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "motDePasse", MOT_DE_PASSE))))
                .andExpect(status().isOk())
                .andReturn();
        return lireObjet(connexion).path("jeton").asText();
    }

    private String extraireJetonCourriel(String destinataire, String chemin) {
        ArgumentCaptor<SimpleMailMessage> messages = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(expediteurCourriel, atLeastOnce()).send(messages.capture());
        String prefixe = chemin + "?jeton=";
        return messages.getAllValues().stream()
                .filter(message -> java.util.Arrays.asList(message.getTo()).contains(destinataire))
                .map(SimpleMailMessage::getText)
                .filter(contenu -> contenu.contains(prefixe))
                .map(contenu -> contenu.substring(contenu.indexOf(prefixe) + prefixe.length())
                        .split("\\s", 2)[0])
                .findFirst()
                .orElseThrow(() -> new AssertionError("Le courriel attendu n'a pas été envoyé."));
    }

    private String empreinte(String jeton) throws Exception {
        byte[] empreinte = MessageDigest.getInstance("SHA-256")
                .digest(jeton.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(empreinte);
    }

    private long creerGroupe(String jeton) throws Exception {
        MvcResult resultat = mockMvc.perform(post("/api/groupes")
                        .header("Authorization", "Bearer " + jeton)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nom", "Groupe isolé"))))
                .andExpect(status().isCreated())
                .andReturn();
        return lireObjet(resultat).path("id").asLong();
    }

    private long creerMembre(String jeton, long groupeId) throws Exception {
        MvcResult resultat = mockMvc.perform(post("/api/membres")
                        .header("Authorization", "Bearer " + jeton)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "nom", "Membre",
                                "email", nouvelEmail(),
                                "groupeId", groupeId))))
                .andExpect(status().isCreated())
                .andReturn();
        return lireObjet(resultat).path("id").asLong();
    }

    private long creerDepense(String jeton, long groupeId, long membreId) throws Exception {
        MvcResult resultat = mockMvc.perform(post("/api/depenses")
                        .header("Authorization", "Bearer " + jeton)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "titre", "Repas",
                                "montant", 12.50,
                                "date", "2026-03-10",
                                "payeurId", membreId,
                                "groupeId", groupeId,
                                "participantsIds", java.util.List.of(membreId)))))
                .andExpect(status().isCreated())
                .andReturn();
        return lireObjet(resultat).path("id").asLong();
    }

    private String nouvelEmail() {
        return "utilisateur-" + UUID.randomUUID() + "@exemple.test";
    }

    private String nouvelNomUtilisateur() {
        return "u" + UUID.randomUUID().toString().substring(0, 8);
    }

    private String nomUtilisateurPour(String email) {
        return "u" + UUID.nameUUIDFromBytes(
                email.getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString().substring(0, 8);
    }

    private String json(Object valeur) throws Exception {
        return objectMapper.writeValueAsString(valeur);
    }

    private JsonNode lireObjet(MvcResult resultat) throws Exception {
        return objectMapper.readTree(resultat.getResponse().getContentAsString());
    }
}
