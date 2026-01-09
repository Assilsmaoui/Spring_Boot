package com.iit.training.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "groupes")
public class Groupe {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom;

    @Column(length = 500)
    private String description;

    @OneToMany(mappedBy = "groupe", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Etudiant> etudiants = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "groupe_cours",
        joinColumns = @JoinColumn(name = "groupe_id"),
        inverseJoinColumns = @JoinColumn(name = "cours_code")
    )
    private List<Cours> cours = new ArrayList<>();

    // Constructeurs
    public Groupe() {}

    public Groupe(String nom, String description) {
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

    public List<Etudiant> getEtudiants() {
        return etudiants;
    }

    public void setEtudiants(List<Etudiant> etudiants) {
        this.etudiants = etudiants;
    }

    public List<Cours> getCours() {
        return cours;
    }

    public void setCours(List<Cours> cours) {
        this.cours = cours;
    }

    // Méthodes utilitaires
    public void addEtudiant(Etudiant etudiant) {
        etudiants.add(etudiant);
        etudiant.setGroupe(this);
    }

    public void removeEtudiant(Etudiant etudiant) {
        etudiants.remove(etudiant);
        etudiant.setGroupe(null);
    }

    public void addCours(Cours cours) {
        this.cours.add(cours);
        cours.getGroupes().add(this);
    }

    public void removeCours(Cours cours) {
        this.cours.remove(cours);
        cours.getGroupes().remove(this);
    }

    public int getNombreEtudiants() {
        return etudiants != null ? etudiants.size() : 0;
    }

    public int getNombreCours() {
        return cours != null ? cours.size() : 0;
    }

    @Override
    public String toString() {
        return "Groupe{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", description='" + description + '\'' +
                ", nombreEtudiants=" + getNombreEtudiants() +
                ", nombreCours=" + getNombreCours() +
                '}';
    }
}