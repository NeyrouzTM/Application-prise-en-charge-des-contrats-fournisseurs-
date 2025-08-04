package com.contrat.entity;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Base64;

@Entity
@Table(name = "fournisseur")
public class Fournisseur {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "raison_sociale", nullable = false)
    private String raisonSociale;
    
    @Column(name = "matricule_fiscale", unique = true, nullable = false)
    private String matriculeFiscale;
    
    @Column(name = "numero_telephone")
    private String numeroTelephone;
    
    @Column(name = "email")
    private String email;
    
    @Column(name = "adresse", columnDefinition = "TEXT")
    private String adresse;
    
    @Lob
    @Column(name = "logo")
    private byte[] logo;
    
    @Column(name = "date_creation")
    private LocalDateTime dateCreation;
    
    @Column(name = "actif")
    private Boolean actif = true;
    
    @OneToMany(mappedBy = "fournisseur", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Contrat> contrats;
    
    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
    }

    public Fournisseur() {}

    public Fournisseur(Long id, String raisonSociale, String matriculeFiscale, String numeroTelephone, String email, String adresse, byte[] logo, java.time.LocalDateTime dateCreation, Boolean actif, java.util.List<Contrat> contrats) {
        this.id = id;
        this.raisonSociale = raisonSociale;
        this.matriculeFiscale = matriculeFiscale;
        this.numeroTelephone = numeroTelephone;
        this.email = email;
        this.adresse = adresse;
        this.logo = logo;
        this.dateCreation = dateCreation;
        this.actif = actif;
        this.contrats = contrats;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRaisonSociale() { return raisonSociale; }
    public void setRaisonSociale(String raisonSociale) { this.raisonSociale = raisonSociale; }
    public String getMatriculeFiscale() { return matriculeFiscale; }
    public void setMatriculeFiscale(String matriculeFiscale) { this.matriculeFiscale = matriculeFiscale; }
    public String getNumeroTelephone() { return numeroTelephone; }
    public void setNumeroTelephone(String numeroTelephone) { this.numeroTelephone = numeroTelephone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public byte[] getLogo() { return logo; }
    public void setLogo(byte[] logo) { this.logo = logo; }
    public java.time.LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(java.time.LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    public Boolean getActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }
    public java.util.List<Contrat> getContrats() { return contrats; }
    public void setContrats(java.util.List<Contrat> contrats) { this.contrats = contrats; }
    
    // Méthode pour convertir le logo en base64
    public String getLogoBase64() {
        if (logo == null || logo.length == 0) {
            return null;
        }
        return Base64.getEncoder().encodeToString(logo);
    }
    
    // Méthode pour obtenir l'URL de l'image
    public String getLogoDataUrl() {
        String base64 = getLogoBase64();
        if (base64 == null) {
            return null;
        }
        return "data:image/jpeg;base64," + base64;
    }
} 