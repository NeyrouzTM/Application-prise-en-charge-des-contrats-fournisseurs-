package com.contrat.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification")
public class Notification {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "titre", nullable = false)
    private String titre;
    
    @Column(name = "message", columnDefinition = "TEXT")
    private String message;
    
    @Column(name = "type")
    private String type; // EXPIRATION, NOUVEAU_CONTRAT, etc.
    
    @Column(name = "lu")
    private Boolean lu = false;
    
    @Column(name = "date_creation")
    private LocalDateTime dateCreation;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contrat_id")
    private Contrat contrat;
    
    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
    }

    public Notification() {}

    public Notification(Long id, String titre, String message, String type, Boolean lu, java.time.LocalDateTime dateCreation, Utilisateur utilisateur, Contrat contrat) {
        this.id = id;
        this.titre = titre;
        this.message = message;
        this.type = type;
        this.lu = lu;
        this.dateCreation = dateCreation;
        this.utilisateur = utilisateur;
        this.contrat = contrat;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Boolean getLu() { return lu; }
    public void setLu(Boolean lu) { this.lu = lu; }
    public java.time.LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(java.time.LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }
    public Contrat getContrat() { return contrat; }
    public void setContrat(Contrat contrat) { this.contrat = contrat; }
} 