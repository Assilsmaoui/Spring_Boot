package com.iit.training.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "notes")
public class Note {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Double valeur = 0.0; // Valeur par défaut
    
    @ManyToOne
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;
    
    @ManyToOne
    @JoinColumn(name = "cours_code", nullable = false)
    private Cours cours;
    
    @Column(name = "date_evaluation", nullable = false)
    private LocalDate dateEvaluation = LocalDate.now(); // Valeur par défaut
    
    // Constructeurs
    public Note() {
        // Les valeurs par défaut sont déjà définies
    }
    
    public Note(Double valeur, Etudiant etudiant, Cours cours) {
        this();
        this.valeur = valeur != null ? valeur : 0.0;
        this.etudiant = etudiant;
        this.cours = cours;
    }
    
    public Note(Double valeur, Etudiant etudiant, Cours cours, LocalDate dateEvaluation) {
        this.valeur = valeur != null ? valeur : 0.0;
        this.etudiant = etudiant;
        this.cours = cours;
        this.dateEvaluation = dateEvaluation != null ? dateEvaluation : LocalDate.now();
    }
    
    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Double getValeur() { 
        return valeur != null ? valeur : 0.0; 
    }
    public void setValeur(Double valeur) { 
        this.valeur = valeur != null ? valeur : 0.0; 
    }
    
    public Etudiant getEtudiant() { return etudiant; }
    public void setEtudiant(Etudiant etudiant) { this.etudiant = etudiant; }
    
    public Cours getCours() { return cours; }
    public void setCours(Cours cours) { this.cours = cours; }
    
    public LocalDate getDateEvaluation() { 
        return dateEvaluation != null ? dateEvaluation : LocalDate.now(); 
    }
    public void setDateEvaluation(LocalDate dateEvaluation) { 
        this.dateEvaluation = dateEvaluation != null ? dateEvaluation : LocalDate.now(); 
    }
    
    // Méthode utilitaire pour obtenir l'appréciation
    public String getAppreciation() {
        Double val = getValeur();
        if (val >= 16) return "Très Bien";
        if (val >= 14) return "Bien";
        if (val >= 12) return "Assez Bien";
        if (val >= 10) return "Passable";
        return "Insuffisant";
    }
    
    @Override
    public String toString() {
        return "Note{" +
                "id=" + id +
                ", valeur=" + valeur +
                ", etudiant=" + (etudiant != null ? etudiant.getNom() : "null") +
                ", cours=" + (cours != null ? cours.getTitre() : "null") +
                ", dateEvaluation=" + dateEvaluation +
                '}';
    }
}