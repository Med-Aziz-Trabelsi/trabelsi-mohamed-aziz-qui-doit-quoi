package com.trabelsi.quidoitquoi.controleur;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.security.test.context.support.WithMockUser;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin@example.test", roles = "ADMIN")
class GestionDepensesApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void initialiseUnGroupeDeDemonstrationAvecMembresEtDepenses() throws Exception {
        MvcResult resultatGroupes = mockMvc.perform(get("/api/groupes"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode groupes = objectMapper.readTree(resultatGroupes.getResponse().getContentAsString());
        JsonNode groupeDemo = null;
        for (JsonNode groupe : groupes) {
            if ("Week-end à la mer".equals(groupe.path("nom").asText())) {
                groupeDemo = groupe;
                break;
            }
        }

        Assertions.assertNotNull(groupeDemo);
        long groupeId = groupeDemo.get("id").asLong();
        mockMvc.perform(get("/api/membres").param("groupeId", Long.toString(groupeId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
        mockMvc.perform(get("/api/depenses").param("groupeId", Long.toString(groupeId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void exposeLesSoldesEtRetourneDesSoldesNulsSansDepense() throws Exception {
        long groupeId = creerGroupe();
        long premierMembreId = creerMembre(groupeId, "Camille");
        long secondMembreId = creerMembre(groupeId, "Noah");

        mockMvc.perform(get("/api/groupes/{id}/soldes", groupeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].membreId").value(premierMembreId))
                .andExpect(jsonPath("$[0].solde").value(0.0))
                .andExpect(jsonPath("$[1].membreId").value(secondMembreId))
                .andExpect(jsonPath("$[1].solde").value(0.0));

        mockMvc.perform(get("/api/groupes/{id}/soldes", Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statut").value(404));
    }

    @Test
    void gereLeCycleDeVieDUnGroupeEtValideLesDonnees() throws Exception {
        String nom = "Séjour " + UUID.randomUUID();
        MvcResult creation = mockMvc.perform(post("/api/groupes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nom", nom, "description", "Quelques jours", "devise", "EUR"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value(nom))
                .andExpect(jsonPath("$.dateCreation").isNotEmpty())
                .andReturn();

        JsonNode groupe = lireObjet(creation);
        long groupeId = groupe.get("id").asLong();
        org.junit.jupiter.api.Assertions.assertTrue(
                creation.getResponse().getHeader("Location").endsWith("/api/groupes/" + groupeId));

        mockMvc.perform(get("/api/groupes/{id}", groupeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(groupeId));

        mockMvc.perform(put("/api/groupes/{id}", groupeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nom", nom + " modifié", "description", "Mis à jour"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.devise").value("EUR"))
                .andExpect(jsonPath("$.nom").value(nom + " modifié"));

        mockMvc.perform(delete("/api/groupes/{id}", groupeId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/groupes/{id}", groupeId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statut").value(404))
                .andExpect(jsonPath("$.chemin").value("/api/groupes/" + groupeId));

        mockMvc.perform(post("/api/groupes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nom", "  ", "devise", "euro"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void respecteLaPrecisionDuDinarEtRefuseUneDeviseIncompatibleAvecLesDepenses() throws Exception {
        String nom = "Groupe TND " + UUID.randomUUID();
        MvcResult resultatGroupe = mockMvc.perform(post("/api/groupes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nom", nom, "devise", "TND"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.devise").value("TND"))
                .andReturn();
        long groupeId = lireObjet(resultatGroupe).get("id").asLong();

        long payeurId = creerMembre(groupeId, "Alex");
        long participantDeuxId = creerMembre(groupeId, "Camille");
        long participantTroisId = creerMembre(groupeId, "Noah");
        long participantQuatreId = creerMembre(groupeId, "Sam");
        long depenseId = creerDepense(
                groupeId,
                payeurId,
                List.of(participantDeuxId, participantTroisId, participantQuatreId),
                new BigDecimal("10.001"));

        mockMvc.perform(get("/api/depenses/{id}", depenseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.montant").value(10.001));
        mockMvc.perform(get("/api/groupes/{id}/soldes", groupeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].solde").value(10.001))
                .andExpect(jsonPath("$[1].solde").value(-3.334))
                .andExpect(jsonPath("$[2].solde").value(-3.334))
                .andExpect(jsonPath("$[3].solde").value(-3.333));

        mockMvc.perform(put("/api/groupes/{id}", groupeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nom", nom, "devise", "USD"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "La devise choisie ne permet pas de représenter les décimales d'une dépense existante."));

        mockMvc.perform(get("/api/groupes/{id}", groupeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.devise").value("TND"));
    }

    @Test
    void refuseLesMillimesPourUneDeviseQuiNeLesSupportePas() throws Exception {
        long groupeId = creerGroupe();
        long payeurId = creerMembre(groupeId, "Alex");
        long participantId = creerMembre(groupeId, "Noah");

        mockMvc.perform(post("/api/depenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(depenseRequete(
                                groupeId, payeurId, List.of(participantId), "1.001"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Le montant ne peut pas comporter plus de 2 décimales pour la devise USD."));
    }

    @Test
    void creeEtFiltreLesMembresEtLesDepensesDuGroupe() throws Exception {
        long groupeId = creerGroupe();
        long payeurId = creerMembre(groupeId, "Camille");
        long participantId = creerMembre(groupeId, "Noah");

        long depenseId = creerDepense(
                groupeId, payeurId, List.of(payeurId, participantId), new BigDecimal("24.50"));

        mockMvc.perform(get("/api/membres").param("groupeId", Long.toString(groupeId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
        mockMvc.perform(put("/api/membres/{id}", participantId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "nom", "Noah modifié",
                                "email", "noah-modifie-" + UUID.randomUUID() + "@exemple.test",
                                "groupeId", groupeId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Noah modifié"));
        mockMvc.perform(get("/api/depenses").param("groupeId", Long.toString(groupeId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(depenseId))
                .andExpect(jsonPath("$[0].montant").value(24.50))
                .andExpect(jsonPath("$[0].participantsIds.length()").value(2));
        mockMvc.perform(get("/api/depenses/{id}", depenseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.payeurId").value(payeurId));

        mockMvc.perform(put("/api/depenses/{id}", depenseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(depenseRequete(
                                groupeId, payeurId, List.of(participantId), "31.00"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.montant").value(31.00))
                .andExpect(jsonPath("$.participantsIds.length()").value(1));

        mockMvc.perform(delete("/api/depenses/{id}", depenseId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/depenses/{id}", depenseId))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/membres/{id}", participantId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/membres/{id}", participantId))
                .andExpect(status().isNotFound());
    }

    @Test
    void refuseLesMembresAssociesAuxDepensesEtLesParticipantsHorsGroupe() throws Exception {
        long groupeId = creerGroupe();
        long autreGroupeId = creerGroupe();
        long payeurId = creerMembre(groupeId, "Ari");
        long participantId = creerMembre(groupeId, "Lou");
        long membreExterneId = creerMembre(autreGroupeId, "Max");

        mockMvc.perform(post("/api/depenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(depenseRequete(
                                groupeId, payeurId, List.of(participantId, membreExterneId), "18.00"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Tous les participants doivent appartenir au groupe de la dépense."));

        long depenseId = creerDepense(groupeId, payeurId, List.of(participantId), new BigDecimal("18.00"));
        mockMvc.perform(delete("/api/membres/{id}", participantId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statut").value(409));
        mockMvc.perform(delete("/api/membres/{id}", payeurId))
                .andExpect(status().isConflict());
        mockMvc.perform(put("/api/membres/{id}", participantId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "nom", "Lou",
                                "email", "lou-modifie-" + UUID.randomUUID() + "@exemple.test",
                                "groupeId", autreGroupeId))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "Le groupe de ce membre ne peut pas être modifié, car il est associé à une dépense."));
        mockMvc.perform(get("/api/depenses/{id}", depenseId))
                .andExpect(status().isOk());
    }

    @Test
    void supprimeUnGroupeAvecSesMembresEtSesDepenses() throws Exception {
        long groupeId = creerGroupe();
        long payeurId = creerMembre(groupeId, "Eli");
        long participantId = creerMembre(groupeId, "Sam");
        long depenseId = creerDepense(
                groupeId, payeurId, List.of(payeurId, participantId), new BigDecimal("42.00"));

        mockMvc.perform(delete("/api/groupes/{id}", groupeId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/groupes/{id}", groupeId))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/membres/{id}", payeurId))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/depenses/{id}", depenseId))
                .andExpect(status().isNotFound());
    }

    @Test
    void refuseUnMontantAvecPlusDeDeuxDecimalesEtLesParticipantsDupliques() throws Exception {
        long groupeId = creerGroupe();
        long membreId = creerMembre(groupeId, "Alex");

        mockMvc.perform(post("/api/depenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(depenseRequete(groupeId, membreId, List.of(membreId), "12.345"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());

        mockMvc.perform(post("/api/depenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(depenseRequete(
                                groupeId, membreId, List.of(membreId, membreId), "12.34"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Un membre ne peut apparaître qu'une seule fois parmi les participants."));
    }

    private long creerGroupe() throws Exception {
        String nom = "Groupe " + UUID.randomUUID();
        MvcResult resultat = mockMvc.perform(post("/api/groupes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nom", nom))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.devise").value("USD"))
                .andReturn();
        return lireObjet(resultat).get("id").asLong();
    }

    private long creerMembre(long groupeId, String nom) throws Exception {
        String courriel = nom.toLowerCase() + "-" + UUID.randomUUID() + "@exemple.test";
        MvcResult resultat = mockMvc.perform(post("/api/membres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nom", nom, "email", courriel, "groupeId", groupeId))))
                .andExpect(status().isCreated())
                .andReturn();
        return lireObjet(resultat).get("id").asLong();
    }

    private long creerDepense(
            long groupeId, long payeurId, List<Long> participantsIds, BigDecimal montant) throws Exception {
        MvcResult resultat = mockMvc.perform(post("/api/depenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(depenseRequete(
                                groupeId, payeurId, participantsIds, montant.toPlainString()))))
                .andExpect(status().isCreated())
                .andReturn();
        return lireObjet(resultat).get("id").asLong();
    }

    private Map<String, Object> depenseRequete(
            long groupeId, long payeurId, List<Long> participantsIds, String montant) {
        return Map.of(
                "titre", "Repas",
                "montant", new BigDecimal(montant),
                "date", LocalDate.now().toString(),
                "payeurId", payeurId,
                "groupeId", groupeId,
                "participantsIds", participantsIds);
    }

    private String json(Object valeur) throws Exception {
        return objectMapper.writeValueAsString(valeur);
    }

    private JsonNode lireObjet(MvcResult resultat) throws Exception {
        return objectMapper.readTree(resultat.getResponse().getContentAsString());
    }
}
