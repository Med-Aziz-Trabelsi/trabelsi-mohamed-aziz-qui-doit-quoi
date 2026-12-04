package com.trabelsi.quidoitquoi.controleur;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class AuthentificationApiTests {

    private static final String MOT_DE_PASSE = "MotDePasseExemple2026!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void protegeLesRoutesPriveesEtLaisseLaSanteEtLaDocumentationPubliques() throws Exception {
        mockMvc.perform(get("/api/groupes"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.statut").value(401))
                .andExpect(jsonPath("$.chemin").value("/api/groupes"));
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());
    }

    @Test
    void inscritEtConnecteUnUtilisateurSansAutoriserLeChoixDuRole() throws Exception {
        String email = nouvelEmail();
        MvcResult inscription = mockMvc.perform(post("/api/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "email", email,
                                "motDePasse", MOT_DE_PASSE,
                                "role", "ADMIN"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.expireDans").value(3600))
                .andExpect(jsonPath("$.utilisateur.email").value(email))
                .andExpect(jsonPath("$.utilisateur.role").value("UTILISATEUR"))
                .andReturn();

        String jeton = lireObjet(inscription).path("jeton").asText();
        mockMvc.perform(get("/api/groupes")
                        .header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(post("/api/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "motDePasse", MOT_DE_PASSE))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.utilisateur.role").value("UTILISATEUR"));

        mockMvc.perform(post("/api/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "motDePasse", "MauvaisMotDePasse2026!"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(
                        "L'adresse courriel ou le mot de passe est incorrect."));
    }

    @Test
    void refuseLesCourrielsDejaUtilisesEtLesInscriptionInvalides() throws Exception {
        String email = nouvelEmail();
        String requete = json(Map.of("email", email, "motDePasse", MOT_DE_PASSE));
        mockMvc.perform(post("/api/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requete))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requete))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statut").value(409));
        mockMvc.perform(post("/api/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", "courriel-invalide", "motDePasse", "tropCourt"))))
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
                        .content(json(Map.of("email", email, "motDePasse", MOT_DE_PASSE))))
                .andExpect(status().isCreated())
                .andReturn();
        return lireObjet(resultat).path("jeton").asText();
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

    private String json(Object valeur) throws Exception {
        return objectMapper.writeValueAsString(valeur);
    }

    private JsonNode lireObjet(MvcResult resultat) throws Exception {
        return objectMapper.readTree(resultat.getResponse().getContentAsString());
    }
}
