package com.trabelsi.quidoitquoi.controleur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class DocumentationOpenApiTests {

    private static final Map<String, List<String>> OPERATIONS = Map.ofEntries(
            Map.entry("/api/auth/inscription", List.of("post")),
            Map.entry("/api/auth/connexion", List.of("post")),
            Map.entry("/api/auth/mot-de-passe", List.of("put")),
            Map.entry("/api/auth/profil", List.of("put")),
            Map.entry("/api/auth/verification-courriel", List.of("post")),
            Map.entry("/api/auth/renvoyer-verification", List.of("post")),
            Map.entry("/api/auth/reinitialisation", List.of("post", "put")),
            Map.entry("/api/groupes", List.of("get", "post")),
            Map.entry("/api/groupes/{id}", List.of("get", "put", "delete")),
            Map.entry("/api/groupes/{id}/soldes", List.of("get")),
            Map.entry("/api/groupes/{groupeId}/invitations", List.of("post")),
            Map.entry("/api/invitations/acceptation", List.of("post")),
            Map.entry("/api/membres", List.of("get", "post")),
            Map.entry("/api/membres/{id}", List.of("get", "put", "delete")),
            Map.entry("/api/depenses", List.of("get", "post")),
            Map.entry("/api/depenses/{id}", List.of("get", "put", "delete")));

    private static final List<String> SCHEMAS = List.of(
            "InscriptionRequete",
            "InvitationGroupeRequete",
            "AcceptationInvitationRequete",
            "AcceptationInvitationReponse",
            "ConnexionRequete",
            "ChangementMotDePasseRequete",
            "CourrielRequete",
            "VerificationCourrielRequete",
            "ReinitialisationMotDePasseRequete",
            "MessageReponse",
            "UtilisateurReponse",
            "AuthentificationReponse",
            "GroupeRequete",
            "GroupeReponse",
            "MembreRequete",
            "MembreReponse",
            "DepenseRequete",
            "DepenseReponse",
            "SoldeReponse",
            "ErreurReponse");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void exposeTousLesEndpointsEtChampsDansLeContratOpenApi() throws Exception {
        MvcResult resultat = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode specification = objectMapper.readTree(resultat.getResponse().getContentAsString());
        JsonNode paths = specification.path("paths");

        assertEquals(OPERATIONS.size(), paths.size(), "Le contrat doit couvrir tous les chemins de l'API.");
        assertTrue(paths.has("/api/groupes/{id}/soldes"));
        assertEquals("Qui Doit Quoi", specification.path("info").path("title").asText());
        assertFalse(specification.path("info").path("version").asText().isBlank());
        assertFalse(specification.path("info").path("description").asText().isBlank());
        assertTrue(specification.path("components").path("securitySchemes").has("bearerAuth"));

        OPERATIONS.forEach((chemin, methodes) -> {
            JsonNode operations = paths.path(chemin);
            assertFalse(operations.isMissingNode(), "Chemin OpenAPI manquant : " + chemin);
            methodes.forEach(methode -> verifierOperationDocumentee(operations.path(methode), chemin, methode));
        });

        JsonNode schemas = specification.path("components").path("schemas");
        SCHEMAS.forEach(nom -> verifierChampsDocumentes(schemas.path(nom), nom));
    }

    @Test
    void exposeSwaggerUiSurLeCheminConfigure() throws Exception {
        MvcResult resultat = mockMvc.perform(get("/swagger"))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        String emplacement = resultat.getResponse().getHeader("Location");
        assertNotNull(emplacement);
        assertTrue(emplacement.contains("/swagger-ui/"));
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    private void verifierOperationDocumentee(JsonNode operation, String chemin, String methode) {
        String contexte = methode.toUpperCase() + " " + chemin;
        assertFalse(operation.path("summary").asText().isBlank(), "Résumé manquant : " + contexte);
        assertFalse(operation.path("description").asText().isBlank(), "Description manquante : " + contexte);
        assertTrue(operation.path("tags").size() > 0, "Tag manquant : " + contexte);

        JsonNode responses = operation.path("responses");
        assertTrue(responses.size() > 0, "Réponse documentée manquante : " + contexte);
        responses.fields().forEachRemaining(reponse -> assertFalse(
                reponse.getValue().path("description").asText().isBlank(),
                "Description de réponse manquante : " + contexte + " " + reponse.getKey()));

        boolean entreeValidable = chemin.contains("{id}")
                || "post".equals(methode)
                || "put".equals(methode)
                || (!"/api/groupes".equals(chemin) && "get".equals(methode));
        if (entreeValidable) {
            assertTrue(responses.has("400"), "Réponse HTTP 400 manquante : " + contexte);
        }

        if ("post".equals(methode) || "put".equals(methode)) {
            assertFalse(operation.path("requestBody").path("description").asText().isBlank(),
                    "Description du corps de requête manquante : " + contexte);
        }

        if (chemin.startsWith("/api/auth/")
                && !"/api/auth/mot-de-passe".equals(chemin)
                && !"/api/auth/profil".equals(chemin)) {
            assertFalse(operation.has("security"), "Les routes d'authentification doivent rester publiques.");
        } else {
            assertTrue(operation.path("security").toString().contains("bearerAuth"),
                    "Sécurité Bearer manquante : " + contexte);
        }

        operation.path("parameters").forEach(parametre -> assertFalse(
                parametre.path("description").asText().isBlank(),
                "Description de paramètre manquante : " + contexte));
    }

    private void verifierChampsDocumentes(JsonNode schema, String nom) {
        JsonNode proprietes = schema.path("properties");
        assertFalse(proprietes.isMissingNode(), "Schéma DTO manquant : " + nom);
        proprietes.fields().forEachRemaining(propriete -> {
            JsonNode champ = propriete.getValue();
            assertFalse(champ.path("description").asText().isBlank(),
                    "Description de champ manquante : " + nom + "." + propriete.getKey());
            assertTrue(champ.has("example") || champ.has("$ref"),
                    "Exemple ou référence de champ manquant : " + nom + "." + propriete.getKey());
        });
    }
}
