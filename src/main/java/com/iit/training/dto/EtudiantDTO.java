package com.iit.training.dto;

import java.time.LocalDate;

public class EtudiantDTO {
    private Long id;
    private String matricule;
    private String nom;
    private String prenom;
    private String email;
    private LocalDate dateInscription;
    private Long groupeId;
    
    // Constructeurs
    public EtudiantDTO() {}
    
    public EtudiantDTO(Long id, String matricule, String nom, String prenom, String email, LocalDate dateInscription) {
        this.id = id;
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.dateInscription = dateInscription;
    }
    
    public EtudiantDTO(Long id, String matricule, String nom, String prenom, String email, LocalDate dateInscription, Long groupeId) {
        this.id = id;
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.dateInscription = dateInscription;
        this.groupeId = groupeId;
    }
    
    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
    
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public LocalDate getDateInscription() { return dateInscription; }
    public void setDateInscription(LocalDate dateInscription) { this.dateInscription = dateInscription; }
    
    public Long getGroupeId() { return groupeId; }
    public void setGroupeId(Long groupeId) { this.groupeId = groupeId; }
    
    @Override
    public String toString() {
        return "EtudiantDTO{" +
                "id=" + id +
                ", matricule='" + matricule + '\'' +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", email='" + email + '\'' +
                ", dateInscription=" + dateInscription +
                ", groupeId=" + groupeId +
                '}';
    }
}