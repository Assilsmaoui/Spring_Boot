package com.iit.training.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "formateurs")
public class Formateur {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String nom;
    
    private String specialite;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(name = "date_creation")
    private LocalDateTime dateCreation;
    
    // Relations
    @OneToMany(mappedBy = "formateur", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Cours> cours = new ArrayList<>();
    
    @OneToMany(mappedBy = "formateur", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Seance> seances = new ArrayList<>();
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;
    
    // Constructeurs
    public Formateur() {
        this.dateCreation = LocalDateTime.now();
    }
    
    public Formateur(String nom, String specialite, String email) {
        this();
        this.nom = nom;
        this.specialite = specialite;
        this.email = email;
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
    
    public List<Cours> getCours() { return cours; }
    public void setCours(List<Cours> cours) { this.cours = cours; }
    
    public List<Seance> getSeances() { return seances; }
    public void setSeances(List<Seance> seances) { this.seances = seances; }
    
    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }
    
    // Méthodes utilitaires
    public void addCours(Cours cours) {
        this.cours.add(cours);
        cours.setFormateur(this);
    }
    
    public void removeCours(Cours cours) {
        this.cours.remove(cours);
        cours.setFormateur(null);
    }
    
    public void addSeance(Seance seance) {
        this.seances.add(seance);
        seance.setFormateur(this);
    }
    
    public void removeSeance(Seance seance) {
        this.seances.remove(seance);
        seance.setFormateur(null);
    }
    
    @Override
    public String toString() {
        return "Formateur{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", specialite='" + specialite + '\'' +
                ", email='" + email + '\'' +
                ", dateCreation=" + dateCreation +
                '}';
    }
}