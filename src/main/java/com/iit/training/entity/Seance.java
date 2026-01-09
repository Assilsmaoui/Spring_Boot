package com.iit.training.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "seances")
public class Seance {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "date_heure")
    private LocalDateTime dateHeure;
    
    @Column(name = "date_heure_debut", nullable = false)
    private LocalDateTime dateHeureDebut;
    
    @Column(name = "date_heure_fin", nullable = false)
    private LocalDateTime dateHeureFin;
    
    @Column(nullable = false)
    private String salle;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cours_code", nullable = false)
    private Cours cours;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "formateur_id", nullable = false)
    private Formateur formateur;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "groupe_id")
    private Groupe groupe;
    
    // Constructeurs
    public Seance() {}
    
    public Seance(LocalDateTime dateHeureDebut, LocalDateTime dateHeureFin, String salle, Cours cours, Formateur formateur, Groupe groupe) {
        this.dateHeureDebut = dateHeureDebut;
        this.dateHeureFin = dateHeureFin;
        this.salle = salle;
        this.cours = cours;
        this.formateur = formateur;
        this.groupe = groupe;
    }
    
    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public LocalDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }
    
    public LocalDateTime getDateHeureDebut() { return dateHeureDebut; }
    public void setDateHeureDebut(LocalDateTime dateHeureDebut) { this.dateHeureDebut = dateHeureDebut; }
    
    public LocalDateTime getDateHeureFin() { return dateHeureFin; }
    public void setDateHeureFin(LocalDateTime dateHeureFin) { this.dateHeureFin = dateHeureFin; }
    
    public String getSalle() { return salle; }
    public void setSalle(String salle) { this.salle = salle; }
    
    public Cours getCours() { return cours; }
    public void setCours(Cours cours) { this.cours = cours; }
    
    public Formateur getFormateur() { return formateur; }
    public void setFormateur(Formateur formateur) { this.formateur = formateur; }
    
    public Groupe getGroupe() { return groupe; }
    public void setGroupe(Groupe groupe) { this.groupe = groupe; }
    
    @PrePersist
    @PreUpdate
    private void syncLegacyDateHeure() {
        if (this.dateHeureDebut != null) {
            this.dateHeure = this.dateHeureDebut;
        }
    }
    
    @Override
    public String toString() {
        return "Seance{" +
                "id=" + id +
                ", dateHeure=" + dateHeure +
                ", dateHeureDebut=" + dateHeureDebut +
                ", dateHeureFin=" + dateHeureFin +
                ", salle='" + salle + '\'' +
                ", cours=" + (cours != null ? cours.getTitre() : "null") +
                ", formateur=" + (formateur != null ? formateur.getNom() : "null") +
                '}';
    }
}