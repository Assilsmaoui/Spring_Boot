package com.iit.training.dto;

public class SpecialiteDTO {
    private Long id;
    private String nom;
    private String description; // Ajout de la propriété description
    
    // Constructeurs
    public SpecialiteDTO() {
    }
    
    public SpecialiteDTO(Long id, String nom) {
        this.id = id;
        this.nom = nom;
    }
    
    public SpecialiteDTO(Long id, String nom, String description) {
        this.id = id;
        this.nom = nom;
        this.description = description;
    }
    
    // Getters et Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getNom() {
        return nom;
    }
    
    public void setNom(String nom) {
        this.nom = nom;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
}