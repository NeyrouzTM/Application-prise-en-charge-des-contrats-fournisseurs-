package com.contrat.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "utilisateur")
public class Utilisateur {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "nom_utilisateur", unique = true, nullable = false)
    private String nomUtilisateur;
    
    @Column(name = "mot_de_passe", nullable = false)
    private String motDePasse;
    
    @Column(name = "email", unique = true)
    private String email;
    
    @Column(name = "nom_complet")
    private String nomComplet;
    
    @Column(name = "role")
    private String role = "ADMIN";
    
    @Column(name = "date_creation")
    private LocalDateTime dateCreation;
    
    @Column(name = "actif")
    private Boolean actif = true;
    
    @Column(name = "reset_code")
    private String resetCode;
    
    @Column(name = "reset_code_expiration")
    private LocalDateTime resetCodeExpiration;
    
    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
    }

    public Utilisateur() {}

    public Utilisateur(Long id, String nomUtilisateur, String motDePasse, String email, String nomComplet, String role, LocalDateTime dateCreation, Boolean actif) {
        this.id = id;
        this.nomUtilisateur = nomUtilisateur;
        this.motDePasse = motDePasse;
        this.email = email;
        this.nomComplet = nomComplet;
        this.role = role;
        this.dateCreation = dateCreation;
        this.actif = actif;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNomUtilisateur() { return nomUtilisateur; }
    public void setNomUtilisateur(String nomUtilisateur) { this.nomUtilisateur = nomUtilisateur; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNomComplet() { return nomComplet; }
    public void setNomComplet(String nomComplet) { this.nomComplet = nomComplet; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    public Boolean getActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }
    public String getResetCode() { return resetCode; }
    public void setResetCode(String resetCode) { this.resetCode = resetCode; }
    public LocalDateTime getResetCodeExpiration() { return resetCodeExpiration; }
    public void setResetCodeExpiration(LocalDateTime resetCodeExpiration) { this.resetCodeExpiration = resetCodeExpiration; }

    @Override
    public String toString() {
        return "Utilisateur{" +
                "id=" + id +
                ", nomUtilisateur='" + nomUtilisateur + '\'' +
                ", motDePasse='" + motDePasse + '\'' +
                ", email='" + email + '\'' +
                ", nomComplet='" + nomComplet + '\'' +
                ", role='" + role + '\'' +
                ", dateCreation=" + dateCreation +
                ", actif=" + actif +
                ", resetCode='" + resetCode + '\'' +
                ", resetCodeExpiration=" + resetCodeExpiration +
                '}';
    }
} 