package com.trabelsi.quidoitquoi.modele;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "jetons_compte", uniqueConstraints = @UniqueConstraint(columnNames = "empreinte"))
public class JetonCompte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String empreinte;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private TypeJetonCompte type;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @Column(name = "cree_le", nullable = false)
    private Instant creeLe;

    @Column(name = "expire_le", nullable = false)
    private Instant expireLe;

    @Column(name = "consomme_le")
    private Instant consommeLe;

    protected JetonCompte() {
    }

    public JetonCompte(
            String empreinte,
            TypeJetonCompte type,
            Utilisateur utilisateur,
            Instant creeLe,
            Instant expireLe) {
        this.empreinte = empreinte;
        this.type = type;
        this.utilisateur = utilisateur;
        this.creeLe = creeLe;
        this.expireLe = expireLe;
    }

    public Long getId() {
        return id;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public Instant getExpireLe() {
        return expireLe;
    }

    public Instant getConsommeLe() {
        return consommeLe;
    }

    public void consommer(Instant instant) {
        consommeLe = instant;
    }
}
