package com.trabelsi.quidoitquoi.service;

import com.trabelsi.quidoitquoi.exception.ServiceCourrielIndisponibleException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class ServiceCourriel {

    private static final Logger LOGGER = LoggerFactory.getLogger(ServiceCourriel.class);

    private final ObjectProvider<JavaMailSender> expediteur;
    private final String hoteSmtp;
    private final String adresseExpediteur;
    private final String urlPublique;

    public ServiceCourriel(
            ObjectProvider<JavaMailSender> expediteur,
            @Value("${spring.mail.host:}") String hoteSmtp,
            @Value("${app.courriel.expediteur:}") String adresseExpediteur,
            @Value("${app.courriel.base-url:http://localhost:4200}") String urlPublique) {
        this.expediteur = expediteur;
        this.hoteSmtp = hoteSmtp;
        this.adresseExpediteur = adresseExpediteur;
        this.urlPublique = urlPublique.replaceAll("/+$", "");
    }

    public void envoyerVerification(String email, String jeton) {
        String lien = urlPublique + "/verification-courriel?jeton=" + jeton;
        envoyer(
                email,
                "Vérifiez votre adresse courriel",
                "Pour vérifier votre adresse courriel, ouvrez ce lien dans les 24 heures :\n"
                        + lien
                        + "\n\nSi vous n'êtes pas à l'origine de cette demande, ignorez ce message.");
    }

    public void envoyerReinitialisation(String email, String jeton) {
        String lien = urlPublique + "/reinitialiser-mot-de-passe?jeton=" + jeton;
        envoyer(
                email,
                "Réinitialisez votre mot de passe",
                "Pour choisir un nouveau mot de passe, ouvrez ce lien dans les 30 minutes :\n"
                        + lien
                        + "\n\nSi vous n'êtes pas à l'origine de cette demande, ignorez ce message.");
    }

    public void envoyerInvitationGroupe(
            String email, String nomUtilisateur, String nomGroupe, String jeton) {
        String lien = urlPublique + "/invitations/acceptation?jeton=" + jeton;
        String nomGroupeNettoye = nomGroupe.replaceAll("[\\r\\n]+", " ").trim();
        envoyer(
                email,
                "Invitation à rejoindre un groupe",
                "Bonjour " + nomUtilisateur + ",\n\n"
                        + "Vous êtes invité à rejoindre le groupe « " + nomGroupeNettoye + " » "
                        + "dans Qui Doit Quoi.\n"
                        + "Connectez-vous au compte concerné puis ouvrez ce lien dans les 7 jours :\n"
                        + lien
                        + "\n\nSi vous n'êtes pas à l'origine de cette demande, ignorez ce message.");
    }

    public void verifierConfiguration() {
        if (hoteSmtp.isBlank() || adresseExpediteur.isBlank() || expediteur.getIfAvailable() == null) {
            throw new ServiceCourrielIndisponibleException(
                    "L'envoi de courriels n'est pas configuré. Configurez les paramètres SMTP.");
        }
    }

    private void envoyer(String destinataire, String sujet, String contenu) {
        verifierConfiguration();
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(adresseExpediteur);
        message.setTo(destinataire);
        message.setSubject(sujet);
        message.setText(contenu);

        try {
            expediteur.getObject().send(message);
        } catch (MailException exception) {
            LOGGER.error("Échec d'envoi d'un courriel transactionnel.", exception);
            throw new ServiceCourrielIndisponibleException(
                    "Le courriel n'a pas pu être envoyé. Réessayez plus tard.", exception);
        }
    }
}
