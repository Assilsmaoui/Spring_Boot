package com.iit.training.dto;

import java.util.ArrayList;
import java.util.List;

public class GroupeDTO {
    private Long id;
    private String nom;
    private String description;  // Ajout du champ manquant
    private List<Long> etudiantsIds = new ArrayList<>();
    private List<String> coursCodes = new ArrayList<>();

    // Constructeurs
    public GroupeDTO() {}

    public GroupeDTO(Long id, String nom, String description) {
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

    public List<Long> getEtudiantsIds() {
        return etudiantsIds;
    }

    public void setEtudiantsIds(List<Long> etudiantsIds) {
        this.etudiantsIds = etudiantsIds;
    }

    public List<String> getCoursCodes() {
        return coursCodes;
    }

    public void setCoursCodes(List<String> coursCodes) {
        this.coursCodes = coursCodes;
    }

    @Override
    public String toString() {
        return "GroupeDTO{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", description='" + description + '\'' +
                ", etudiantsIds=" + etudiantsIds +
                ", coursCodes=" + coursCodes +
                '}';
    }
}