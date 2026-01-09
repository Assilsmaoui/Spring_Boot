package com.iit.training.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "specialites")
public class Specialite {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String nom;

    @Column(length = 500)
    private String description;
    
    @OneToMany(mappedBy = "specialite", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Cours> cours = new ArrayList<>();
    
    // Constructeurs
    public Specialite() {}
    
    public Specialite(String nom) {
        this.nom = nom;
    }
    
    public Specialite(String nom, String description) {
        this.nom = nom;
        this.description = description;
    }
    
    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public List<Cours> getCours() { return cours; }
    public void setCours(List<Cours> cours) { this.cours = cours; }
    
    // Méthodes utilitaires
    public void addCours(Cours cours) {
        this.cours.add(cours);
        cours.setSpecialite(this);
    }
    
    public void removeCours(Cours cours) {
        this.cours.remove(cours);
        cours.setSpecialite(null);
    }
    
    @Override
    public String toString() {
        return "Specialite{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}