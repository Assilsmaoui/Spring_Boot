package com.iit.training.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "inscriptions")
public class Inscription {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "date_inscription", nullable = false)
    private LocalDate dateInscription = LocalDate.now(); // Valeur par défaut
    
    @ManyToOne
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;
    
    @ManyToOne
    @JoinColumn(name = "cours_code", nullable = false)
    private Cours cours;
    
    @Enumerated(EnumType.STRING)
    private StatutInscription statut = StatutInscription.EN_ATTENTE; // Valeur par défaut
    
    // Enum pour le statut
    public enum StatutInscription {
        EN_ATTENTE,
        CONFIRMEE,
        ANNULEE
    }
    
    // Constructeurs
    public Inscription() {
        // Les valeurs par défaut sont déjà définies dans les champs
    }
    
    public Inscription(Etudiant etudiant, Cours cours) {
        this();
        this.etudiant = etudiant;
        this.cours = cours;
    }
    
    public Inscription(Etudiant etudiant, Cours cours, StatutInscription statut) {
        this(etudiant, cours);
        this.statut = statut;
    }
    
    public Inscription(LocalDate dateInscription, Etudiant etudiant, Cours cours, StatutInscription statut) {
        this.dateInscription = dateInscription != null ? dateInscription : LocalDate.now();
        this.etudiant = etudiant;
        this.cours = cours;
        this.statut = statut != null ? statut : StatutInscription.EN_ATTENTE;
    }
    
    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public LocalDate getDateInscription() { 
        return dateInscription != null ? dateInscription : LocalDate.now();
    }
    public void setDateInscription(LocalDate dateInscription) { 
        this.dateInscription = dateInscription != null ? dateInscription : LocalDate.now();
    }
    
    public Etudiant getEtudiant() { return etudiant; }
    public void setEtudiant(Etudiant etudiant) { this.etudiant = etudiant; }
    
    public Cours getCours() { return cours; }
    public void setCours(Cours cours) { this.cours = cours; }
    
    public StatutInscription getStatut() { 
        return statut != null ? statut : StatutInscription.EN_ATTENTE;
    }
    public void setStatut(StatutInscription statut) { 
        this.statut = statut != null ? statut : StatutInscription.EN_ATTENTE;
    }
    
    @Override
    public String toString() {
        return "Inscription{" +
                "id=" + id +
                ", dateInscription=" + dateInscription +
                ", etudiant=" + (etudiant != null ? etudiant.getNom() : "null") +
                ", cours=" + (cours != null ? cours.getTitre() : "null") +
                ", statut=" + statut +
                '}';
    }
}