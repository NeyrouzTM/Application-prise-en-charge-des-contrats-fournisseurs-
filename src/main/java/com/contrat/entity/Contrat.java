package com.contrat.entity;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

@Entity
@Table(name = "contrat")
public class Contrat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference", unique = true, nullable = false)
    private String reference;

    @Column(name = "objet", columnDefinition = "TEXT")
    private String objet;

    @Column(name = "type")
    private String type;

    @Column(name = "categorie")
    private String categorie;

    @Column(name = "structure_beneficiaire")
    private String structureBeneficiaire;

    @Column(name = "montant", precision = 15, scale = 2)
    private BigDecimal montant;

    @Column(name = "type_paiement")
    private String typePaiement;

    @Column(name = "statut")
    private String statut = "ACTIF";

    @Column(name = "renouvelable")
    private Boolean renouvelable = false;

    @Column(name = "date_signature")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateSignature;

    @Column(name = "date_debut")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateFin;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fournisseur_id")
    private Fournisseur fournisseur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    @OneToMany(mappedBy = "contrat", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Notification> notifications;

    public Contrat() {}

    public Contrat(Long id, String reference, String objet, String type, String categorie, String structureBeneficiaire, java.math.BigDecimal montant, String typePaiement, String statut, Boolean renouvelable, java.time.LocalDate dateSignature, java.time.LocalDate dateDebut, java.time.LocalDate dateFin, java.time.LocalDateTime dateCreation, Fournisseur fournisseur, Utilisateur utilisateur, java.util.List<Notification> notifications) {
        this.id = id;
        this.reference = reference;
        this.objet = objet;
        this.type = type;
        this.categorie = categorie;
        this.structureBeneficiaire = structureBeneficiaire;
        this.montant = montant;
        this.typePaiement = typePaiement;
        this.statut = statut;
        this.renouvelable = renouvelable;
        this.dateSignature = dateSignature;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.dateCreation = dateCreation;
        this.fournisseur = fournisseur;
        this.utilisateur = utilisateur;
        this.notifications = notifications;
    }

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public String getObjet() { return objet; }
    public void setObjet(String objet) { this.objet = objet; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }
    public String getStructureBeneficiaire() { return structureBeneficiaire; }
    public void setStructureBeneficiaire(String structureBeneficiaire) { this.structureBeneficiaire = structureBeneficiaire; }
    public java.math.BigDecimal getMontant() { return montant; }
    public void setMontant(java.math.BigDecimal montant) { this.montant = montant; }
    public String getTypePaiement() { return typePaiement; }
    public void setTypePaiement(String typePaiement) { this.typePaiement = typePaiement; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public Boolean getRenouvelable() { return renouvelable; }
    public void setRenouvelable(Boolean renouvelable) { this.renouvelable = renouvelable; }
    public java.time.LocalDate getDateSignature() { return dateSignature; }
    public void setDateSignature(java.time.LocalDate dateSignature) { this.dateSignature = dateSignature; }
    public java.time.LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(java.time.LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public java.time.LocalDate getDateFin() { return dateFin; }
    public void setDateFin(java.time.LocalDate dateFin) { this.dateFin = dateFin; }
    public java.time.LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(java.time.LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    public Fournisseur getFournisseur() { return fournisseur; }
    public void setFournisseur(Fournisseur fournisseur) { this.fournisseur = fournisseur; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }
    public java.util.List<Notification> getNotifications() { return notifications; }
    public void setNotifications(java.util.List<Notification> notifications) { this.notifications = notifications; }
} 