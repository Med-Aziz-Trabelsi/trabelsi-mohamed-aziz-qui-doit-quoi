package com.trabelsi.quidoitquoi.modele;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "depenses")
public class Depense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @Column(nullable = false)
    private LocalDate date;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payeur_id", nullable = false)
    private Membre payeur;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "groupe_id", nullable = false)
    private Groupe groupe;

    @ManyToMany
    @JoinTable(
            name = "depense_participants",
            joinColumns = @JoinColumn(name = "depense_id"),
            inverseJoinColumns = @JoinColumn(name = "membre_id"))
    private List<Membre> participants = new ArrayList<>();

    protected Depense() {
    }

    public Depense(String titre, BigDecimal montant, LocalDate date, Membre payeur, Groupe groupe,
            List<Membre> participants) {
        this.titre = titre;
        this.montant = montant;
        this.date = date;
        this.payeur = payeur;
        this.groupe = groupe;
        this.participants = new ArrayList<>(participants);
    }

    public Long getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Membre getPayeur() {
        return payeur;
    }

    public void setPayeur(Membre payeur) {
        this.payeur = payeur;
    }

    public Groupe getGroupe() {
        return groupe;
    }

    public void setGroupe(Groupe groupe) {
        this.groupe = groupe;
    }

    public List<Membre> getParticipants() {
        return participants;
    }

    public void setParticipants(List<Membre> participants) {
        this.participants = new ArrayList<>(participants);
    }
}
