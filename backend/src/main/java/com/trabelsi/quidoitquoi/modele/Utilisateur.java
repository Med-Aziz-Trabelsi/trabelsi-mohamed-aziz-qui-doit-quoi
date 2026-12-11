package com.trabelsi.quidoitquoi.modele;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "utilisateurs", uniqueConstraints = {
    @UniqueConstraint(columnNames = "email"),
    @UniqueConstraint(columnNames = "nom_utilisateur")
})
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(name = "nom_utilisateur", length = 30)
    private String nomUtilisateur;

    @Column(name = "mot_de_passe", nullable = false, length = 60)
    private String motDePasse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RoleUtilisateur role;

    @Column(name = "courriel_verifie", nullable = false, columnDefinition = "boolean default true")
    private boolean courrielVerifie = true;

    protected Utilisateur() {
    }

    public Utilisateur(String email, String motDePasse, RoleUtilisateur role) {
        this(email, null, motDePasse, role, true);
    }

    public Utilisateur(String email, String motDePasse, RoleUtilisateur role, boolean courrielVerifie) {
        this(email, null, motDePasse, role, courrielVerifie);
    }

    public Utilisateur(
            String email,
            String nomUtilisateur,
            String motDePasse,
            RoleUtilisateur role,
            boolean courrielVerifie) {
        this.email = email;
        this.nomUtilisateur = nomUtilisateur;
        this.motDePasse = motDePasse;
        this.role = role;
        this.courrielVerifie = courrielVerifie;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getNomUtilisateur() {
        return nomUtilisateur;
    }

    public void setNomUtilisateur(String nomUtilisateur) {
        this.nomUtilisateur = nomUtilisateur;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void mettreAJourMotDePasseHache(String motDePasseHache) {
        this.motDePasse = motDePasseHache;
    }

    public RoleUtilisateur getRole() {
        return role;
    }

    public boolean isCourrielVerifie() {
        return courrielVerifie;
    }

    public void verifierCourriel() {
        courrielVerifie = true;
    }
}
