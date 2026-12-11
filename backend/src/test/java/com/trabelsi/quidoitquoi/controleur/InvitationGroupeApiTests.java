package com.trabelsi.quidoitquoi.controleur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.trabelsi.quidoitquoi.depot.InvitationGroupeDepot;
import com.trabelsi.quidoitquoi.depot.MembreDepot;
import com.trabelsi.quidoitquoi.depot.UtilisateurDepot;
import com.trabelsi.quidoitquoi.utilitaire.JetonUtilitaire;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class InvitationGroupeApiTests {

    private static final String MOT_DE_PASSE = "MotDePasseExemple2026!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MembreDepot membreDepot;

    @Autowired
    private UtilisateurDepot utilisateurDepot;

    @Autowired
    private InvitationGroupeDepot invitationGroupeDepot;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private JavaMailSender expediteurCourriel;

    @Test
    void accepteUneInvitationUneSeuleFoisEtAppliqueLesPermissionsCollaborateur() throws Exception {
        Compte proprietaire = creerCompte();
        Compte invite = creerCompte();
        long groupeId = creerGroupe(proprietaire.jeton(), "Groupe partagé");
        long membreId = creerMembre(proprietaire.jeton(), groupeId, invite.email());
        long depenseExistante = creerDepense(proprietaire.jeton(), groupeId, membreId, "Achat initial");

        inviter(proprietaire.jeton(), groupeId, invite.nomUtilisateur())
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").value("Une invitation a été envoyée à ce compte."));
        String jetonInvitation = extraireJetonCourriel(
                invite.email(), "/invitations/acceptation");
        assertTrue(messageInvitationAdresseeA(invite.email()));

        Compte autre = creerCompte();
        mockMvc.perform(post("/api/invitations/acceptation")
                        .header("Authorization", "Bearer " + autre.jeton())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("jeton", jetonInvitation))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/invitations/acceptation")
                        .header("Authorization", "Bearer " + invite.jeton())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("jeton", jetonInvitation))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groupeId").value(groupeId))
                .andExpect(jsonPath("$.groupeNom").value("Groupe partagé"));

        mockMvc.perform(get("/api/groupes/{id}", groupeId)
                        .header("Authorization", "Bearer " + invite.jeton()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.peutAdministrer").value(false));
        mockMvc.perform(get("/api/groupes")
                        .header("Authorization", "Bearer " + invite.jeton()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/api/membres")
                        .param("groupeId", Long.toString(groupeId))
                        .header("Authorization", "Bearer " + invite.jeton()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(membreId))
                .andExpect(jsonPath("$[0].compteLie").value(true));
        mockMvc.perform(get("/api/depenses/{id}", depenseExistante)
                        .header("Authorization", "Bearer " + invite.jeton()))
                .andExpect(status().isOk());

        long nouvelleDepense = creerDepense(invite.jeton(), groupeId, membreId, "Achat collaborateur");
        mockMvc.perform(put("/api/depenses/{id}", depenseExistante)
                        .header("Authorization", "Bearer " + invite.jeton())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requeteDepense(groupeId, membreId, "Achat modifié"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titre").value("Achat modifié"));

        mockMvc.perform(delete("/api/depenses/{id}", nouvelleDepense)
                        .header("Authorization", "Bearer " + invite.jeton()))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/api/groupes/{id}", groupeId)
                        .header("Authorization", "Bearer " + invite.jeton())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nom", "Modification refusée"))))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/membres")
                        .header("Authorization", "Bearer " + invite.jeton())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "nom", "Autre",
                                "email", "autre-" + UUID.randomUUID() + "@exemple.test",
                                "groupeId", groupeId))))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/invitations/acceptation")
                        .header("Authorization", "Bearer " + invite.jeton())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("jeton", jetonInvitation))))
                .andExpect(status().isBadRequest());
        assertEquals(1, membreDepot.findByGroupe_IdAndEmailIgnoreCaseOrderByIdAsc(
                groupeId, invite.email()).size());
    }

    @Test
    void refuseLesComptesInconnusOuNonVerifiesSansCreerDInvitation() throws Exception {
        Compte proprietaire = creerCompte();
        long groupeId = creerGroupe(proprietaire.jeton(), "Groupe privé");
        long nombreInvitations = invitationGroupeDepot.count();

        inviter(proprietaire.jeton(), groupeId, "inconnu-" + UUID.randomUUID().toString().substring(0, 8))
                .andExpect(status().isNotFound());

        String nomNonVerifie = "attente-" + UUID.randomUUID().toString().substring(0, 8);
        String emailNonVerifie = nomNonVerifie + "@exemple.test";
        mockMvc.perform(post("/api/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "email", emailNonVerifie,
                                "nomUtilisateur", nomNonVerifie,
                                "motDePasse", MOT_DE_PASSE))))
                .andExpect(status().isAccepted());
        inviter(proprietaire.jeton(), groupeId, nomNonVerifie)
                .andExpect(status().isNotFound());

        assertEquals(nombreInvitations, invitationGroupeDepot.count());
        assertTrue(utilisateurDepot.findByNomUtilisateurIgnoreCase(nomNonVerifie).isPresent());
    }

    @Test
    void uneNouvelleInvitationInvalideLaPrecedenteEtUnJetonExpireEstRefuse() throws Exception {
        Compte proprietaire = creerCompte();
        Compte invite = creerCompte();
        long groupeId = creerGroupe(proprietaire.jeton(), "Groupe renouvelé");

        inviter(proprietaire.jeton(), groupeId, invite.nomUtilisateur())
                .andExpect(status().isAccepted());
        String ancienJeton = extraireJetonCourriel(invite.email(), "/invitations/acceptation");
        inviter(proprietaire.jeton(), groupeId, invite.nomUtilisateur())
                .andExpect(status().isAccepted());
        String nouveauJeton = dernierJetonCourriel(invite.email(), "/invitations/acceptation");

        mockMvc.perform(post("/api/invitations/acceptation")
                        .header("Authorization", "Bearer " + invite.jeton())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("jeton", ancienJeton))))
                .andExpect(status().isBadRequest());

        jdbcTemplate.update(
                "UPDATE invitations_groupe SET expire_le = ? WHERE empreinte = ?",
                Timestamp.from(Instant.now().minusSeconds(1)),
                JetonUtilitaire.empreinte(nouveauJeton));
        mockMvc.perform(post("/api/invitations/acceptation")
                        .header("Authorization", "Bearer " + invite.jeton())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("jeton", nouveauJeton))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Cette invitation est invalide, expirée ou destinée à un autre compte."));
    }

    @Test
    void refuseUneInvitationQuiCorrespondAPlusieursParticipantsFinanciers() throws Exception {
        Compte proprietaire = creerCompte();
        Compte invite = creerCompte();
        long groupeId = creerGroupe(proprietaire.jeton(), "Groupe ambigu");
        creerMembre(proprietaire.jeton(), groupeId, invite.email());
        creerMembre(proprietaire.jeton(), groupeId, invite.email());

        inviter(proprietaire.jeton(), groupeId, invite.nomUtilisateur())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "Plusieurs participants correspondent à ce compte; le propriétaire doit résoudre le doublon."));
        assertEquals(2, membreDepot.findByGroupe_IdAndEmailIgnoreCaseOrderByIdAsc(
                groupeId, invite.email()).size());
    }

    private Compte creerCompte() throws Exception {
        String nomUtilisateur = "compte-" + UUID.randomUUID().toString().substring(0, 12);
        String email = nomUtilisateur + "@exemple.test";
        mockMvc.perform(post("/api/auth/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "email", email,
                                "nomUtilisateur", nomUtilisateur,
                                "motDePasse", MOT_DE_PASSE))))
                .andExpect(status().isAccepted());

        String jetonVerification = extraireJetonCourriel(email, "/verification-courriel");
        mockMvc.perform(post("/api/auth/verification-courriel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("jeton", jetonVerification))))
                .andExpect(status().isOk());
        MvcResult connexion = mockMvc.perform(post("/api/auth/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("email", email, "motDePasse", MOT_DE_PASSE))))
                .andExpect(status().isOk())
                .andReturn();
        return new Compte(email, nomUtilisateur, lireObjet(connexion).path("jeton").asText());
    }

    private long creerGroupe(String jeton, String nom) throws Exception {
        MvcResult resultat = mockMvc.perform(post("/api/groupes")
                        .header("Authorization", "Bearer " + jeton)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("nom", nom))))
                .andExpect(status().isCreated())
                .andReturn();
        return lireObjet(resultat).path("id").asLong();
    }

    private long creerMembre(String jeton, long groupeId, String email) throws Exception {
        MvcResult resultat = mockMvc.perform(post("/api/membres")
                        .header("Authorization", "Bearer " + jeton)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "nom", "Participant",
                                "email", email,
                                "groupeId", groupeId))))
                .andExpect(status().isCreated())
                .andReturn();
        return lireObjet(resultat).path("id").asLong();
    }

    private long creerDepense(String jeton, long groupeId, long membreId, String titre) throws Exception {
        MvcResult resultat = mockMvc.perform(post("/api/depenses")
                        .header("Authorization", "Bearer " + jeton)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(requeteDepense(groupeId, membreId, titre))))
                .andExpect(status().isCreated())
                .andReturn();
        return lireObjet(resultat).path("id").asLong();
    }

    private Map<String, Object> requeteDepense(long groupeId, long membreId, String titre) {
        return Map.of(
                "titre", titre,
                "montant", new BigDecimal("12.50"),
                "date", "2026-03-10",
                "payeurId", membreId,
                "groupeId", groupeId,
                "participantsIds", List.of(membreId));
    }

    private org.springframework.test.web.servlet.ResultActions inviter(
            String jeton, long groupeId, String nomUtilisateur) throws Exception {
        return mockMvc.perform(post("/api/groupes/{id}/invitations", groupeId)
                .header("Authorization", "Bearer " + jeton)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("nomUtilisateur", nomUtilisateur))));
    }

    private String extraireJetonCourriel(String destinataire, String chemin) {
        ArgumentCaptor<SimpleMailMessage> messages = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(expediteurCourriel, atLeastOnce()).send(messages.capture());
        String prefixe = chemin + "?jeton=";
        return messages.getAllValues().stream()
                .filter(message -> Arrays.asList(message.getTo()).contains(destinataire))
                .map(SimpleMailMessage::getText)
                .filter(contenu -> contenu.contains(prefixe))
                .map(contenu -> contenu.substring(contenu.indexOf(prefixe) + prefixe.length())
                        .split("\\s", 2)[0])
                .findFirst()
                .orElseThrow(() -> new AssertionError("Le courriel attendu n'a pas été envoyé."));
    }

    private String dernierJetonCourriel(String destinataire, String chemin) {
        ArgumentCaptor<SimpleMailMessage> messages = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(expediteurCourriel, atLeastOnce()).send(messages.capture());
        String prefixe = chemin + "?jeton=";
        return messages.getAllValues().stream()
                .filter(message -> Arrays.asList(message.getTo()).contains(destinataire))
                .map(SimpleMailMessage::getText)
                .filter(contenu -> contenu.contains(prefixe))
                .map(contenu -> contenu.substring(contenu.indexOf(prefixe) + prefixe.length())
                        .split("\\s", 2)[0])
                .reduce((premier, dernier) -> dernier)
                .orElseThrow(() -> new AssertionError("Le courriel attendu n'a pas été envoyé."));
    }

    private boolean messageInvitationAdresseeA(String destinataire) {
        ArgumentCaptor<SimpleMailMessage> messages = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(expediteurCourriel, atLeastOnce()).send(messages.capture());
        return messages.getAllValues().stream()
                .anyMatch(message -> Arrays.asList(message.getTo()).contains(destinataire)
                        && message.getText().contains("/invitations/acceptation?jeton="));
    }

    private JsonNode lireObjet(MvcResult resultat) throws Exception {
        return objectMapper.readTree(resultat.getResponse().getContentAsString());
    }

    private String json(Object valeur) throws Exception {
        return objectMapper.writeValueAsString(valeur);
    }

    private record Compte(String email, String nomUtilisateur, String jeton) {
    }
}
