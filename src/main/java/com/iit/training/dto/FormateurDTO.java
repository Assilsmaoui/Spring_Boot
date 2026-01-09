package com.iit.training.dto;

import java.time.LocalDateTime;

public class FormateurDTO {
    private Long id;
    private String nom;
    private String specialite;
    private String email;
    private LocalDateTime dateCreation;
    
    // Constructeurs
    public FormateurDTO() {}
    
    public FormateurDTO(Long id, String nom, String specialite, String email, LocalDateTime dateCreation) {
        this.id = id;
        this.nom = nom;
        this.specialite = specialite;
        this.email = email;
        this.dateCreation = dateCreation;
    }
    
    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    
    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    
    // Méthode toString pour le débogage
    @Override
    public String toString() {
        return "FormateurDTO{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", specialite='" + specialite + '\'' +
                ", email='" + email + '\'' +
                ", dateCreation=" + dateCreation +
                '}';
    }
}