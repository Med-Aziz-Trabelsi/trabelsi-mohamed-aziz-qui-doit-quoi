package com.trabelsi.quidoitquoi.modele;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

@Entity
@Table(name = "invitations_groupe", uniqueConstraints = @UniqueConstraint(columnNames = "empreinte"))
public class InvitationGroupe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String empreinte;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "groupe_id", nullable = false)
    private Groupe groupe;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_invite_id", nullable = false)
    private Utilisateur utilisateurInvite;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invite_par_id", nullable = false)
    private Utilisateur invitePar;

    @Column(name = "cree_le", nullable = false)
    private Instant creeLe;

    @Column(name = "expire_le", nullable = false)
    private Instant expireLe;

    @Column(name = "acceptee_le")
    private Instant accepteeLe;

    protected InvitationGroupe() {
    }

    public InvitationGroupe(
            String empreinte,
            Groupe groupe,
            Utilisateur utilisateurInvite,
            Utilisateur invitePar,
            Instant creeLe,
            Instant expireLe) {
        this.empreinte = empreinte;
        this.groupe = groupe;
        this.utilisateurInvite = utilisateurInvite;
        this.invitePar = invitePar;
        this.creeLe = creeLe;
        this.expireLe = expireLe;
    }

    public Long getId() {
        return id;
    }

    public Groupe getGroupe() {
        return groupe;
    }

    public Utilisateur getUtilisateurInvite() {
        return utilisateurInvite;
    }

    public Instant getExpireLe() {
        return expireLe;
    }

    public Instant getAccepteeLe() {
        return accepteeLe;
    }

    public void accepter(Instant instant) {
        accepteeLe = instant;
    }
}
